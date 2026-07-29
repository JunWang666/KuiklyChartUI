package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ChartMathTest {
    @Test
    fun niceScaleContainsRawRangeAndProducesTicks() {
        val scale = ChartMath.niceScale(3.2f, 96.8f, 5)

        assertTrue(scale.minimum <= 3.2f)
        assertTrue(scale.maximum >= 96.8f)
        assertTrue(scale.step > 0f)
        assertTrue(scale.ticks.size >= 5)
    }

    @Test
    fun equalValuesStillProduceUsableScale() {
        val scale = ChartMath.niceScale(5f, 5f, 5)

        assertTrue(scale.minimum < 5f)
        assertTrue(scale.maximum > 5f)
    }

    @Test
    fun barScaleIncludesZero() {
        val series = sampleSeries(ChartType.BAR, listOf(10f, 20f))
        val scale = ChartMath.valueScale(ChartConfig(series = listOf(series)))

        assertTrue(scale.minimum <= 0f)
        assertTrue(scale.maximum >= 20f)
    }

    @Test
    fun pannedCategoryPositionsUseClampedViewport() {
        val plot = PlotRect(10f, 0f, 110f, 100f)

        assertEquals(35f, ChartMath.categoryX(0, 2, plot, 1f, 0f))
        assertEquals(0f, ChartMath.clampedOffset(plot.width, 2f, 10f))
        assertEquals(-100f, ChartMath.clampedOffset(plot.width, 2f, -999f))
    }

    @Test
    fun hitTestingPrefersBarsAndFindsNearbyPoints() {
        val series = sampleSeries(ChartType.LINE, listOf(10f))
        val selection = ChartSelection(series, 0, series.points.first(), 0, 20f, 20f)
        val point = ChartHit.Point(selection, 20f, 20f)
        val bar = ChartHit.Bar(selection, 40f, 10f, 60f, 80f)

        assertEquals(bar, ChartMath.nearestHit(listOf(point, bar), 50f, 40f, 4f))
        assertNotNull(ChartMath.nearestHit(listOf(point), 22f, 21f, 4f))
    }

    @Test
    fun chartDslBuildsLineBarAndAreaSeries() {
        val scope = ChartScope().apply {
            title = "Sales"
            line("Trend") { points("Mon" to 1, "Tue" to 2.5f) }
            bars("Compare") {
                points("Mon" to 2, "Tue" to 4)
                colors(Color.RED, Color.GREEN)
                showValueLabels = true
            }
            area("Forecast") { points("Mon" to 1, "Tue" to 3) }
        }

        val config = scope.build()
        assertEquals("Sales", config.title)
        assertEquals(listOf(ChartType.LINE, ChartType.BAR, ChartType.AREA), config.series.map { it.type })
        assertEquals(2, config.series[1].barColors.size)
        assertTrue(config.series[1].showValueLabels)
    }

    private fun sampleSeries(type: ChartType, values: List<Float>): ChartSeries {
        return ChartSeries(
            name = "sample",
            type = type,
            points = values.mapIndexed { index, value -> ChartPoint(index.toString(), value) },
            color = Color.BLUE,
            fillColor = Color(0x333B82F6),
            lineWidth = 2f,
            showPoints = true,
            showValueLabels = false,
            barColors = emptyList(),
            barWidthRatio = 0.72f
        )
    }
}
