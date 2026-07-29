/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2026 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI.
 */

package io.github.junwang666.kuiklychart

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
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Canvas renderer for pie and donut chart configurations. */
class PieChartView : ComposeView<PieChartAttr, PieChartEvent>() {
    private var renderVersion: Int by observable(0)
    private var selectedIndex: Int? = null
    private var sectors: List<PieSector> = emptyList()
    private var centerX: Float = 0f
    private var centerY: Float = 0f
    private var innerRadius: Float = 0f
    private var outerRadius: Float = 0f

    override fun createAttr(): PieChartAttr = PieChartAttr()

    override fun createEvent(): PieChartEvent = PieChartEvent()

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
                    doubleClick {
                        ctx.selectedIndex = null
                        ctx.renderVersion++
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
        val config = attr.config
        canvas.fillStyle(config.style.backgroundColor)
        canvas.fillRectangle(0f, 0f, width, height)
        drawTitle(canvas, config)

        val top = if (config.title.isEmpty()) 8f else 36f
        val legendWidth = if (config.legend.visible) min(140f, width * 0.38f) else 0f
        val radialWidth = max(1f, width - legendWidth)
        centerX = radialWidth / 2f
        centerY = top + (height - top) / 2f
        val maximumRadius = max(
            1f,
            min(radialWidth / 2f - 14f, (height - top) / 2f - 14f)
        )
        outerRadius = maximumRadius * config.style.outerRadiusRatio
        innerRadius = maximumRadius * config.style.innerRadiusRatio
        sectors = PieChartMath.sectors(config.slices)

        sectors.forEach { sector ->
            drawSector(canvas, config, sector)
        }

        if (innerRadius > 0f) {
            canvas.fillStyle(config.style.backgroundColor)
            canvas.circle(centerX, centerY, innerRadius)
            drawCenterText(canvas, config)
        }

        drawLabels(canvas, config)
        drawLegend(canvas, config, radialWidth)
    }

    private fun drawTitle(canvas: CanvasContext, config: PieChartConfig) {
        if (config.title.isEmpty()) {
            return
        }
        canvas.fillStyle(config.style.titleColor)
        canvas.font(size = config.style.titleFontSize, weight = FontWeight.SEMIBOLD)
        canvas.textAlign(TextAlign.LEFT)
        canvas.fillText(config.title, 16f, 23f)
    }

    private fun drawSector(
        canvas: CanvasContext,
        config: PieChartConfig,
        sector: PieSector
    ) {
        val middleAngle = sector.startAngle + sector.sweepAngle / 2f
        val selectedOffset = if (selectedIndex == sector.index) config.style.selectedOffset else 0f
        val offsetX = cos(middleAngle) * selectedOffset
        val offsetY = sin(middleAngle) * selectedOffset
        val sliceCenterX = centerX + offsetX
        val sliceCenterY = centerY + offsetY
        val slice = config.slices[sector.index]

        canvas.beginPath()
        canvas.moveTo(sliceCenterX, sliceCenterY)
        canvas.arc(
            sliceCenterX,
            sliceCenterY,
            outerRadius,
            sector.startAngle,
            sector.startAngle + sector.sweepAngle,
            false
        )
        canvas.closePath()
        canvas.fillStyle(slice.color)
        canvas.fill()
    }

    private fun drawLabels(canvas: CanvasContext, config: PieChartConfig) {
        if (!config.labels.visible) {
            return
        }
        val minimumSweep = config.labels.minimumSweepDegrees / 180f * PI.toFloat()
        val labelRadius = if (innerRadius > 0f) {
            (innerRadius + outerRadius) / 2f
        } else {
            outerRadius * 0.62f
        }
        canvas.fillStyle(config.labels.color)
        canvas.font(size = config.labels.fontSize, weight = FontWeight.SEMIBOLD)
        canvas.textAlign(TextAlign.CENTER)

        sectors.forEach { sector ->
            if (sector.sweepAngle < minimumSweep) {
                return@forEach
            }
            val slice = config.slices[sector.index]
            val middleAngle = sector.startAngle + sector.sweepAngle / 2f
            val selectedOffset = if (selectedIndex == sector.index) config.style.selectedOffset else 0f
            val x = centerX + cos(middleAngle) * (labelRadius + selectedOffset)
            val y = centerY + sin(middleAngle) * (labelRadius + selectedOffset)
            val parts = mutableListOf<String>()
            if (config.labels.showLabel) parts += slice.label
            if (config.labels.showValue) parts += ChartFormat.number(slice.value)
            if (config.labels.showPercentage) {
                parts += "${ChartFormat.number(sector.percentage * 100f)}%"
            }
            if (parts.isNotEmpty()) {
                canvas.fillText(parts.joinToString(" "), x, y + config.labels.fontSize * 0.35f)
            }
        }
    }

    private fun drawCenterText(canvas: CanvasContext, config: PieChartConfig) {
        if (config.centerText.isEmpty()) {
            return
        }
        canvas.fillStyle(config.style.centerTextColor)
        canvas.font(size = config.style.centerTextFontSize, weight = FontWeight.SEMIBOLD)
        canvas.textAlign(TextAlign.CENTER)
        canvas.fillText(
            config.centerText,
            centerX,
            centerY + config.style.centerTextFontSize * 0.35f
        )
    }

    private fun drawLegend(canvas: CanvasContext, config: PieChartConfig, radialWidth: Float) {
        if (!config.legend.visible) {
            return
        }
        val startX = radialWidth + 8f
        var y = if (config.title.isEmpty()) 24f else 50f
        canvas.font(config.legend.fontSize)
        canvas.textAlign(TextAlign.LEFT)
        sectors.forEach { sector ->
            if (y > centerY * 2f - 8f) {
                return@forEach
            }
            val slice = config.slices[sector.index]
            canvas.fillStyle(slice.color)
            canvas.fillRectangle(startX, y - 9f, 10f, 10f)
            canvas.fillStyle(config.legend.textColor)
            val percentage = ChartFormat.number(sector.percentage * 100f)
            canvas.fillText("${slice.label} $percentage%", startX + 15f, y)
            y += config.legend.fontSize + 10f
        }
    }

    private fun selectAt(x: Float, y: Float) {
        val config = attr.config
        if (!config.interactionEnabled) {
            return
        }
        val sector = PieChartMath.hitTest(
            x,
            y,
            centerX,
            centerY,
            innerRadius,
            outerRadius,
            sectors
        ) ?: return
        selectedIndex = sector.index
        renderVersion++
        event.sliceSelectedHandler?.invoke(
            PieSelection(
                slice = config.slices[sector.index],
                index = sector.index,
                percentage = sector.percentage
            )
        )
    }

    private fun CanvasContext.fillRectangle(left: Float, top: Float, width: Float, height: Float) {
        beginPath()
        moveTo(left, top)
        lineTo(left + width, top)
        lineTo(left + width, top + height)
        lineTo(left, top + height)
        closePath()
        fill()
    }

    private fun CanvasContext.circle(x: Float, y: Float, radius: Float) {
        beginPath()
        arc(x, y, radius, 0f, PieChartMath.fullCircle, false)
        closePath()
        fill()
    }
}

class PieChartAttr : ComposeAttr() {
    internal var config: PieChartConfig by observable(PieChartConfig())

    fun pieChartConfig(value: PieChartConfig) {
        config = value
    }
}

class PieChartEvent : ComposeEvent() {
    internal var sliceSelectedHandler: ((PieSelection) -> Unit)? = null

    fun sliceSelected(handler: (PieSelection) -> Unit) {
        sliceSelectedHandler = handler
    }
}
