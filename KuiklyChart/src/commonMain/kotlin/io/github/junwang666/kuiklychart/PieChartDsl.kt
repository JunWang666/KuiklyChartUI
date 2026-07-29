/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewContainer

/** Declarative configuration for [PieChart] and [DonutChart]. */
@KuiklyChartDsl
class PieChartScope internal constructor(
    private val defaultInnerRadiusRatio: Float
) {
    var title: String = ""
    var centerText: String = ""
    var height: Float = 280f
    var width: Float? = null
    var interactionEnabled: Boolean = true

    private val slices = mutableListOf<PieSlice>()
    private var labelsBuilder = PieLabelBuilder()
    private var legendBuilder = LegendBuilder()
    private var styleBuilder = PieChartStyleBuilder(defaultInnerRadiusRatio)

    internal var sliceSelectedHandler: ((PieSelection) -> Unit)? = null

    /** Adds a positive-valued slice. Colors are assigned from the default palette when omitted. */
    fun slice(label: String, value: Number, color: Color? = null) {
        require(value.toFloat() > 0f) { "pie slice '$label' must be greater than zero" }
        slices += PieSlice(
            label = label,
            value = value.toFloat(),
            color = color ?: ChartDefaults.seriesColors[slices.size % ChartDefaults.seriesColors.size]
        )
    }

    fun labels(init: PieLabelBuilder.() -> Unit) {
        labelsBuilder.apply(init)
    }

    fun legend(init: LegendBuilder.() -> Unit) {
        legendBuilder.apply(init)
    }

    fun style(init: PieChartStyleBuilder.() -> Unit) {
        styleBuilder.apply(init)
    }

    fun onSliceSelected(handler: (PieSelection) -> Unit) {
        sliceSelectedHandler = handler
    }

    internal fun build(): PieChartConfig {
        require(slices.isNotEmpty()) { "pie chart must contain at least one slice" }
        return PieChartConfig(
            title = title,
            slices = slices.toList(),
            labels = labelsBuilder.build(),
            legend = legendBuilder.build(),
            style = styleBuilder.build(),
            centerText = centerText,
            interactionEnabled = interactionEnabled
        )
    }
}

@KuiklyChartDsl
class PieLabelBuilder internal constructor() {
    var visible: Boolean = true
    var showLabel: Boolean = false
    var showValue: Boolean = false
    var showPercentage: Boolean = true
    var color: Color = Color.WHITE
    var fontSize: Float = 11f
    var minimumSweepDegrees: Float = 16f

    internal fun build(): PieLabelConfig {
        require(fontSize > 0f) { "pie label fontSize must be greater than zero" }
        require(minimumSweepDegrees in 0f..360f) {
            "minimumSweepDegrees must be in [0, 360]"
        }
        return PieLabelConfig(
            visible,
            showLabel,
            showValue,
            showPercentage,
            color,
            fontSize,
            minimumSweepDegrees
        )
    }
}

@KuiklyChartDsl
class PieChartStyleBuilder internal constructor(defaultInnerRadiusRatio: Float) {
    var backgroundColor: Color = Color.WHITE
    var titleColor: Color = Color(0xFF101828)
    var titleFontSize: Float = 16f
    var innerRadiusRatio: Float = defaultInnerRadiusRatio
    var outerRadiusRatio: Float = 0.82f
    var selectedOffset: Float = 8f
    var centerTextColor: Color = Color(0xFF344054)
    var centerTextFontSize: Float = 13f

    internal fun build(): PieChartStyle {
        require(innerRadiusRatio in 0f..<1f) { "innerRadiusRatio must be in [0, 1)" }
        require(outerRadiusRatio > 0f && outerRadiusRatio <= 1f) {
            "outerRadiusRatio must be in (0, 1]"
        }
        require(innerRadiusRatio < outerRadiusRatio) {
            "innerRadiusRatio must be smaller than outerRadiusRatio"
        }
        require(selectedOffset >= 0f) { "selectedOffset cannot be negative" }
        return PieChartStyle(
            backgroundColor,
            titleColor,
            titleFontSize,
            innerRadiusRatio,
            outerRadiusRatio,
            selectedOffset,
            centerTextColor,
            centerTextFontSize
        )
    }
}

/** Adds a standard pie chart. */
fun ViewContainer<*, *>.PieChart(init: PieChartScope.() -> Unit) {
    addConfiguredPieChart(PieChartScope(defaultInnerRadiusRatio = 0f).apply(init))
}

/** Adds a donut chart with a default 58% inner radius. */
fun ViewContainer<*, *>.DonutChart(init: PieChartScope.() -> Unit) {
    addConfiguredPieChart(PieChartScope(defaultInnerRadiusRatio = 0.58f).apply(init))
}

private fun ViewContainer<*, *>.addConfiguredPieChart(scope: PieChartScope) {
    val config = scope.build()
    addChild(PieChartView()) {
        attr {
            pieChartConfig(config)
            height(scope.height)
            if (scope.width == null) {
                alignSelfStretch()
            } else {
                width(scope.width!!)
            }
        }
        event {
            sliceSelectedHandler = scope.sliceSelectedHandler
        }
    }
}
