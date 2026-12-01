package com.example.melanoscan

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

/** LesionMetrics.kt의 계산을 화면 없이 검사한다. */
class LesionMetricsTest {

    private fun square(size: Int, x0: Int = 0, y0: Int = 0) =
        (0 until size).flatMap { y -> (0 until size).map { x -> Pair(x0 + x, y0 + y) } }

    // ---- 크기 환산 ----

    @Test
    fun pxToMm_usesCoinDiameterAsScale() {
        // 동전이 240px이면 1px = 0.1mm → 50px = 5mm
        assertEquals(5.0, pxToMm(50.0, coinPx = 240.0), 1e-9)
        assertEquals(24.0, pxToMm(240.0, coinPx = 240.0), 1e-9)
    }

    // ---- softmax ----

    @Test
    fun softmax_reproducesReadmeExample() {
        // README "전처리 → 출력 해석" 예시의 logits
        val p = softmax(floatArrayOf(2.063f, -1.962f, -0.014f))
        assertEquals(0.875f, p[0], 0.001f)
        assertEquals(0.016f, p[1], 0.001f)
        assertEquals(0.110f, p[2], 0.001f)
        assertEquals(1f, p.sum(), 1e-5f)
    }

    @Test
    fun softmax_staysFiniteForLargeLogits() {
        val p = softmax(floatArrayOf(1000f, 999f, -1000f))
        assertTrue(p.all { it.isFinite() })
        assertEquals(1f, p.sum(), 1e-5f)
        assertTrue(p[0] > p[1] && p[1] > p[2])
    }

    // ---- mask 만들기 ----

    @Test
    fun percentileValue_picksValueAtRank() {
        val values = IntArray(101) { 100 - it } // 100..0, 섞인 순서
        assertEquals(25, percentileValue(values, 25f))
        assertEquals(0, percentileValue(values, 0f))
        assertEquals(100, percentileValue(values, 100f))
        assertEquals(100, percentileValue(values, 150f)) // 범위 밖은 잘라 냄
        assertEquals(0, percentileValue(IntArray(0), 25f))
    }

    @Test
    fun keepLargestComponent_keepsOnlyBiggestFourConnectedRegion() {
        val rows = listOf(
            "##....",
            "##..##",
            "....##",
            "....##",
        )
        val binary = rows.map { r -> BooleanArray(r.length) { r[it] == '#' } }.toTypedArray()
        val kept = keepLargestComponent(binary)
        val expected = listOf(
            "......",
            "....##",
            "....##",
            "....##",
        )
        expected.forEachIndexed { y, r ->
            assertArrayEquals(BooleanArray(r.length) { r[it] == '#' }, kept[y])
        }
    }

    @Test
    fun keepLargestComponent_doesNotJoinDiagonals() {
        val binary = arrayOf(
            booleanArrayOf(true, false),
            booleanArrayOf(false, true),
        )
        val kept = keepLargestComponent(binary)
        assertEquals(1, kept.sumOf { row -> row.count { it } })
    }

    // ---- A 비대칭 ----

    @Test
    fun asymmetry_isZeroForSymmetricSquare() {
        assertEquals(0.0, calculateAsymmetryScore(square(10)), 1e-9)
    }

    @Test
    fun asymmetry_isHighForLShape() {
        // 10x10 상자에서 왼쪽 세로줄 + 아래 가로줄만 채운 L자
        val l = (0 until 10).map { Pair(0, it) } + (1 until 10).map { Pair(it, 9) }
        assertTrue(calculateAsymmetryScore(l) > 0.5)
    }

    @Test
    fun asymmetry_ignoresTooFewPoints() {
        assertEquals(0.0, calculateAsymmetryScore(listOf(Pair(0, 0), Pair(5, 3))), 1e-9)
    }

    // ---- B 경계 ----

    @Test
    fun border_matchesCircularityFormulaForSquare() {
        // 정사각형: 면적 n², 둘레 4n → 원형도 π/4 → B = 1 − π/4
        assertEquals(1 - PI / 4, calculateBorderIrregularityScore(square(20)), 1e-9)
    }

    @Test
    fun border_isHigherForJaggedEdge() {
        // 빗살 모양: 아래 띠 + 위로 뻗은 이빨들
        val comb = (0 until 20).map { Pair(it, 19) } +
            (0 until 20 step 2).flatMap { x -> (0 until 19).map { y -> Pair(x, y) } }
        assertTrue(calculateBorderIrregularityScore(comb) > calculateBorderIrregularityScore(square(20)))
    }
}
