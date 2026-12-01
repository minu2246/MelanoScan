package com.example.melanoscan

import kotlin.math.PI
import kotlin.math.exp

// AI 분석(AiAnalysisActivity)과 크기 측정(TrackingActivity)이 함께 쓰는 계산.
// 화면 코드와 분리해 단위 테스트(LesionMetricsTest)로 검증한다.

/** 100원 동전 지름(mm). 크기 환산의 기준. */
const val COIN_100_WON_MM = 24.0

/** 동전 지름(px)을 기준으로 px 길이를 mm로 바꾼다. 병변과 동전이 같은 평면에 있다고 가정한다. */
internal fun pxToMm(lengthPx: Double, coinPx: Double, coinMm: Double = COIN_100_WON_MM): Double =
    lengthPx / coinPx * coinMm

/** logits → 확률. 가장 큰 logit을 빼서 overflow를 막는다. */
internal fun softmax(logits: FloatArray): FloatArray {
    val maxLogit = logits.maxOrNull() ?: 0f

    val exps = logits.map {
        exp((it - maxLogit).toDouble())
    }

    val sum = exps.sum()

    return exps.map {
        (it / sum).toFloat()
    }.toFloatArray()
}

/** 정렬한 값에서 percentile(0~100) 위치의 값. 병변 mask의 밝기 기준을 정할 때 쓴다. */
internal fun percentileValue(values: IntArray, percentile: Float): Int {
    if (values.isEmpty()) return 0

    val sorted = values.copyOf()
    sorted.sort()

    val p = percentile.coerceIn(0f, 100f)
    val index = ((p / 100f) * (sorted.size - 1)).toInt()

    return sorted[index]
}

/** 4방향으로 이어진 영역 중 가장 큰 것만 남긴다. */
internal fun keepLargestComponent(binary: Array<BooleanArray>): Array<BooleanArray> {
    val h = binary.size
    val w = binary[0].size

    val visited = Array(h) { BooleanArray(w) }
    val largest = mutableListOf<Pair<Int, Int>>()

    val dirs = arrayOf(
        Pair(1, 0),
        Pair(-1, 0),
        Pair(0, 1),
        Pair(0, -1)
    )

    for (row in 0 until h) {
        for (col in 0 until w) {
            if (!binary[row][col] || visited[row][col]) continue

            val component = mutableListOf<Pair<Int, Int>>()
            val queue: ArrayDeque<Pair<Int, Int>> = ArrayDeque()

            visited[row][col] = true
            queue.add(Pair(row, col))

            while (!queue.isEmpty()) {
                val current = queue.removeFirst()
                component.add(current)

                for (d in dirs) {
                    val nr = current.first + d.first
                    val nc = current.second + d.second

                    if (nr < 0 || nr >= h || nc < 0 || nc >= w) continue
                    if (visited[nr][nc]) continue
                    if (!binary[nr][nc]) continue

                    visited[nr][nc] = true
                    queue.add(Pair(nr, nc))
                }
            }

            if (component.size > largest.size) {
                largest.clear()
                largest.addAll(component)
            }
        }
    }

    val result = Array(h) { BooleanArray(w) }

    for (p in largest) {
        result[p.first][p.second] = true
    }

    return result
}

/** A(비대칭): mask를 좌우·상하로 뒤집어 겹친 뒤 1 − IoU, 둘 중 큰 값. 점이 10개 미만이면 0. */
internal fun calculateAsymmetryScore(points: List<Pair<Int, Int>>): Double {
    if (points.size < 10) return 0.0

    val minX = points.minOf { it.first }
    val maxX = points.maxOf { it.first }
    val minY = points.minOf { it.second }
    val maxY = points.maxOf { it.second }

    val w = maxX - minX + 1
    val h = maxY - minY + 1

    if (w <= 2 || h <= 2) return 0.0

    val mask = Array(h) { BooleanArray(w) }

    for (p in points) {
        val x = p.first - minX
        val y = p.second - minY

        if (x in 0 until w && y in 0 until h) {
            mask[y][x] = true
        }
    }

    val horizontalScore = flippedIouDifference(mask, flipHorizontal = true)
    val verticalScore = flippedIouDifference(mask, flipHorizontal = false)

    return maxOf(horizontalScore, verticalScore).coerceIn(0.0, 1.0)
}

internal fun flippedIouDifference(
    mask: Array<BooleanArray>,
    flipHorizontal: Boolean
): Double {
    val h = mask.size
    val w = mask[0].size

    var intersection = 0
    var union = 0

    for (y in 0 until h) {
        for (x in 0 until w) {
            val original = mask[y][x]

            val fx: Int
            val fy: Int

            if (flipHorizontal) {
                fx = w - 1 - x
                fy = y
            } else {
                fx = x
                fy = h - 1 - y
            }

            val flipped = mask[fy][fx]

            if (original && flipped) intersection++
            if (original || flipped) union++
        }
    }

    if (union == 0) return 0.0

    val iou = intersection.toDouble() / union.toDouble()
    return 1.0 - iou
}

/** B(경계): 1 − 원형도(4π·면적/둘레²). 원에 가까울수록 0. 점이 10개 미만이면 0. */
internal fun calculateBorderIrregularityScore(points: List<Pair<Int, Int>>): Double {
    if (points.size < 10) return 0.0

    val minX = points.minOf { it.first }
    val maxX = points.maxOf { it.first }
    val minY = points.minOf { it.second }
    val maxY = points.maxOf { it.second }

    val w = maxX - minX + 1
    val h = maxY - minY + 1

    if (w <= 2 || h <= 2) return 0.0

    val mask = Array(h) { BooleanArray(w) }

    for (p in points) {
        val x = p.first - minX
        val y = p.second - minY

        if (x in 0 until w && y in 0 until h) {
            mask[y][x] = true
        }
    }

    val area = points.size.toDouble()
    var perimeter = 0.0

    val dirs = arrayOf(
        Pair(1, 0),
        Pair(-1, 0),
        Pair(0, 1),
        Pair(0, -1)
    )

    for (y in 0 until h) {
        for (x in 0 until w) {
            if (!mask[y][x]) continue

            for (d in dirs) {
                val nx = x + d.first
                val ny = y + d.second

                if (nx < 0 || nx >= w || ny < 0 || ny >= h || !mask[ny][nx]) {
                    perimeter += 1.0
                }
            }
        }
    }

    if (perimeter <= 0.0) return 0.0

    val circularity = (4.0 * PI * area) / (perimeter * perimeter)
    val bScore = 1.0 - circularity.coerceIn(0.0, 1.0)

    return bScore.coerceIn(0.0, 1.0)
}
