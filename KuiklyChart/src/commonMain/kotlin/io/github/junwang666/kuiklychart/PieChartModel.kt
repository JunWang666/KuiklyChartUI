/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color

/** A labeled value rendered as one pie or donut slice. */
data class PieSlice(
    val label: String,
    val value: Float,
    val color: Color
)

/** Label rendering options for pie and donut charts. */
data class PieLabelConfig(
    val visible: Boolean = true,
    val showLabel: Boolean = false,
    val showValue: Boolean = false,
    val showPercentage: Boolean = true,
    val color: Color = Color.WHITE,
    val fontSize: Float = 11f,
    val minimumSweepDegrees: Float = 16f
)

/** Visual configuration specific to radial charts. */
data class PieChartStyle(
    val backgroundColor: Color = Color.WHITE,
    val titleColor: Color = Color(0xFF101828),
    val titleFontSize: Float = 16f,
    val innerRadiusRatio: Float = 0f,
    val outerRadiusRatio: Float = 0.82f,
    val selectedOffset: Float = 8f,
    val centerTextColor: Color = Color(0xFF344054),
    val centerTextFontSize: Float = 13f
)

/** Immutable description consumed by [PieChartView]. */
data class PieChartConfig(
    val title: String = "",
    val slices: List<PieSlice> = emptyList(),
    val labels: PieLabelConfig = PieLabelConfig(),
    val legend: LegendConfig = LegendConfig(),
    val style: PieChartStyle = PieChartStyle(),
    val centerText: String = "",
    val interactionEnabled: Boolean = true
)

/** A selected radial slice with its normalized proportion. */
data class PieSelection(
    val slice: PieSlice,
    val index: Int,
    val percentage: Float
)
