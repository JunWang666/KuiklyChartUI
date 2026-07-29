/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

internal data class PieSector(
    val index: Int,
    val startAngle: Float,
    val sweepAngle: Float,
    val percentage: Float
)

internal object PieChartMath {
    val fullCircle: Float = 2f * PI.toFloat()

    fun sectors(slices: List<PieSlice>, startAngle: Float = -PI.toFloat() / 2f): List<PieSector> {
        val total = slices.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0f) {
            return emptyList()
        }
        var angle = startAngle
        return slices.mapIndexed { index, slice ->
            val percentage = slice.value / total
            val sweep = if (index == slices.lastIndex) {
                startAngle + fullCircle - angle
            } else {
                fullCircle * percentage
            }
            PieSector(index, angle, sweep, percentage).also {
                angle += sweep
            }
        }
    }

    fun hitTest(
        x: Float,
        y: Float,
        centerX: Float,
        centerY: Float,
        innerRadius: Float,
        outerRadius: Float,
        sectors: List<PieSector>
    ): PieSector? {
        val dx = x - centerX
        val dy = y - centerY
        val distance = sqrt(dx * dx + dy * dy)
        if (distance < innerRadius || distance > outerRadius) {
            return null
        }
        val angle = normalizeAngle(atan2(dy, dx))
        return sectors.firstOrNull { sector ->
            val relative = normalizeAngle(angle - normalizeAngle(sector.startAngle))
            relative <= sector.sweepAngle + 0.0001f
        }
    }

    fun normalizeAngle(angle: Float): Float {
        var normalized = angle % fullCircle
        if (normalized < 0f) {
            normalized += fullCircle
        }
        return normalized
    }
}
