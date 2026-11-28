"""앱에 들어간 TFLite 분류 모델을 ISIC 2017 / ISIC 2018 Task 3 정답 CSV로 채점한다.

ISIC 2018은 7클래스라, MEL→melanoma, NV→benign_nevus, BKL→seborrheic_keratosis로 대응시켜
지표를 내고, 나머지(BCC·AKIEC·DF·VASC)는 '모델 범위 밖'으로 따로 예측 분포만 센다.

전처리는 AiAnalysisActivity.kt와 같다:
  RGB → 320x320 bilinear resize → /255 → ImageNet mean/std 정규화 → NHWC float32
출력 logits 3개에 softmax를 씌우고, 가장 큰 클래스를 예측으로 쓴다.

사용법 (저장소 루트에서):
  python eval/evaluate_tflite.py --images <ISIC-2017_Test_v2_Data 폴더> \
      --labels <ISIC-2017_Test_v2_Part3_GroundTruth.csv> --out eval/results --name isic2017_test
  python eval/evaluate_tflite.py --images <ISIC2018_Task3_Test_Input 폴더> \
      --labels <ISIC2018_Task3_Test_GroundTruth.csv> --out eval/results --name isic2018_test
"""
import argparse
import csv
import json
from pathlib import Path

import numpy as np
from PIL import Image
from sklearn.metrics import roc_auc_score

try:
    from ai_edge_litert.interpreter import Interpreter
except ImportError:
    from tensorflow.lite.python.interpreter import Interpreter

CLASSES = ["benign_nevus", "melanoma", "seborrheic_keratosis"]
MEAN = np.array([0.485, 0.456, 0.406], dtype=np.float32)
STD = np.array([0.229, 0.224, 0.225], dtype=np.float32)
SIZE = 320
MODEL = Path(__file__).resolve().parents[1] / "app/src/main/assets/skin_classifier_efficientnetv2s_320_float32.tflite"


def preprocess(path):
    img = Image.open(path).convert("RGB").resize((SIZE, SIZE), Image.BILINEAR)
    x = (np.asarray(img, dtype=np.float32) / 255.0 - MEAN) / STD
    return x[None]


def softmax(z):
    e = np.exp(z - z.max())
    return e / e.sum()


ISIC2018_MAP = {"NV": 0, "MEL": 1, "BKL": 2}


def load_labels(csv_path):
    """(image_id, 클래스 번호 또는 -1, 원래 라벨명) 목록. -1은 모델 범위 밖."""
    rows = []
    with open(csv_path, newline="") as f:
        for r in csv.DictReader(f):
            if "image_id" in r:  # ISIC 2017: melanoma, seborrheic_keratosis (둘 다 0이면 nevus)
                mel, sk = float(r["melanoma"]), float(r["seborrheic_keratosis"])
                label = 1 if mel == 1 else 2 if sk == 1 else 0
                rows.append((r["image_id"], label, CLASSES[label]))
            else:  # ISIC 2018 Task 3: image, MEL, NV, BCC, AKIEC, BKL, DF, VASC (one-hot)
                raw = max((k for k in r if k != "image"), key=lambda k: float(r[k]))
                rows.append((r["image"], ISIC2018_MAP.get(raw, -1), raw))
    return rows


def metrics(y, prob):
    pred = prob.argmax(1)
    n = len(CLASSES)
    cm = np.zeros((n, n), dtype=int)
    for t, p in zip(y, pred):
        cm[t, p] += 1
    per_class = {}
    for i, name in enumerate(CLASSES):
        tp = cm[i, i]
        fn = cm[i].sum() - tp
        fp = cm[:, i].sum() - tp
        tn = cm.sum() - tp - fn - fp
        per_class[name] = {
            "support": int(cm[i].sum()),
            "sensitivity": tp / (tp + fn),
            "specificity": tn / (tn + fp),
            "precision": tp / (tp + fp) if tp + fp else 0.0,
            "auc_one_vs_rest": roc_auc_score(y == i, prob[:, i]),
        }
    # 흑색종 vs 나머지: 앱은 argmax를 쓰지만, 선별 목적이면 낮은 임계값에서의 민감도도 본다
    is_mel = y == 1
    mel_thresholds = {}
    for t in (0.1, 0.2, 0.3, 0.5):
        flag = prob[:, 1] >= t
        mel_thresholds[str(t)] = {
            "sensitivity": float((flag & is_mel).sum() / is_mel.sum()),
            "specificity": float((~flag & ~is_mel).sum() / (~is_mel).sum()),
        }
    return {
        "n": int(len(y)),
        "melanoma_vs_rest_by_threshold": mel_thresholds,
        "accuracy": float((pred == y).mean()),
        "balanced_accuracy": float(np.mean([v["sensitivity"] for v in per_class.values()])),
        "confusion_matrix": {"rows_true_cols_pred": CLASSES, "matrix": cm.tolist()},
        "per_class": {k: {m: float(v) for m, v in d.items()} for k, d in per_class.items()},
    }


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--images", required=True)
    ap.add_argument("--labels", required=True)
    ap.add_argument("--out", default="eval/results")
    ap.add_argument("--name", default="isic2017_test")
    a = ap.parse_args()

    it = Interpreter(model_path=str(MODEL))
    it.allocate_tensors()
    inp, outp = it.get_input_details()[0]["index"], it.get_output_details()[0]["index"]

    rows = load_labels(a.labels)
    probs, ys, lines = [], [], []
    out_of_scope = {}
    for k, (image_id, label, raw) in enumerate(rows):
        it.set_tensor(inp, preprocess(Path(a.images) / f"{image_id}.jpg"))
        it.invoke()
        p = softmax(it.get_tensor(outp)[0])
        pred = CLASSES[int(p.argmax())]
        lines.append([image_id, raw, pred, *[f"{v:.6f}" for v in p]])
        if label < 0:
            counts = out_of_scope.setdefault(raw, {c: 0 for c in CLASSES})
            counts[pred] += 1
        else:
            probs.append(p)
            ys.append(label)
        if (k + 1) % 100 == 0:
            print(f"{k + 1}/{len(rows)}")

    result = metrics(np.array(ys), np.array(probs))
    if out_of_scope:
        result["out_of_scope_predictions"] = out_of_scope
    out = Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    (out / f"{a.name}_metrics.json").write_text(json.dumps(result, indent=2, ensure_ascii=False), encoding="utf-8")
    with open(out / f"{a.name}_predictions.csv", "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(["image_id", "true", "pred", *[f"p_{c}" for c in CLASSES]])
        w.writerows(lines)
    print(json.dumps(result, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    main()
