<p align="center"><img src="assets/readme-banner.svg" alt="MELANOSCAN project banner" width="100%" /></p>

# 🔬 MelanoScan

<p align="center">
<a href="https://github.com/minu2246/MelanoScan/actions/workflows/build.yml"><img src="https://github.com/minu2246/MelanoScan/actions/workflows/build.yml/badge.svg?branch=main" alt="build" /></a>
<img src="https://img.shields.io/badge/Android-26%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android" />
<img src="https://img.shields.io/badge/Kotlin-3776AB?logo=kotlin&amp;logoColor=white" alt="Kotlin" />
<img src="https://img.shields.io/badge/TensorFlow_Lite-FF6F00?logo=tensorflow&amp;logoColor=white" alt="TFLite" />
<img src="https://img.shields.io/badge/PyTorch-training-EE4C2C?logo=pytorch&amp;logoColor=white" alt="PyTorch" />
</p>


> **피부 병변 사진을 폰 안에서 분석하고, 같은 병변의 크기 변화를 기록해 "피부과에 가 볼 때인지" 스스로 판단하도록 돕는 Android 앱**

MelanoScan은 흑색종을 진단하는 앱이 아닙니다.
**일반인이 걱정되는 점(반점)을 사진으로 남기고, AI 분류·형태 지표·크기 변화를 참고해 진료를 받을 계기를 놓치지 않게 하는 자가 관찰 보조 도구**를 목표로 합니다.

> ⚠️ 의료기기 인허가를 받지 않은 학생 프로젝트입니다. 결과는 참고용이며 의료진의 진단을 대신하지 않습니다.

---

## 📌 목차

- [프로젝트 배경](#-프로젝트-배경)
- [사용 대상과 범위](#-사용-대상과-범위)
- [주요 기능](#-주요-기능)
- [화면](#-화면)
- [AI 모델](#-ai-모델)
- [성능 검증](#-성능-검증)
- [형태 지표와 크기 측정](#-형태-지표abc와-크기-측정)
- [유사 앱과 비교](#-유사-앱과-비교)
- [개인 기여](#-개인-기여)
- [구성](#️-구성)
- [실행 방법](#-실행-방법)
- [개인정보 원칙](#-개인정보-원칙)
- [한계와 향후 과제](#️-한계와-향후-과제)

---

## 💡 프로젝트 배경

- 흑색종은 **일찍 발견하면 예후가 좋은** 암입니다. 미국 자료에서 국소(localized) 단계 5년 상대생존율은 99% 이상이지만, 원격 전이 단계는 36%입니다<sup>[1]</sup>. 문제는 일반인이 평범한 점과 구별하기 어렵다는 점입니다.
- 피부과에서는 점의 **비대칭·경계·색·지름·변화(ABCDE)** 를 봅니다<sup>[2]</sup>. 그런데 "이 점이 커졌는지"는 기억에 의존하게 되고, 기준이 되는 사진도 남아 있지 않은 경우가 많습니다.
- 한국의 흑색종 연령표준화 발생률은 2004년 10만 명당 2.6명에서 2017년 3.0명으로 낮지만 꾸준히 늘었습니다<sup>[3]</sup>. 한국인 말단 흑색종 177례 연구에서는 **발뒤꿈치 중앙·앞발 안쪽**처럼 본인이 직접 보기 어려운 곳에 많이 생겼습니다<sup>[4]</sup>.

<sub>[1] American Cancer Society, [Survival Rates for Melanoma Skin Cancer](https://www.cancer.org/cancer/types/melanoma-skin-cancer/detection-diagnosis-staging/survival-rates-for-melanoma-skin-cancer-by-stage.html) (SEER 2015–2021 진단 기준) ·
[2] American Academy of Dermatology, [The ABCDEs of melanoma](https://www.aad.org/public/diseases/skin-cancer/abcdes-melanoma) ·
[3] Kim TH et al., Cancer Res Treat 2022;54(3):937–949, [PMID 34607396](https://pubmed.ncbi.nlm.nih.gov/34607396/) (건강보험 청구자료 전국 분석) ·
[4] Jung HJ et al., JAMA Dermatol 2013, [PMID 24067997](https://pubmed.ncbi.nlm.nih.gov/24067997/)</sub>

👉 그래서 MelanoScan은 **① 같은 병변을 동전과 함께 찍어 mm 단위로 크기 변화를 기록하고, ② AI 분류와 형태 지표를 참고 정보로 보여 주는** 두 가지에 집중합니다.

> ⚠️ 현재 모델은 외부 데이터(ISIC 2018)에서 흑색종을 29.8%만 찾아냅니다([성능 검증](#-성능-검증)). 그래서 이 앱의 기대 효과는 "흑색종 조기 발견"이 아니라 **변화 기록을 남겨 진료를 받을 계기와 의사에게 보여 줄 자료를 만드는 것**으로 한정합니다. AI 결과가 "모반"이어도 안심의 근거로 쓰면 안 됩니다.

---

## 🎯 사용 대상과 범위

| 구분 | 내용 |
|---|---|
| 👤 **대상 사용자** | 몸에 신경 쓰이는 점이 있는 **일반 성인**, 흑색종 위험요인(많은 점·심한 일광화상 이력·밝은 피부 등)이 있어 정기적으로 관찰해야 하는 사람 |
| ✅ **하는 것** | 3클래스 분류 확률 표시, 병변 영역 시각화, ABC 형태 지표, 100원 동전 기준 크기 측정, 병변별 측정 기록·최장축 그래프, 주변 피부과 찾기, 위험요인 설문 |
| 🚫 **하지 않는 것** | 진단·치료 권고, 병원 진료 대체, 임상 현장(의료진 판독) 사용, 3개 클래스 밖 질환(기저세포암·편평세포암 등) 판별 |
| 📷 **입력 가정** | 학습 데이터가 **더모스코피(피부 확대경) 사진**입니다. 일반 폰 카메라 사진은 학습 분포와 달라 성능이 떨어질 수 있습니다 ([한계](#️-한계와-향후-과제) 참고) |

---

## ✨ 주요 기능

<p align="center"><img src="assets/analysis-flow.svg" alt="AI 분석 과정 · 개념도" width="100%" /></p>


### 🤖 AI 병변 분석
- 사진을 찍거나 갤러리에서 고른 뒤 **병변 부분을 사각형(ROI)으로 지정**하면, 그 부분만 잘라 폰 안의 TFLite 모델로 분류합니다.
- `benign_nevus`(양성 모반) · `melanoma`(흑색종) · `seborrheic_keratosis`(지루각화증) 세 클래스의 **확률**을 보여 줍니다.
- ROI 안에서 어두운 영역을 찾아 **병변 mask를 사진 위에 겹쳐** 보여 주고, 결과 화면에 저장합니다.

### 📐 ABCD 보조 해석
- mask로 **A(비대칭)·B(경계 불규칙)·C(색 다양성)** 를 계산해 `낮음 / 보통 / 높음`으로 보여 줍니다.
- **D(크기)** 는 동전이 있는 사진에서만 mm로 계산합니다. AI 결과와 ABC 지표가 어긋나면 그 점도 함께 알려 줍니다.

### 📏 병변 변화 추적
- 병변에 이름을 붙여 등록하고, **100원 동전과 함께** 찍으면 동전 검출 모델(YOLO, TFLite)이 동전을 찾아 **병변 최장축·등가 직경(mm)** 을 계산합니다.
- 측정 기록은 기기 안 Room DB에 저장되고, 병변마다 **최장축 변화 그래프**로 볼 수 있습니다.

### 🏥 그 밖의 기능
- **흑색종 위험요인 설문**(나이, 밝은 피부·일광화상 이력, 팔의 점 개수, 자외선 강한 지역 거주)으로 고위험군 여부 안내
- **주변 피부과 찾기**: 현재 위치 기준 카카오 로컬 검색 → 카카오맵 길찾기 연결
- **흑색종·ABCD 설명**, **촬영 가이드** 화면

---

## 📱 화면

> Android 에뮬레이터(Pixel 7)에서 저장소의 `app/src/main/assets/test_skin.jpg`(100원 동전과 점 사진)로 실제 앱을 돌려 찍은 화면입니다.

<table>
  <tr>
    <td align="center"><img src="docs/images/01_home.jpg" width="190" alt="홈"></td>
    <td align="center"><img src="docs/images/02_ai_input.jpg" width="190" alt="AI 분석 사진 입력"></td>
    <td align="center"><img src="docs/images/03_ai_result.jpg" width="190" alt="AI 분석 결과"></td>
  </tr>
  <tr>
    <td align="center"><b>① 홈</b><br>촬영·변화 추적·병원 찾기</td>
    <td align="center"><b>② 사진 입력</b><br>촬영 또는 갤러리, 병변 ROI 지정</td>
    <td align="center"><b>③ AI 결과</b><br>세 클래스 확률 (모반 65.9%)</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/04_shape_analysis.jpg" width="190" alt="형태 비교 분석"></td>
    <td align="center"><img src="docs/images/05_coin_detect.jpg" width="190" alt="동전 검출"></td>
    <td align="center"><img src="docs/images/06_measurement.jpg" width="190" alt="크기 측정"></td>
  </tr>
  <tr>
    <td align="center"><b>④ 형태 지표</b><br>A·B·C 참고 지표</td>
    <td align="center"><b>⑤ 동전 검출</b><br>YOLO가 100원 동전 인식</td>
    <td align="center"><b>⑥ 크기 측정</b><br>최장축(mm) 저장</td>
  </tr>
</table>

> ⚠️ ⑥에서는 ROI 안의 털과 주변 피부까지 병변 mask에 들어가, 최장축이 7.89 mm로 눈으로 본 점 크기보다 크게 나왔습니다. 밝기 기준 mask의 한계이며, ④의 A·B 값이 극단적인 것도 같은 이유입니다([한계](#️-한계와-향후-과제) 참고).

---

## 🧠 AI 모델

### 모델 요약

| 항목 | 피부 병변 분류 | 동전 검출 |
|---|---|---|
| 파일 | `app/src/main/assets/skin_classifier_efficientnetv2s_320_float32.tflite` (80.6MB) | `app/src/main/assets/coin_yolo_v3_640_float32.tflite` (12.3MB) |
| 구조 | EfficientNetV2-S (torchvision, ImageNet 사전학습) → 3클래스 미세조정 | YOLOv8n (Ultralytics), 클래스 1개(동전) |
| 입력 | `[1, 320, 320, 3]` float32, NHWC | `[1, 640, 640, 3]` float32 |
| 출력 | `[1, 3]` logits → 앱에서 softmax | `[1, 300, 6]` = (x1, y1, x2, y2, conf, cls) |
| 실행 | TensorFlow Lite 2.16.1, CPU, 온디바이스 | 같음, `conf ≥ 0.20`인 가장 높은 박스 1개 사용 |

### 학습 데이터

학습 노트북은 모두 [`training/`](training/)에 실행 결과(로그·지표)와 함께 공개합니다. 원본 노트북은 지워졌고, PC에 남아 있던 Jupyter 자동 저장본에서 복구했습니다(2026-12-01).

| 순서 | 노트북 | 날짜 | 내용 |
|---|---|---|---|
| 1 | [`01_initial_resnet18_colab.ipynb`](training/01_initial_resnet18_colab.ipynb) | 2026-03 | 초기 실험 (ResNet18, 224px, Colab) |
| 2 | [`02_efficientnet_v2_s_train.ipynb`](training/02_efficientnet_v2_s_train.ipynb) | 2026-03-31 | **최종 모델 1단계 학습** |
| 3 | [`03_efficientnet_v2_s_finetune_crop.ipynb`](training/03_efficientnet_v2_s_finetune_crop.ipynb) | 2026-04-02 | **최종 모델 2단계 미세조정** + Grad-CAM 점검 |
| 4 | [`04_export_classifier_onnx.ipynb`](training/04_export_classifier_onnx.ipynb) | 2026-05-08 | PyTorch → ONNX 변환 |
| 5 | [`05_coin_yolov8n_synthetic.ipynb`](training/05_coin_yolov8n_synthetic.ipynb) | 2026-05-05 | **동전 검출 모델** 합성 데이터 생성·학습 |

#### 데이터

네 데이터 모두 **Kaggle에서 받은 ISIC(국제피부영상협회) 영상의 재배포본**입니다. 받은 페이지는 기록이 남아 있지 않아, 폴더 구조와 장수로 원본을 대조했습니다(2026-12-01).

| 이름 | 장수 | 구조 | Kaggle 원본 대조 |
|---|---|---|---|
| dataset1 | 1,403 | `train/validation/test` × `nevus/melanoma/seborrheic_keratosis` | ISIC 2017 계열 3클래스. **정확한 Kaggle 페이지는 찾지 못함** |
| dataset2 | 2,750 | `train/valid/test` × 3클래스, 파일명 `ISIC_00000xx.jpg` | ✅ [Melanoma Detection Dataset](https://www.kaggle.com/datasets/wanderdust/skin-lesion-analysis-toward-melanoma-detection) (ISIC 2017 Part 3 전체 2,000 / 150 / 600, CC0). **ISIC 2017 test 600장 포함** |
| dataset4_ISIC | 1,151 | `db1·db2/images`, `masks`, `dermoscopyDB{train,val,test}.csv`(번호 1~2000 / 2001~2150 / 2151~) | ISIC 2017을 번호만 바꾸고 분할 mask를 함께 묶은 재배포본. **정확한 Kaggle 페이지는 찾지 못함**. 라벨 있는 train·val만 사용 |
| dataset5 | 907 | `Train/Test` × 클래스 폴더 | 🔎 [Skin Cancer ISIC](https://www.kaggle.com/datasets/nodoubttome/skin-cancer9-classesisic)(9클래스 2,357장) 중 3클래스만 쓴 것으로 추정 (폴더 구조 일치, 라이선스는 페이지에 "Other") |

> dataset1·2·4는 모두 ISIC 2017에서 나온 것이라 **같은 사진이 여러 데이터에 이름만 바뀌어 중복**돼 있을 가능성이 큽니다. 아래 누수의 원인 중 하나입니다.

#### 최종 분류 모델 (EfficientNetV2-S, 320px)

| | 1단계 학습 (노트북 2) | 2단계 미세조정 (노트북 3) |
|---|---|---|
| 데이터 | dataset1·2·4·5를 합친 **6,211장**(모반 3,421 · 흑색종 1,615 · 지루각화증 1,175)을 **무작위로** 학습 80% / 검증 10% / 테스트 10%로 나눔 | dataset4의 train·val 원본(1,001 / 150) + 병변 부분을 잘라 낸 사본(670 / 102) → 학습 1,671 / 검증 252 |
| 설정 | ImageNet 사전학습, 배치 8, **20 epoch**, AdamW(lr 1e-4, weight decay 1e-4), ReduceLROnPlateau, AMP | 1단계 가중치에서 시작, 배치 8, **8 epoch**, AdamW(lr 1e-5), ReduceLROnPlateau |
| 증강 | 좌우 뒤집기 0.5 · 상하 0.2 · 회전 ±20° | 좌우 0.5 · 상하 0.2 · 회전 ±15° |
| 결과 | 최고 검증 정확도 93.7%(18 epoch). 내부 테스트 622장: 정확도 90.5%, 흑색종 재현율 88.3%(n=162) | 검증 정확도 약 95%. Grad-CAM의 병변 안쪽 비율 평균 38%, 최고점이 병변 안에 있는 비율 44.7%(150장) |

- 2단계 가중치를 노트북 4에서 ONNX(`skin_classifier_efficientnetv2s_320.onnx`)로 바꿨습니다. **ONNX → TFLite 변환 단계의 노트북은 남아 있지 않습니다.**
- 🔴 **데이터 누수 확인:** dataset2에 ISIC 2017 test 600장이 들어 있고, 1단계에서 전체를 무작위로 나눴기 때문에 **ISIC 2017 test 이미지가 학습에 쓰였습니다.** 또 dataset2와 dataset4가 같은 ISIC 2017 이미지를 다른 이름으로 담고 있어, 같은 사진이 학습과 내부 테스트에 함께 들어갔을 수 있습니다. 내부 테스트 90.5%와 ISIC 2017 테스트 재채점 결과가 높게 나온 이유이며, 실제 성능은 [외부 데이터 평가](#-성능-검증)를 기준으로 봐야 합니다.

#### 동전 검출 모델 (YOLOv8n, 노트북 5)

- **합성 데이터:** ISIC 2017 더모스코피 사진 500장 위에 투명 배경 100원 동전 사진(앞·뒷면)을 붙여 만들었습니다. 동전 지름은 사진 폭의 18~32%, 병변 mask와 겹치는 면적은 2% 이하로 제한했습니다. 학습 353장 / 검증 78장.
- **학습:** `yolov8n.pt`에서 시작, 30 epoch, imgsz 640, 배치 8.
- **결과:** 합성 검증 78장에서 mAP50 0.995. **합성 사진 기준이라 실제 폰 사진의 동전 검출 성능을 뜻하지 않습니다.**
- 앱의 `coin_yolo_v3_640_float32.tflite`로 내보낸 TFLite 변환 노트북은 비어 있어, 이 실행 결과와 앱 파일이 정확히 같은 가중치인지는 확인하지 못했습니다. mm 환산 오차는 아직 정량 평가하지 않았습니다.

> 노트북 5의 실제 촬영 사진 출력 2장은 개인 사진이라 공개본에서 지웠습니다. 노트북의 경로(`C:\skin_ai_project\...`)는 학습 당시 PC 기준이며, 학습 데이터 이미지는 용량·라이선스 때문에 저장소에 넣지 않았습니다.

### 전처리 → 출력 해석 (앱 코드와 동일)

```
① 사용자가 ROI 지정 → 원본 사진에서 ROI만 잘라냄            (AiAnalysisActivity.cropBitmapByRoi)
② 320 × 320 bilinear 리사이즈                               (Bitmap.createScaledBitmap, filter=true)
③ 픽셀 / 255 → ImageNet 정규화  (x − mean) / std
     mean = [0.485, 0.456, 0.406],  std = [0.229, 0.224, 0.225]
④ TFLite 추론 → logits 3개 → softmax → 확률
⑤ 가장 큰 확률의 클래스를 예측으로 표시 (별도 임계값 없음, argmax)
```

**예시** — 저장소의 `app/src/main/assets/test_skin.jpg`를 그대로 넣은 결과(`eval/evaluate_tflite.py`의 전처리로 PC에서 재현):

| 단계 | 값 |
|---|---|
| 입력 텐서 | shape `(1, 320, 320, 3)`, 값 범위 −1.108 ~ 2.605 |
| logits | `[ 2.063, −1.962, −0.014 ]` |
| softmax 확률 | benign_nevus **87.5%** · melanoma 1.6% · seborrheic_keratosis 11.0% |
| 앱 표시 | 예측 `benign_nevus`, 흑색종 확률 1.6% |

> 확률은 "이 세 클래스 중 어디에 가까운가"이지 **흑색종일 실제 확률이 아닙니다.** 세 클래스 밖의 병변(예: 기저세포암)이 들어와도 셋 중 하나로 답합니다.

---

## 📏 성능 검증

<p align="center"><img src="assets/evaluation-overview.svg" alt="외부 평가 결과 · 진단 성능 아님" width="100%" /></p>


> 📅 2026-11-28 측정 · 앱에 들어간 TFLite 파일을 그대로 채점(원본 사진 전체 입력, ROI 자르기 없음) · 재현: [실행 방법 4](#4-성능-재현-선택)
> 결과 원본: [`eval/results/`](eval/results/) (세트별 지표 JSON + 이미지별 예측 CSV)

### 한눈에 보기

| 평가 데이터 | 장수 | 흑색종 민감도 | 흑색종 특이도 | 흑색종 AUC | 정확도 |
|---|---|---|---|---|---|
| ISIC 2017 공식 테스트 | 600 | 89.7% (105/117) | 99.8% | 0.998 | 97.7% |
| 🔴 **ISIC 2018 Task 3 테스트 (외부)** | 1,297 | **29.8% (51/171)** | 94.4% | **0.767** | 75.4% |
| ISIC 2018 Task 3 검증 (외부) | 166 | 33.3% (7/21) | 95.2% | 0.847 | 79.5% |

👉 **학습에 쓰지 않은 외부 데이터에서는 흑색종 10개 중 7개를 놓칩니다.** 앱의 실제 성능은 이쪽에 가깝다고 봅니다.

### 🔍 데이터 누수 확인

ISIC 2017 테스트에서만 성능이 비정상적으로 높습니다.

- ISIC 2017 챌린지 1위 팀의 흑색종 AUC가 약 0.87이었는데, 이 모델은 **0.998**입니다.
- 같은 모델이 외부 데이터(ISIC 2018)에서는 **0.767**로 떨어집니다. 촬영 기관 차이만으로는 설명하기 어려운 폭입니다.
- 복구한 학습 노트북(`training/02_efficientnet_v2_s_train.ipynb`)을 보면, ISIC 2017 test 600장이 들어 있는 dataset2를 다른 데이터와 합친 뒤 **무작위로 학습/검증/테스트를 나눴습니다.** 학습 이미지 원본은 보관돼 있지 않아 이미지별 해시 대조는 못 했지만, 학습 코드상 test 이미지가 학습에 들어간 것은 확실합니다.

**결론: ISIC 2017 테스트 이미지가 학습에 섞였습니다(데이터 누수 확인).** ISIC 2017 수치는 "앱의 전처리·추론 경로가 맞게 동작한다"는 확인으로만 쓰고, 성능의 근거로는 **ISIC 2018 외부 평가**를 씁니다.
참고로 누수가 없는 초기 실험(ResNet18, 자체 검증 118장)의 흑색종 재현율은 75.0%(27/36)였습니다.

### ISIC 2018 테스트 상세 (외부, 1,297장)

ISIC 2018은 7클래스입니다. `MEL`→흑색종, `NV`→모반, `BKL`→지루각화증으로 대응시켰습니다.
⚠️ `BKL`(양성 각화증)에는 지루각화증 외에 일광흑색점·편평태선양 각화증도 들어 있어 지루각화증 수치는 불리하게 나옵니다. **흑색종·모반 수치는 그대로 비교할 수 있습니다.**

| 클래스 | 민감도 | 특이도 | 정밀도 | AUC |
|---|---|---|---|---|
| 🔴 **melanoma** | **29.8%** (51/171) | 94.4% | 44.7% | 0.767 |
| benign_nevus | 96.2% (874/909) | 36.9% | 78.1% | 0.798 |
| seborrheic_keratosis (BKL) | 24.4% (53/217) | 99.0% | 82.8% | 0.732 |

**혼동행렬** (행: 정답, 열: 예측)

| | → 모반 | → 흑색종 | → 지루각화증 |
|---|---|---|---|
| 모반 (NV) | 874 | 25 | 10 |
| **흑색종 (MEL)** | **119** | 51 | 1 |
| 양성 각화증 (BKL) | 126 | 38 | 53 |

👉 모델이 **거의 모든 것을 "모반"으로 답하는 쪽으로 치우쳐** 있습니다. 놓친 흑색종 120장 중 119장이 모반으로 분류됐습니다.

**흑색종 경고 임계값을 낮추면** (흑색종 확률 ≥ t 이면 경고, ISIC 2018 테스트)

| t | 0.1 | 0.2 | 0.3 | 0.5 (≈ 현재 argmax) |
|---|---|---|---|---|
| 민감도 | 48.5% | 39.8% | 36.3% | 29.8% |
| 특이도 | 85.4% | 89.2% | 92.2% | 94.4% |

임계값을 0.1까지 낮춰도 민감도가 절반에 못 미칩니다. 임계값 조정만으로는 해결되지 않고 **재학습이 필요합니다.**

**모델 범위 밖 병변** (3클래스에 없는 215장): 모델은 이것도 셋 중 하나로 답합니다.

| 실제 | 장수 | → 모반 | → 흑색종 | → 지루각화증 |
|---|---|---|---|---|
| 기저세포암 (BCC) | 93 | 70 | 17 | 6 |
| 광선각화증·상피내암 (AKIEC) | 43 | 36 | 7 | 0 |
| 피부섬유종 (DF) | 44 | 43 | 0 | 1 |
| 혈관 병변 (VASC) | 35 | 31 | 2 | 2 |

👉 **악성인 기저세포암 93장 중 70장을 "양성 모반"으로** 답했습니다. "모반"이라는 결과가 안전하다는 뜻이 아님을 앱 안내에 분명히 해야 합니다.

### ISIC 2017 테스트 상세 (누수 의심, 참고용)

| 클래스 | 민감도 | 특이도 | 정밀도 | AUC |
|---|---|---|---|---|
| melanoma | 89.7% (105/117) | 99.8% | 99.1% | 0.998 |
| benign_nevus | 99.5% (391/393) | 94.7% | 97.3% | 0.997 |
| seborrheic_keratosis | 100% (90/90) | 99.6% | 97.8% | 1.000 |

---

## 📐 형태 지표(ABC)와 크기 측정

| 지표 | 계산 방법 (`AiAnalysisActivity.kt`, `TrackingActivity.kt`) | 낮음 / 보통 / 높음 경계 |
|---|---|---|
| **mask** | ROI를 흑백으로 바꾸고 **밝기 하위 25%** 픽셀을 병변 후보로 → 가장 큰 연결 영역만 남김 | — |
| **A 비대칭** | mask를 좌우·상하로 뒤집어 원본과 겹친 뒤 `1 − IoU`, 둘 중 큰 값 | 0.30 / 0.50 |
| **B 경계** | 원형도 `4π·면적 / 둘레²`를 구해 `1 − 원형도` (원에 가까울수록 0) | 0.25 / 0.45 |
| **C 색** | mask 안 HSV에서 색상(원형 평균) 흩어짐 40% + 채도 표준편차 30% + 명도 표준편차 30% | 0.30 / 0.60 |
| **D 크기** | 동전 박스 지름(px) = 가로·세로 평균 → **100원 동전 지름 24mm**로 px→mm 환산. 등가 직경 `√(4·면적/π)`, 최장축은 mask 점 사이 최대 거리 | — |

- 경계값은 임상 기준이 아니라 **개발 중 정한 값**입니다. 임상 ABCD 규칙(예: 직경 6mm)과 1:1로 대응하지 않습니다.
- 동전 크기 환산은 **병변과 동전이 같은 평면·같은 거리**에 있다고 가정합니다. 비스듬히 찍거나 동전이 일부 가려지면 오차가 커집니다.

---

## 🆚 유사 앱과 비교

| | **MelanoScan** | SkinVision | Miiskin |
|---|---|---|---|
| 핵심 기능 | 3클래스 분류 + ABC 지표 + 동전 기준 mm 크기 추적 | 사진 한 장으로 피부암 위험도 표시 | 미국 원격 피부과 진료·처방 + 피부 사진 기록 기능 |
| 판단 주체 | 앱의 AI (참고용) | 앱의 AI (위험도) | 원격 진료 의사 |
| 크기 측정 | ✅ 100원 동전으로 mm 환산 | 공개 자료로 확인 못 함 | 공개 자료로 확인 못 함 |
| 분석 위치 | ✅ **전부 기기 안**(온디바이스 TFLite) | 공개 자료로 확인 못 함 | 의사에게 사진 전송 |
| 사진 저장 | 앱 내부 저장소만, **클라우드 백업 제외** | 회사 개인정보처리방침에 따름 | 회사 개인정보처리방침에 따름 |
| 인터넷 | 병원 검색할 때만 | 필요 | 필요 |
| 인허가 | ❌ 없음 (학생 프로젝트) | EU MDR Class IIa 의료기기<sup>[S1]</sup> | 앱 자체 인허가 정보 확인 못 함 |
| 한국어 / 한국 동전 | ✅ | — | — |
| 근거 | 이 저장소 코드 | [회사 보도자료(2025)](https://www.skinvision.com/press-release/skinvision-earns-europes-top-medical-certification-for-ai-powered-skin-cancer-detection) | [App Store 앱 설명](https://apps.apple.com/us/app/miiskin-rx-dermatology-visits/id1214795331) |

> 비교 내용은 2026-12-01에 위 링크의 공식 자료로 다시 확인한 것입니다. 공식 자료에서 확인하지 못한 칸은 "확인 못 함"으로 두었습니다. 다른 앱의 성능은 공개된 동일 조건 수치가 없어 비교하지 않았습니다.
> [S1] SkinVision은 2025년 EU MDR Class IIa 인증을 받았다고 발표했습니다(회사 발표 기준).
> MelanoScan의 장점은 정확도가 아니라 **사진이 폰 밖으로 나가지 않는다는 점과 크기 변화를 mm로 남긴다는 점**입니다.

---

## 👤 개인 기여

팀 프로젝트 중 **김민우(minu2246)가 직접 구현한 부분**입니다.

| 부분 | 내용 | 관련 파일 |
|---|---|---|
| 🤖 AI 분석 | 사진 입력, ROI 지정, 320px 전처리·TFLite 분류, mask, A·B·C 계산 | [`AiAnalysisActivity.kt`](app/src/main/java/com/example/melanoscan/AiAnalysisActivity.kt), [`LesionMetrics.kt`](app/src/main/java/com/example/melanoscan/LesionMetrics.kt) |
| 📊 결과 화면 | AI 결과(3클래스 확률), 병변 형태 비교 분석 | [`AiResultActivity.kt`](app/src/main/java/com/example/melanoscan/AiResultActivity.kt), [`AbcdShapeAnalysisActivity.kt`](app/src/main/java/com/example/melanoscan/AbcdShapeAnalysisActivity.kt) |
| 📏 크기 측정 | YOLO 동전 검출, 100원 동전 기준 mm 환산, 최장축·등가 직경 | [`TrackingActivity.kt`](app/src/main/java/com/example/melanoscan/TrackingActivity.kt) |
| 💾 기록 | Room DB(병변·측정), 병변 선택, 기록·최장축 그래프 | [`AppDatabase.kt`](app/src/main/java/com/example/melanoscan/AppDatabase.kt), [`HistoryActivity.kt`](app/src/main/java/com/example/melanoscan/HistoryActivity.kt), `LesionSelectActivity.kt`, `MeasurementDetailActivity.kt` |
| 🏥 피부과 찾기 | 위치 권한, 카카오 로컬 API 검색, 카카오맵 연결 | [`Search_Hospital.kt`](app/src/main/java/com/example/melanoscan/Search_Hospital.kt) |
| 📖 안내 화면 | 흑색종·ABCD 설명, 촬영 가이드 | `MelanomaInfoActivity.kt`, `AbcdInfoActivity.kt`, `ShootingGuideActivity.kt` |
| 🎨 화면 디자인 | 앱 전체 UI | — |
| 🧠 모델 학습 | 초기 ResNet18 학습, 최종 EfficientNetV2-S 학습과 TFLite 변환, 동전 검출 YOLO 학습 | [`training/`](training/) 노트북 5개 ([학습 데이터](#학습-데이터) 참고) |

**교수님 피드백 이후 개선 작업 (2026-11-28 ~ 12-01)**

| 날짜 | 작업 | 커밋 |
|---|---|---|
| 11-28 | README 재작성, 평가 스크립트, 카카오 키 분리·백업 제외 | [`ceadba9`](https://github.com/minu2246/MelanoScan/commit/ceadba94567b81a2256f2b30ab21af7395c88596) |
| 11-28 | ISIC 2018 외부 평가, 데이터 누수 정황 반영 | [`9d5e4c5`](https://github.com/minu2246/MelanoScan/commit/9d5e4c5382cbbd59484fd7ea1382325cb57c0c13) |
| 11-29 | GitHub Actions 빌드·테스트 | [`c50b781`](https://github.com/minu2246/MelanoScan/commit/c50b781cb4f5e42f1d4395a13cb3ab1a798a955b) |
| 11-29 | 실제 앱 화면 6장, mask 측정 한계 | [`8bdd0ba`](https://github.com/minu2246/MelanoScan/commit/8bdd0ba6dc883c8ac85b0a182cc9286106c111a6) |
| 12-01 | 배경·비교표 출처, 초기 학습 노트북, 계산 코드 분리와 단위 테스트 11개 | [`809ef43`](https://github.com/minu2246/MelanoScan/commit/809ef43) |

> 개선 작업에는 AI 코딩 도구(Claude Code)를 함께 썼고, 커밋에 공동저자로 표시돼 있습니다. 평가 실행, 앱 빌드·화면 확인, 테스트 결과는 직접 돌려 확인했습니다.

---

## 🏗️ 구성

```
MelanoScan/
├── app/src/main/
│   ├── assets/                     # 🧠 TFLite 모델 2개 + 예시 이미지(test_skin.jpg)
│   └── java/com/example/melanoscan/
│       ├── MainActivity.kt              # 홈, 위험요인 설문
│       ├── AiAnalysisActivity.kt        # ROI 지정 → 분류 → mask·ABC 계산
│       ├── AiResultActivity.kt          # 분석 결과 화면
│       ├── AbcdShapeAnalysisActivity.kt # ABCD 보조 해석 화면
│       ├── TrackingActivity.kt          # 동전 검출 → mm 크기 측정
│       ├── HistoryActivity.kt           # 병변별 기록·최장축 그래프
│       ├── LesionSelectActivity.kt / MeasurementDetailActivity.kt
│       ├── LesionMetrics.kt             # 🧮 softmax·mask·A·B·mm 환산 (두 화면 공용, 단위 테스트 대상)
│       ├── AppDatabase.kt, *Entity.kt, *Dao.kt   # 💾 Room DB
│       ├── Search_Hospital.kt           # 🏥 주변 피부과 (카카오 로컬 API)
│       └── MelanomaInfoActivity.kt, AbcdInfoActivity.kt, ShootingGuideActivity.kt
├── eval/
│   ├── evaluate_tflite.py          # 📏 ISIC 2017/2018 채점 스크립트
│   └── results/                    # 채점 결과(JSON 지표, 이미지별 예측 CSV)
├── training/
│   └── 01~05_*.ipynb               # 🧪 학습 노트북 5개(초기 ResNet18, 최종 EfficientNetV2-S 2단계, ONNX 변환, 동전 YOLOv8n)
└── gradle/, build.gradle.kts
```

| 분야 | 사용 기술 |
|---|---|
| 앱 | Kotlin, Android SDK (minSdk 26 / targetSdk 36), 코드로 그린 화면(View) |
| AI 추론 | TensorFlow Lite 2.16.1 (CPU) |
| 저장 | Room 2.6.1 (SQLite), 앱 내부 저장소 |
| 위치·지도 | Google Play Services Location, 카카오 로컬 REST API, 카카오맵 링크 |
| 학습·평가 | PyTorch·torchvision (학습), Python + LiteRT (평가) |

---

## 🚀 실행 방법

Windows PowerShell 기준입니다. **Android Studio의 내장 JDK**(Gradle JDK: Embedded JDK)를 권장합니다.

### 1. 저장소 복제

ZIP 다운로드보다 `git clone`을 권장합니다(모델 파일 80MB 포함).

```powershell
git clone https://github.com/minu2246/MelanoScan
cd MelanoScan
```

### 2. 카카오 API 키 설정 (피부과 검색용)

키는 저장소에 넣지 않습니다. [카카오 개발자](https://developers.kakao.com/)에서 REST API 키를 받아 프로젝트 루트의 `local.properties`(Git 제외)에 적습니다.

```properties
KAKAO_REST_API_KEY=발급받은_REST_API_키
```

키가 없어도 빌드·AI 분석·크기 측정은 되고, 피부과 검색만 동작하지 않습니다.

### 3. 빌드와 설치

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

에뮬레이터 또는 USB 디버깅을 켠 실제 기기가 연결돼 있어야 `installDebug`가 됩니다.

### 4. 성능 재현 (선택)

```powershell
pip install ai-edge-litert numpy pillow scikit-learn
python eval/evaluate_tflite.py --images <ISIC2018_Task3_Test_Input 폴더> --labels <ISIC2018_Task3_Test_GroundTruth.csv> --name isic2018_test
python eval/evaluate_tflite.py --images <ISIC-2017_Test_v2_Data 폴더> --labels <ISIC-2017_Test_v2_Part3_GroundTruth.csv> --name isic2017_test
```

데이터는 [ISIC Challenge 데이터](https://challenge.isic-archive.com/data/)에서 받습니다. ISIC 2018 Task 3 테스트 이미지는 약 420MB, ISIC 2017 테스트 이미지는 약 5.8GB입니다.

### 5. 단위 테스트

```powershell
.\gradlew testDebugUnitTest
```

AI 분석·크기 측정 화면이 함께 쓰는 계산을 [`LesionMetrics.kt`](app/src/main/java/com/example/melanoscan/LesionMetrics.kt)로 모으고, [`LesionMetricsTest.kt`](app/src/test/java/com/example/melanoscan/LesionMetricsTest.kt)에서 **11개 테스트**로 검사합니다. push마다 GitHub Actions에서도 돌아갑니다.

| 검사 대상 | 확인하는 것 |
|---|---|
| 동전 기준 mm 환산 | 동전 240px일 때 50px → 5.0mm |
| softmax | 위 README 예시 logits가 87.5% / 1.6% / 11.0%로 나오는지, 큰 logit에서도 값이 깨지지 않는지 |
| percentile·가장 큰 영역 | mask 밝기 기준값, 대각선은 이어지지 않는 4방향 연결 |
| A 비대칭 | 정사각형은 0, L자는 0.5 초과, 점 10개 미만은 0 |
| B 경계 | 정사각형이 공식대로 1 − π/4, 빗살 모양이 정사각형보다 큼 |

> 화면 흐름, 카메라 입력, TFLite 추론 자체는 이 테스트 범위 밖입니다(화면은 [📱 화면](#-화면)에서 에뮬레이터로 확인).

📱 빌드 없이 폰에 설치하려면 [APK 다운로드(Google Drive)](https://drive.google.com/file/d/1Dogq2QlovYAskkoeOfdv8ijDAhfgXrXz/view)를 이용하세요.

---

## 🔒 개인정보 원칙

- 📴 **사진 분석은 모두 폰 안에서** 합니다. 병변 사진·분석 결과·측정 기록을 서버로 보내지 않습니다.
- 💾 사진과 측정 기록은 **앱 내부 저장소와 Room DB에만** 저장됩니다.
- ☁️ 건강 정보가 Google 클라우드 백업이나 기기 이전으로 빠져나가지 않도록 `allowBackup="false"`와 `data_extraction_rules.xml`에서 **모든 앱 데이터를 백업 대상에서 제외**했습니다.
- 📍 위치는 **피부과 검색을 누를 때만** 쓰며, 이때 현재 좌표가 카카오 로컬 API로 전송됩니다. 사진이나 분석 결과는 함께 보내지 않습니다.
- 🔑 외부 API 키는 소스에 두지 않고 `local.properties` → `BuildConfig`로 주입합니다.
- 🗑️ 병변은 기록 화면에서 언제든 삭제할 수 있습니다.

---

## ⚠️ 한계와 향후 과제

| 한계 | 내용 | 향후 과제 |
|---|---|---|
| **환자 단위 분할 확인 불가** | ISIC 2017은 환자 ID를 제공하지 않아, 같은 환자의 다른 병변이 학습·테스트에 나뉘어 들어갔는지 확인할 수 없습니다. ISIC가 정한 공식 split을 그대로 썼습니다 | `patient_id`가 있는 ISIC 2019/2020으로 **환자 단위 분할** 재학습·재평가 |
| 🔴 **외부 데이터 흑색종 민감도 29.8%** | ISIC 2018에서 흑색종 대부분을 모반으로 분류합니다. 임계값을 0.1로 낮춰도 48.5%입니다 | 출처 기록이 있는 데이터(ISIC 2019/2020, HAM10000)로 **재학습**, 흑색종 가중치 상향, 외부 세트로 모델 선택 |
| 🔴 **ISIC 2017 테스트 누수 (확인됨)** | 학습 노트북에서 ISIC 2017 test가 포함된 dataset2를 무작위 분할해 학습에 썼습니다. ISIC 2017 테스트 AUC 0.998 vs 외부 0.767 | 재학습할 때 공식 test를 학습에서 빼고, 학습 이미지 목록·해시를 저장소에 남겨 평가 세트와의 중복을 자동 검사 |
| **3클래스 밖 병변** | 기저세포암 93장 중 70장을 "양성 모반"으로 답했습니다 | 7클래스(ISIC 2018) 이상으로 확장하거나 "판단 불가" 출력 추가, 앱 안내 문구 보강 |
| **촬영 조건 차이** | 학습·평가는 더모스코피 사진, 앱 사용은 일반 폰 카메라 사진입니다 | 폰 카메라 사진 테스트셋 확보, 촬영 가이드 강화 |
| **학습 재현성** | 학습 노트북은 공개했지만 dataset1·4의 정확한 Kaggle 페이지, 학습 이미지 원본, ONNX→TFLite 변환 단계가 남아 있지 않습니다 | 출처가 분명한 데이터로 재학습하고 데이터 목록·변환 스크립트까지 저장소에 남김 |
| **동전 검출 검증** | 동전 모델은 합성 사진(검증 mAP50 0.995)으로만 평가했고, 실제 폰 사진 검출률과 mm 환산 오차는 정량 평가하지 않았습니다 | 자로 잰 병변을 동전과 함께 찍은 실제 사진으로 측정 오차 평가 |
| **밝기 기준 mask** | 작은 점을 넉넉한 ROI로 잡으면 털·그늘까지 mask에 들어가 크기와 A·B 값이 커집니다(화면 ⑥: 최장축 7.89 mm) | 털 제거 전처리, 학습 기반 분할 모델로 교체 |
| **피부색 다양성** | ISIC 데이터는 밝은 피부색 비중이 높습니다 | 한국인 피부 사진 검증 |

> 본 저장소의 수치는 공개 데이터 기준이며, 의료기기 성능이나 임상적 유용성을 입증하지 않습니다.
