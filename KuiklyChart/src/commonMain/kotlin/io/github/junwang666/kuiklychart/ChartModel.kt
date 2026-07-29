/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color

/** Marks the nested KuiklyChart configuration DSL. */
@DslMarker
annotation class KuiklyChartDsl

/** Chart rendering modes supported by the built-in renderer. */
enum class ChartType {
    LINE,
    BAR,
    AREA
}

/** A single categorized numeric value. */
data class ChartPoint(
    val label: String,
    val value: Float
)

/** An immutable series consumed by [ChartView]. */
data class ChartSeries(
    val name: String,
    val type: ChartType,
    val points: List<ChartPoint>,
    val color: Color,
    val fillColor: Color,
    val lineWidth: Float,
    val showPoints: Boolean,
    val showValueLabels: Boolean,
    val barColors: List<Color>,
    val barWidthRatio: Float
)

/** Horizontal or vertical axis configuration. */
data class AxisConfig(
    val visible: Boolean = true,
    val title: String = "",
    val labelColor: Color = Color(0xFF667085),
    val lineColor: Color = Color(0xFF98A2B3),
    val labelFontSize: Float = 11f,
    val tickCount: Int = 5,
    val minimum: Float? = null,
    val maximum: Float? = null,
    val labelFormatter: (Float) -> String = ChartFormat::number
)

/** Plot grid configuration. */
data class GridConfig(
    val horizontalVisible: Boolean = true,
    val verticalVisible: Boolean = false,
    val color: Color = Color(0xFFE4E7EC),
    val lineWidth: Float = 1f,
    val dashed: Boolean = true
)

/** Legend configuration. */
data class LegendConfig(
    val visible: Boolean = true,
    val textColor: Color = Color(0xFF344054),
    val fontSize: Float = 11f
)

/** Pointer and gesture interaction configuration. */
data class InteractionConfig(
    val enabled: Boolean = true,
    val selectionRadius: Float = 24f,
    val panEnabled: Boolean = true,
    val zoomEnabled: Boolean = true,
    val minimumZoom: Float = 1f,
    val maximumZoom: Float = 4f
)

/** Visual configuration shared by all chart types. */
data class ChartStyle(
    val backgroundColor: Color = Color.WHITE,
    val titleColor: Color = Color(0xFF101828),
    val titleFontSize: Float = 16f,
    val plotPaddingLeft: Float = 48f,
    val plotPaddingTop: Float = 44f,
    val plotPaddingRight: Float = 16f,
    val plotPaddingBottom: Float = 42f,
    val selectedPointColor: Color = Color(0xFFF79009),
    val selectedPointRadius: Float = 6f
)

/** Complete immutable chart description produced by [ChartScope]. */
data class ChartConfig(
    val title: String = "",
    val series: List<ChartSeries> = emptyList(),
    val xAxis: AxisConfig = AxisConfig(),
    val yAxis: AxisConfig = AxisConfig(),
    val grid: GridConfig = GridConfig(),
    val legend: LegendConfig = LegendConfig(),
    val interaction: InteractionConfig = InteractionConfig(),
    val style: ChartStyle = ChartStyle()
)

/** A selected data item and its plot coordinates. */
data class ChartSelection(
    val series: ChartSeries,
    val seriesIndex: Int,
    val point: ChartPoint,
    val pointIndex: Int,
    val x: Float,
    val y: Float
)

/** Current gesture-controlled viewport. */
data class ChartViewport(
    val zoom: Float,
    val offsetX: Float
)

internal object ChartDefaults {
    val seriesColors = listOf(
        Color(0xFF3B82F6),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFF8B5CF6),
        Color(0xFFEF4444)
    )

    val areaColors = listOf(
        Color(0x333B82F6),
        Color(0x3310B981),
        Color(0x33F59E0B),
        Color(0x338B5CF6),
        Color(0x33EF4444)
    )
}

/** Platform-neutral value formatting helpers. */
object ChartFormat {
    fun number(value: Float): String {
        val rounded = value.toInt()
        if (kotlin.math.abs(value - rounded.toFloat()) < 0.0001f) {
            return rounded.toString()
        }
        val oneDecimal = kotlin.math.round(value * 10f) / 10f
        return oneDecimal.toString()
    }
}
