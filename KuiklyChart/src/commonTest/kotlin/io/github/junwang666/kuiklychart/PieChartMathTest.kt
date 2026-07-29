package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color
import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PieChartMathTest {
    private val slices = listOf(
        PieSlice("A", 50f, Color.RED),
        PieSlice("B", 30f, Color.GREEN),
        PieSlice("C", 20f, Color.BLUE)
    )

    @Test
    fun sectorsCoverOneFullCircle() {
        val sectors = PieChartMath.sectors(slices)

        assertEquals(3, sectors.size)
        assertTrue(kotlin.math.abs(sectors.sumOf { it.percentage.toDouble() } - 1.0) < 0.0001)
        assertTrue(
            kotlin.math.abs(sectors.sumOf { it.sweepAngle.toDouble() } - 2.0 * PI) < 0.0001
        )
    }

    @Test
    fun hitTestFindsSectorAcrossNormalizedAngleBoundary() {
        val sectors = PieChartMath.sectors(slices)

        val top = PieChartMath.hitTest(
            x = 100f,
            y = 30f,
            centerX = 100f,
            centerY = 100f,
            innerRadius = 0f,
            outerRadius = 80f,
            sectors = sectors
        )

        assertNotNull(top)
        assertEquals(0, top.index)
    }

    @Test
    fun donutHoleAndOutsideRadiusDoNotHit() {
        val sectors = PieChartMath.sectors(slices)

        assertNull(PieChartMath.hitTest(100f, 100f, 100f, 100f, 30f, 80f, sectors))
        assertNull(PieChartMath.hitTest(200f, 100f, 100f, 100f, 30f, 80f, sectors))
    }

    @Test
    fun donutDslBuildsConfiguredSlicesAndLabels() {
        val scope = PieChartScope(defaultInnerRadiusRatio = 0.58f).apply {
            title = "Share"
            centerText = "Total"
            slice("Android", 60, Color.GREEN)
            slice("iOS", 40, Color.BLUE)
            labels {
                showLabel = true
                showPercentage = true
            }
        }

        val config = scope.build()
        assertEquals(2, config.slices.size)
        assertEquals(0.58f, config.style.innerRadiusRatio)
        assertTrue(config.labels.showLabel)
        assertEquals("Total", config.centerText)
    }

    @Test
    fun pieDslRejectsNonPositiveValues() {
        val scope = PieChartScope(defaultInnerRadiusRatio = 0f)

        assertFailsWith<IllegalArgumentException> {
            scope.slice("invalid", 0)
        }
    }
}
