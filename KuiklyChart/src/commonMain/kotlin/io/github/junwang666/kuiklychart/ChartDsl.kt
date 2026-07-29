/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewContainer

/** Builder used by [Chart], [LineChart], and [BarChart]. */
@KuiklyChartDsl
class ChartScope internal constructor(
    private val acceptedTypes: Set<ChartType> = ChartType.entries.toSet()
) {
    var title: String = ""
    var height: Float = 280f
    var width: Float? = null

    private val seriesBuilders = mutableListOf<SeriesBuilder>()
    private var xAxisBuilder = AxisBuilder()
    private var yAxisBuilder = AxisBuilder()
    private var gridBuilder = GridBuilder()
    private var legendBuilder = LegendBuilder()
    private var interactionBuilder = InteractionBuilder()
    private var styleBuilder = ChartStyleBuilder()

    internal var pointSelectedHandler: ((ChartSelection) -> Unit)? = null
    internal var viewportChangedHandler: ((ChartViewport) -> Unit)? = null

    /** Adds a trend line series. */
    fun line(name: String, init: LineSeriesBuilder.() -> Unit) {
        require(ChartType.LINE in acceptedTypes) { "line series is not supported by this chart entry" }
        seriesBuilders += LineSeriesBuilder(name, seriesBuilders.size).apply(init)
    }

    /** Adds a grouped bar series. */
    fun bars(name: String, init: BarSeriesBuilder.() -> Unit) {
        require(ChartType.BAR in acceptedTypes) { "bar series is not supported by this chart entry" }
        seriesBuilders += BarSeriesBuilder(name, seriesBuilders.size).apply(init)
    }

    /** Adds an area series. Area rendering is an optional extension over a line series. */
    fun area(name: String, init: AreaSeriesBuilder.() -> Unit) {
        require(ChartType.AREA in acceptedTypes) { "area series is not supported by this chart entry" }
        seriesBuilders += AreaSeriesBuilder(name, seriesBuilders.size).apply(init)
    }

    fun xAxis(init: AxisBuilder.() -> Unit) {
        xAxisBuilder.apply(init)
    }

    fun yAxis(init: AxisBuilder.() -> Unit) {
        yAxisBuilder.apply(init)
    }

    fun grid(init: GridBuilder.() -> Unit) {
        gridBuilder.apply(init)
    }

    fun legend(init: LegendBuilder.() -> Unit) {
        legendBuilder.apply(init)
    }

    fun interaction(init: InteractionBuilder.() -> Unit) {
        interactionBuilder.apply(init)
    }

    fun style(init: ChartStyleBuilder.() -> Unit) {
        styleBuilder.apply(init)
    }

    /** Receives taps on line points, area points, or bars. */
    fun onPointSelected(handler: (ChartSelection) -> Unit) {
        pointSelectedHandler = handler
    }

    /** Receives pan and pinch viewport updates. */
    fun onViewportChanged(handler: (ChartViewport) -> Unit) {
        viewportChangedHandler = handler
    }

    internal fun build(): ChartConfig {
        return ChartConfig(
            title = title,
            series = seriesBuilders.map(SeriesBuilder::build),
            xAxis = xAxisBuilder.build(),
            yAxis = yAxisBuilder.build(),
            grid = gridBuilder.build(),
            legend = legendBuilder.build(),
            interaction = interactionBuilder.build(),
            style = styleBuilder.build()
        )
    }
}

@KuiklyChartDsl
sealed class SeriesBuilder protected constructor(
    private val name: String,
    private val type: ChartType,
    paletteIndex: Int
) {
    private val mutablePoints = mutableListOf<ChartPoint>()

    var color: Color = ChartDefaults.seriesColors[paletteIndex % ChartDefaults.seriesColors.size]
    var fillColor: Color = ChartDefaults.areaColors[paletteIndex % ChartDefaults.areaColors.size]
    var lineWidth: Float = 2f
    var showPoints: Boolean = true
    var showValueLabels: Boolean = false
    var barWidthRatio: Float = 0.72f
    val barColors: MutableList<Color> = mutableListOf()

    /** Replaces all points in this series. */
    fun points(vararg values: Pair<String, Number>) {
        mutablePoints.clear()
        values.forEach { (label, value) ->
            mutablePoints += ChartPoint(label, value.toFloat())
        }
    }

    /** Adds a single categorized point. */
    fun point(label: String, value: Number) {
        mutablePoints += ChartPoint(label, value.toFloat())
    }

    /** Sets per-bar colors; colors repeat when fewer colors than points are supplied. */
    fun colors(vararg colors: Color) {
        barColors.clear()
        barColors.addAll(colors)
    }

    internal fun build(): ChartSeries {
        require(mutablePoints.isNotEmpty()) { "series '$name' must contain at least one point" }
        require(lineWidth > 0f) { "lineWidth must be greater than zero" }
        require(barWidthRatio > 0f && barWidthRatio <= 1f) {
            "barWidthRatio must be in (0, 1]"
        }
        return ChartSeries(
            name = name,
            type = type,
            points = mutablePoints.toList(),
            color = color,
            fillColor = fillColor,
            lineWidth = lineWidth,
            showPoints = showPoints,
            showValueLabels = showValueLabels,
            barColors = barColors.toList(),
            barWidthRatio = barWidthRatio
        )
    }
}

class LineSeriesBuilder internal constructor(name: String, paletteIndex: Int) :
    SeriesBuilder(name, ChartType.LINE, paletteIndex)

class BarSeriesBuilder internal constructor(name: String, paletteIndex: Int) :
    SeriesBuilder(name, ChartType.BAR, paletteIndex) {
    init {
        showPoints = false
    }
}

class AreaSeriesBuilder internal constructor(name: String, paletteIndex: Int) :
    SeriesBuilder(name, ChartType.AREA, paletteIndex)

@KuiklyChartDsl
class AxisBuilder internal constructor() {
    var visible: Boolean = true
    var title: String = ""
    var labelColor: Color = Color(0xFF667085)
    var lineColor: Color = Color(0xFF98A2B3)
    var labelFontSize: Float = 11f
    var tickCount: Int = 5
    var minimum: Float? = null
    var maximum: Float? = null
    var labelFormatter: (Float) -> String = ChartFormat::number

    internal fun build(): AxisConfig {
        require(tickCount >= 2) { "tickCount must be at least 2" }
        require(minimum == null || maximum == null || minimum!! < maximum!!) {
            "axis minimum must be smaller than maximum"
        }
        return AxisConfig(
            visible,
            title,
            labelColor,
            lineColor,
            labelFontSize,
            tickCount,
            minimum,
            maximum,
            labelFormatter
        )
    }
}

@KuiklyChartDsl
class GridBuilder internal constructor() {
    var horizontalVisible: Boolean = true
    var verticalVisible: Boolean = false
    var color: Color = Color(0xFFE4E7EC)
    var lineWidth: Float = 1f
    var dashed: Boolean = true

    internal fun build(): GridConfig {
        require(lineWidth > 0f) { "grid lineWidth must be greater than zero" }
        return GridConfig(horizontalVisible, verticalVisible, color, lineWidth, dashed)
    }
}

@KuiklyChartDsl
class LegendBuilder internal constructor() {
    var visible: Boolean = true
    var textColor: Color = Color(0xFF344054)
    var fontSize: Float = 11f

    internal fun build(): LegendConfig = LegendConfig(visible, textColor, fontSize)
}

@KuiklyChartDsl
class InteractionBuilder internal constructor() {
    var enabled: Boolean = true
    var selectionRadius: Float = 24f
    var panEnabled: Boolean = true
    var zoomEnabled: Boolean = true
    var minimumZoom: Float = 1f
    var maximumZoom: Float = 4f

    internal fun build(): InteractionConfig {
        require(selectionRadius > 0f) { "selectionRadius must be greater than zero" }
        require(minimumZoom > 0f && maximumZoom >= minimumZoom) {
            "zoom range is invalid"
        }
        return InteractionConfig(
            enabled,
            selectionRadius,
            panEnabled,
            zoomEnabled,
            minimumZoom,
            maximumZoom
        )
    }
}

@KuiklyChartDsl
class ChartStyleBuilder internal constructor() {
    var backgroundColor: Color = Color.WHITE
    var titleColor: Color = Color(0xFF101828)
    var titleFontSize: Float = 16f
    var plotPaddingLeft: Float = 48f
    var plotPaddingTop: Float = 44f
    var plotPaddingRight: Float = 16f
    var plotPaddingBottom: Float = 42f
    var selectedPointColor: Color = Color(0xFFF79009)
    var selectedPointRadius: Float = 6f

    internal fun build(): ChartStyle {
        return ChartStyle(
            backgroundColor,
            titleColor,
            titleFontSize,
            plotPaddingLeft,
            plotPaddingTop,
            plotPaddingRight,
            plotPaddingBottom,
            selectedPointColor,
            selectedPointRadius
        )
    }
}

/** Adds a mixed line, bar, and area chart using a single declarative DSL. */
fun ViewContainer<*, *>.Chart(init: ChartScope.() -> Unit) {
    addConfiguredChart(ChartScope().apply(init))
}

/** Adds a line-only chart. */
fun ViewContainer<*, *>.LineChart(init: ChartScope.() -> Unit) {
    addConfiguredChart(ChartScope(setOf(ChartType.LINE)).apply(init))
}

/** Adds a bar-only chart. */
fun ViewContainer<*, *>.BarChart(init: ChartScope.() -> Unit) {
    addConfiguredChart(ChartScope(setOf(ChartType.BAR)).apply(init))
}

private fun ViewContainer<*, *>.addConfiguredChart(scope: ChartScope) {
    val config = scope.build()
    addChild(ChartView()) {
        attr {
            chartConfig(config)
            height(scope.height)
            if (scope.width == null) {
                alignSelfStretch()
            } else {
                width(scope.width!!)
            }
        }
        event {
            pointSelectedHandler = scope.pointSelectedHandler
            viewportChangedHandler = scope.viewportChangedHandler
        }
    }
}
