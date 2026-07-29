/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

internal data class PlotRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = max(0f, right - left)
    val height: Float get() = max(0f, bottom - top)
}

internal data class ValueScale(
    val minimum: Float,
    val maximum: Float,
    val step: Float,
    val ticks: List<Float>
) {
    fun y(value: Float, plot: PlotRect): Float {
        if (maximum == minimum) {
            return plot.bottom
        }
        val ratio = (value - minimum) / (maximum - minimum)
        return plot.bottom - ratio * plot.height
    }
}

internal sealed class ChartHit {
    abstract val selection: ChartSelection

    data class Point(
        override val selection: ChartSelection,
        val centerX: Float,
        val centerY: Float
    ) : ChartHit()

    data class Bar(
        override val selection: ChartSelection,
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float
    ) : ChartHit()
}

internal object ChartMath {
    private const val MIN_PLOT_SIZE = 1f

    fun plotRect(config: ChartConfig, width: Float, height: Float): PlotRect {
        val style = config.style
        val left = style.plotPaddingLeft.coerceAtMost(width)
        val top = style.plotPaddingTop.coerceAtMost(height)
        return PlotRect(
            left = left,
            top = top,
            right = max(left + MIN_PLOT_SIZE, width - style.plotPaddingRight),
            bottom = max(top + MIN_PLOT_SIZE, height - style.plotPaddingBottom)
        )
    }

    fun categoryCount(series: List<ChartSeries>): Int {
        return series.maxOfOrNull { it.points.size } ?: 0
    }

    fun categoryLabel(series: List<ChartSeries>, index: Int): String {
        return series.firstNotNullOfOrNull { it.points.getOrNull(index)?.label }.orEmpty()
    }

    fun valueScale(config: ChartConfig): ValueScale {
        val allValues = config.series.flatMap { series -> series.points.map(ChartPoint::value) }
        val hasBars = config.series.any { it.type == ChartType.BAR }
        var dataMinimum = allValues.minOrNull() ?: 0f
        var dataMaximum = allValues.maxOrNull() ?: 1f

        if (hasBars) {
            dataMinimum = min(0f, dataMinimum)
            dataMaximum = max(0f, dataMaximum)
        }

        val requestedMinimum = config.yAxis.minimum ?: dataMinimum
        val requestedMaximum = config.yAxis.maximum ?: dataMaximum
        return niceScale(requestedMinimum, requestedMaximum, config.yAxis.tickCount)
    }

    fun niceScale(rawMinimum: Float, rawMaximum: Float, tickCount: Int): ValueScale {
        var minimum = min(rawMinimum, rawMaximum)
        var maximum = max(rawMinimum, rawMaximum)
        if (abs(maximum - minimum) < 0.000001f) {
            val padding = if (abs(maximum) < 1f) 1f else abs(maximum) * 0.1f
            minimum -= padding
            maximum += padding
        }

        val niceRange = niceNumber(maximum - minimum, false)
        val step = niceNumber(niceRange / (tickCount - 1).coerceAtLeast(1), true)
        val niceMinimum = floor(minimum / step) * step
        val niceMaximum = ceil(maximum / step) * step
        val ticks = mutableListOf<Float>()
        var value = niceMinimum
        val epsilon = step / 1000f
        while (value <= niceMaximum + epsilon && ticks.size < 100) {
            ticks += if (abs(value) < epsilon) 0f else value
            value += step
        }
        return ValueScale(niceMinimum, niceMaximum, step, ticks)
    }

    fun clampedOffset(plotWidth: Float, zoom: Float, offset: Float): Float {
        val contentWidth = plotWidth * max(1f, zoom)
        val minimumOffset = min(0f, plotWidth - contentWidth)
        return offset.coerceIn(minimumOffset, 0f)
    }

    fun categoryX(
        index: Int,
        categoryCount: Int,
        plot: PlotRect,
        zoom: Float,
        offset: Float
    ): Float {
        if (categoryCount <= 0) {
            return plot.left
        }
        val contentWidth = plot.width * max(1f, zoom)
        val categoryWidth = contentWidth / categoryCount
        return plot.left + categoryWidth * (index + 0.5f) + clampedOffset(plot.width, zoom, offset)
    }

    fun categoryWidth(categoryCount: Int, plot: PlotRect, zoom: Float): Float {
        return if (categoryCount <= 0) 0f else plot.width * max(1f, zoom) / categoryCount
    }

    fun nearestHit(hits: List<ChartHit>, x: Float, y: Float, radius: Float): ChartHit? {
        val directBar = hits.asSequence()
            .filterIsInstance<ChartHit.Bar>()
            .firstOrNull { x in it.left..it.right && y in it.top..it.bottom }
        if (directBar != null) {
            return directBar
        }

        var nearest: ChartHit.Point? = null
        var nearestDistance = radius
        hits.filterIsInstance<ChartHit.Point>().forEach { hit ->
            val dx = x - hit.centerX
            val dy = y - hit.centerY
            val distance = sqrt(dx * dx + dy * dy)
            if (distance <= nearestDistance) {
                nearest = hit
                nearestDistance = distance
            }
        }
        return nearest
    }

    private fun niceNumber(value: Float, round: Boolean): Float {
        if (value <= 0f) {
            return 1f
        }
        val exponent = floor(log10(value.toDouble())).toInt()
        val fraction = value / 10.0.pow(exponent.toDouble()).toFloat()
        val niceFraction = if (round) {
            when {
                fraction < 1.5f -> 1f
                fraction < 3f -> 2f
                fraction < 7f -> 5f
                else -> 10f
            }
        } else {
            when {
                fraction <= 1f -> 1f
                fraction <= 2f -> 2f
                fraction <= 5f -> 5f
                else -> 10f
            }
        }
        return niceFraction * 10.0.pow(exponent.toDouble()).toFloat()
    }
}
