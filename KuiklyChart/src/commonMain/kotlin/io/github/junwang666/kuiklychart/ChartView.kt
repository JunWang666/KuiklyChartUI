/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ComposeAttr
import com.tencent.kuikly.core.base.ComposeEvent
import com.tencent.kuikly.core.base.ComposeView
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Canvas
import com.tencent.kuikly.core.views.CanvasContext
import com.tencent.kuikly.core.views.FontWeight
import com.tencent.kuikly.core.views.TextAlign
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Canvas-backed, platform-independent renderer used by the chart DSL. */
class ChartView : ComposeView<ChartAttr, ChartEvent>() {
    private var renderVersion: Int by observable(0)
    private var zoom: Float = 1f
    private var offsetX: Float = 0f
    private var panStartX: Float = 0f
    private var panStartOffset: Float = 0f
    private var pinchStartZoom: Float = 1f
    private var lastWidth: Float = 0f
    private var lastHeight: Float = 0f
    private var selectedIndex: Pair<Int, Int>? = null
    private var hits: List<ChartHit> = emptyList()

    override fun createAttr(): ChartAttr = ChartAttr()

    override fun createEvent(): ChartEvent = ChartEvent()

    override fun created() {
        zoom = attr.config.interaction.minimumZoom
    }

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            Canvas({
                attr {
                    absolutePosition(top = 0f, left = 0f, bottom = 0f, right = 0f)
                }
                event {
                    click { params ->
                        ctx.selectAt(params.x, params.y)
                    }
                    pan { params ->
                        ctx.handlePan(params.x, params.state == "start", params.state == "move")
                    }
                    pinch { params ->
                        ctx.handlePinch(params.scale, params.state == "start")
                    }
                    doubleClick {
                        ctx.resetViewport()
                    }
                }
            }) { canvas, width, height ->
                @Suppress("UNUSED_VARIABLE")
                val observedVersion = ctx.renderVersion
                ctx.draw(canvas, width, height)
            }
        }
    }

    private fun draw(canvas: CanvasContext, width: Float, height: Float) {
        lastWidth = width
        lastHeight = height
        val config = attr.config
        val plot = ChartMath.plotRect(config, width, height)
        val scale = ChartMath.valueScale(config)
        val categoryCount = ChartMath.categoryCount(config.series)
        offsetX = ChartMath.clampedOffset(plot.width, zoom, offsetX)

        canvas.fillStyle(config.style.backgroundColor)
        canvas.fillRectangle(0f, 0f, width, height)

        drawTitle(canvas, config)
        drawLegend(canvas, config, width)
        drawGridAndAxes(canvas, config, plot, scale, categoryCount)

        val renderedHits = mutableListOf<ChartHit>()
        canvas.save()
        canvas.beginPath()
        canvas.rectanglePath(plot.left, plot.top, plot.width, plot.height)
        canvas.clip()
        drawBars(canvas, config, plot, scale, categoryCount, renderedHits)
        drawAreasAndLines(canvas, config, plot, scale, categoryCount, renderedHits)
        drawSelection(canvas, config, renderedHits)
        canvas.restore()
        hits = renderedHits
    }

    private fun drawTitle(canvas: CanvasContext, config: ChartConfig) {
        if (config.title.isEmpty()) {
            return
        }
        canvas.fillStyle(config.style.titleColor)
        canvas.font(size = config.style.titleFontSize, weight = FontWeight.SEMIBOLD)
        canvas.textAlign(TextAlign.LEFT)
        canvas.fillText(config.title, config.style.plotPaddingLeft, 22f)
    }

    private fun drawLegend(canvas: CanvasContext, config: ChartConfig, width: Float) {
        if (!config.legend.visible || config.series.isEmpty()) {
            return
        }
        var x = config.style.plotPaddingLeft
        val y = if (config.title.isEmpty()) 20f else 39f
        canvas.font(config.legend.fontSize)
        config.series.forEach { series ->
            val textWidth = canvas.measureText(series.name).width
            val itemWidth = 18f + textWidth + 16f
            if (x + itemWidth > width - config.style.plotPaddingRight) {
                return@forEach
            }
            canvas.strokeStyle(series.color)
            canvas.lineWidth(3f)
            canvas.beginPath()
            canvas.moveTo(x, y - 4f)
            canvas.lineTo(x + 12f, y - 4f)
            canvas.stroke()
            canvas.fillStyle(config.legend.textColor)
            canvas.textAlign(TextAlign.LEFT)
            canvas.fillText(series.name, x + 17f, y)
            x += itemWidth
        }
    }

    private fun drawGridAndAxes(
        canvas: CanvasContext,
        config: ChartConfig,
        plot: PlotRect,
        scale: ValueScale,
        categoryCount: Int
    ) {
        if (config.grid.horizontalVisible || config.grid.verticalVisible) {
            canvas.strokeStyle(config.grid.color)
            canvas.lineWidth(config.grid.lineWidth)
            canvas.setLineDash(if (config.grid.dashed) listOf(4f, 4f) else emptyList())
            if (config.grid.horizontalVisible) {
                scale.ticks.forEach { tick ->
                    val y = scale.y(tick, plot)
                    canvas.line(plot.left, y, plot.right, y)
                }
            }
            if (config.grid.verticalVisible && categoryCount > 0) {
                for (index in 0 until categoryCount) {
                    val x = ChartMath.categoryX(index, categoryCount, plot, zoom, offsetX)
                    if (x in plot.left..plot.right) {
                        canvas.line(x, plot.top, x, plot.bottom)
                    }
                }
            }
            canvas.setLineDash(emptyList())
        }

        if (config.yAxis.visible) {
            canvas.strokeStyle(config.yAxis.lineColor)
            canvas.lineWidth(1f)
            canvas.line(plot.left, plot.top, plot.left, plot.bottom)
            canvas.fillStyle(config.yAxis.labelColor)
            canvas.font(config.yAxis.labelFontSize)
            canvas.textAlign(TextAlign.RIGHT)
            scale.ticks.forEach { tick ->
                canvas.fillText(
                    config.yAxis.labelFormatter(tick),
                    plot.left - 7f,
                    scale.y(tick, plot) + config.yAxis.labelFontSize * 0.35f
                )
            }
            if (config.yAxis.title.isNotEmpty()) {
                canvas.textAlign(TextAlign.LEFT)
                canvas.fillText(config.yAxis.title, 4f, plot.top - 8f)
            }
        }

        if (config.xAxis.visible) {
            canvas.strokeStyle(config.xAxis.lineColor)
            canvas.lineWidth(1f)
            canvas.line(plot.left, plot.bottom, plot.right, plot.bottom)
            canvas.fillStyle(config.xAxis.labelColor)
            canvas.font(config.xAxis.labelFontSize)
            canvas.textAlign(TextAlign.CENTER)
            val labelCapacity = max(1f, 6f * zoom)
            val stride = max(1, ceil(categoryCount / labelCapacity).toInt())
            for (index in 0 until categoryCount step stride) {
                val x = ChartMath.categoryX(index, categoryCount, plot, zoom, offsetX)
                if (x in plot.left..plot.right) {
                    canvas.fillText(
                        ChartMath.categoryLabel(config.series, index),
                        x,
                        plot.bottom + config.xAxis.labelFontSize + 8f
                    )
                }
            }
            if (config.xAxis.title.isNotEmpty()) {
                canvas.fillText(
                    config.xAxis.title,
                    (plot.left + plot.right) / 2f,
                    plot.bottom + config.xAxis.labelFontSize + 25f
                )
            }
        }
    }

    private fun drawBars(
        canvas: CanvasContext,
        config: ChartConfig,
        plot: PlotRect,
        scale: ValueScale,
        categoryCount: Int,
        renderedHits: MutableList<ChartHit>
    ) {
        val indexedBars = config.series.withIndex().filter { it.value.type == ChartType.BAR }
        if (indexedBars.isEmpty() || categoryCount == 0) {
            return
        }
        val categoryWidth = ChartMath.categoryWidth(categoryCount, plot, zoom)
        val groupWidth = categoryWidth * indexedBars.minOf { it.value.barWidthRatio }
        val barWidth = groupWidth / indexedBars.size
        val baselineValue = 0f.coerceIn(scale.minimum, scale.maximum)
        val baselineY = scale.y(baselineValue, plot)

        indexedBars.forEachIndexed { barSeriesIndex, indexedSeries ->
            val seriesIndex = indexedSeries.index
            val series = indexedSeries.value
            series.points.forEachIndexed { pointIndex, point ->
                val center = ChartMath.categoryX(pointIndex, categoryCount, plot, zoom, offsetX)
                val left = center - groupWidth / 2f + barSeriesIndex * barWidth + barWidth * 0.08f
                val right = left + barWidth * 0.84f
                val valueY = scale.y(point.value, plot)
                val top = min(valueY, baselineY)
                val bottom = max(valueY, baselineY)
                val color = if (series.barColors.isEmpty()) {
                    series.color
                } else {
                    series.barColors[pointIndex % series.barColors.size]
                }
                canvas.fillStyle(color)
                canvas.fillRectangle(left, top, right - left, max(1f, bottom - top))

                val selection = ChartSelection(
                    series,
                    seriesIndex,
                    point,
                    pointIndex,
                    (left + right) / 2f,
                    valueY
                )
                if (right >= plot.left && left <= plot.right) {
                    renderedHits += ChartHit.Bar(selection, left, top, right, bottom)
                }
                if (series.showValueLabels && center in plot.left..plot.right) {
                    canvas.fillStyle(series.color)
                    canvas.font(10f)
                    canvas.textAlign(TextAlign.CENTER)
                    canvas.fillText(
                        ChartFormat.number(point.value),
                        (left + right) / 2f,
                        if (point.value >= baselineValue) top - 5f else bottom + 12f
                    )
                }
            }
        }
    }

    private fun drawAreasAndLines(
        canvas: CanvasContext,
        config: ChartConfig,
        plot: PlotRect,
        scale: ValueScale,
        categoryCount: Int,
        renderedHits: MutableList<ChartHit>
    ) {
        config.series.forEachIndexed { seriesIndex, series ->
            if (series.type == ChartType.BAR || series.points.isEmpty()) {
                return@forEachIndexed
            }
            val coordinates = series.points.mapIndexed { index, point ->
                ChartMath.categoryX(index, categoryCount, plot, zoom, offsetX) to scale.y(point.value, plot)
            }
            if (series.type == ChartType.AREA) {
                val baseline = scale.y(0f.coerceIn(scale.minimum, scale.maximum), plot)
                canvas.beginPath()
                canvas.moveTo(coordinates.first().first, baseline)
                coordinates.forEach { (x, y) -> canvas.lineTo(x, y) }
                canvas.lineTo(coordinates.last().first, baseline)
                canvas.closePath()
                canvas.fillStyle(series.fillColor)
                canvas.fill()
            }

            canvas.beginPath()
            coordinates.forEachIndexed { index, (x, y) ->
                if (index == 0) canvas.moveTo(x, y) else canvas.lineTo(x, y)
            }
            canvas.strokeStyle(series.color)
            canvas.lineWidth(series.lineWidth)
            canvas.lineCapRound()
            canvas.stroke()

            series.points.forEachIndexed { pointIndex, point ->
                val (x, y) = coordinates[pointIndex]
                val selection = ChartSelection(series, seriesIndex, point, pointIndex, x, y)
                if (x in plot.left..plot.right) {
                    renderedHits += ChartHit.Point(selection, x, y)
                }
                if (series.showPoints) {
                    canvas.fillStyle(series.color)
                    canvas.circle(x, y, 3.5f)
                }
                if (series.showValueLabels && x in plot.left..plot.right) {
                    canvas.fillStyle(series.color)
                    canvas.font(10f)
                    canvas.textAlign(TextAlign.CENTER)
                    canvas.fillText(ChartFormat.number(point.value), x, y - 8f)
                }
            }
        }
    }

    private fun drawSelection(
        canvas: CanvasContext,
        config: ChartConfig,
        renderedHits: List<ChartHit>
    ) {
        val selected = selectedIndex ?: return
        val hit = renderedHits.firstOrNull {
            it.selection.seriesIndex == selected.first && it.selection.pointIndex == selected.second
        } ?: return
        canvas.strokeStyle(config.style.selectedPointColor)
        canvas.fillStyle(config.style.selectedPointColor)
        canvas.lineWidth(2f)
        when (hit) {
            is ChartHit.Point -> canvas.circle(
                hit.centerX,
                hit.centerY,
                config.style.selectedPointRadius
            )
            is ChartHit.Bar -> {
                canvas.beginPath()
                canvas.rectanglePath(
                    hit.left - 2f,
                    hit.top - 2f,
                    hit.right - hit.left + 4f,
                    hit.bottom - hit.top + 4f
                )
                canvas.stroke()
            }
        }
    }

    private fun selectAt(x: Float, y: Float) {
        val config = attr.config
        if (!config.interaction.enabled) {
            return
        }
        val hit = ChartMath.nearestHit(hits, x, y, config.interaction.selectionRadius) ?: return
        selectedIndex = hit.selection.seriesIndex to hit.selection.pointIndex
        renderVersion++
        event.pointSelectedHandler?.invoke(hit.selection)
    }

    private fun handlePan(x: Float, isStart: Boolean, isMove: Boolean) {
        val config = attr.config
        if (!config.interaction.enabled || !config.interaction.panEnabled) {
            return
        }
        if (isStart) {
            panStartX = x
            panStartOffset = offsetX
            return
        }
        if (isMove) {
            val plot = ChartMath.plotRect(config, lastWidth, lastHeight)
            offsetX = ChartMath.clampedOffset(plot.width, zoom, panStartOffset + x - panStartX)
            renderVersion++
            event.viewportChangedHandler?.invoke(ChartViewport(zoom, offsetX))
        }
    }

    private fun handlePinch(scale: Float, isStart: Boolean) {
        val config = attr.config
        if (!config.interaction.enabled || !config.interaction.zoomEnabled) {
            return
        }
        if (isStart) {
            pinchStartZoom = zoom
        }
        val interaction = config.interaction
        zoom = (pinchStartZoom * scale).coerceIn(interaction.minimumZoom, interaction.maximumZoom)
        val plot = ChartMath.plotRect(config, lastWidth, lastHeight)
        offsetX = ChartMath.clampedOffset(plot.width, zoom, offsetX)
        renderVersion++
        event.viewportChangedHandler?.invoke(ChartViewport(zoom, offsetX))
    }

    private fun resetViewport() {
        val interaction = attr.config.interaction
        zoom = interaction.minimumZoom
        offsetX = 0f
        renderVersion++
        event.viewportChangedHandler?.invoke(ChartViewport(zoom, offsetX))
    }

    private fun CanvasContext.line(startX: Float, startY: Float, endX: Float, endY: Float) {
        beginPath()
        moveTo(startX, startY)
        lineTo(endX, endY)
        stroke()
    }

    private fun CanvasContext.rectanglePath(left: Float, top: Float, width: Float, height: Float) {
        moveTo(left, top)
        lineTo(left + width, top)
        lineTo(left + width, top + height)
        lineTo(left, top + height)
        closePath()
    }

    private fun CanvasContext.fillRectangle(left: Float, top: Float, width: Float, height: Float) {
        beginPath()
        rectanglePath(left, top, width, height)
        fill()
    }

    private fun CanvasContext.circle(centerX: Float, centerY: Float, radius: Float) {
        beginPath()
        arc(centerX, centerY, radius, 0f, 2f * PI.toFloat(), false)
        closePath()
        fill()
    }
}

class ChartAttr : ComposeAttr() {
    internal var config: ChartConfig by observable(ChartConfig())

    /** Replaces the immutable chart description and triggers a redraw. */
    fun chartConfig(value: ChartConfig) {
        config = value
    }
}

class ChartEvent : ComposeEvent() {
    internal var pointSelectedHandler: ((ChartSelection) -> Unit)? = null
    internal var viewportChangedHandler: ((ChartViewport) -> Unit)? = null

    fun pointSelected(handler: (ChartSelection) -> Unit) {
        pointSelectedHandler = handler
    }

    fun viewportChanged(handler: (ChartViewport) -> Unit) {
        viewportChangedHandler = handler
    }
}
