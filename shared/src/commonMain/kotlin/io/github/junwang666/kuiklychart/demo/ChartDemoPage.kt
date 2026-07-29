package io.github.junwang666.kuiklychart.demo

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.views.Scroller
import com.tencent.kuikly.core.views.Text
import io.github.junwang666.kuiklychart.BarChart
import io.github.junwang666.kuiklychart.DonutChart
import io.github.junwang666.kuiklychart.LineChart
import io.github.junwang666.kuiklychart.PieChart

@Page("chart", supportInLocal = true)
class ChartDemoPage : Pager() {
    override fun body(): ViewBuilder {
        return {
            attr {
                backgroundColor(Color(0xFFF2F4F7))
            }
            Scroller {
                attr {
                    flex(1f)
                    flexDirectionColumn()
                    padding(top = 24f, left = 16f, right = 16f, bottom = 32f)
                }

                Text {
                    attr {
                        text("KuiklyChart")
                        color(Color(0xFF101828))
                        fontSize(24f)
                        fontWeightBold()
                        marginBottom(16f)
                    }
                }

                LineChart {
                    title = "近一周访问趋势"
                    height = 280f
                    line("访问量") {
                        points(
                            "周一" to 42,
                            "周二" to 58,
                            "周三" to 51,
                            "周四" to 76,
                            "周五" to 89,
                            "周六" to 73,
                            "周日" to 105
                        )
                        color = Color(0xFF3B82F6)
                        showPoints = true
                        showValueLabels = true
                    }
                    yAxis {
                        tickCount = 6
                    }
                    grid {
                        horizontalVisible = true
                        verticalVisible = true
                        dashed = true
                    }
                    interaction {
                        panEnabled = true
                        zoomEnabled = true
                    }
                    style {
                        backgroundColor = Color.WHITE
                    }
                    onPointSelected { selection ->
                        println("selected line point: ${selection.point}")
                    }
                }

                Text {
                    attr {
                        text("产品数据对比")
                        color(Color(0xFF101828))
                        fontSize(18f)
                        fontWeightSemiBold()
                        margin(top = 24f, bottom = 8f)
                    }
                }

                BarChart {
                    title = "季度营收（万元）"
                    height = 300f
                    bars("产品 A") {
                        points("Q1" to 32, "Q2" to 48, "Q3" to 56, "Q4" to 71)
                        colors(
                            Color(0xFF60A5FA),
                            Color(0xFF3B82F6),
                            Color(0xFF2563EB),
                            Color(0xFF1D4ED8)
                        )
                        showValueLabels = true
                    }
                    bars("产品 B") {
                        points("Q1" to 25, "Q2" to 39, "Q3" to 62, "Q4" to 65)
                        color = Color(0xFF10B981)
                        showValueLabels = true
                    }
                    grid {
                        horizontalVisible = true
                    }
                    interaction {
                        zoomEnabled = true
                    }
                    style {
                        backgroundColor = Color.WHITE
                    }
                    onPointSelected { selection ->
                        println("selected bar: ${selection.series.name}/${selection.point.label}")
                    }
                }

                Text {
                    attr {
                        text("平台用户占比")
                        color(Color(0xFF101828))
                        fontSize(18f)
                        fontWeightSemiBold()
                        margin(top = 24f, bottom = 8f)
                    }
                }

                PieChart {
                    title = "设备分布"
                    height = 280f
                    slice("Android", 52, Color(0xFF3B82F6))
                    slice("iOS", 31, Color(0xFF8B5CF6))
                    slice("Web", 12, Color(0xFF10B981))
                    slice("HarmonyOS", 5, Color(0xFFF59E0B))
                    labels {
                        showPercentage = true
                        minimumSweepDegrees = 18f
                    }
                    onSliceSelected { selection ->
                        println("selected pie slice: ${selection.slice.label}")
                    }
                }

                Text {
                    attr {
                        text("订单状态")
                        color(Color(0xFF101828))
                        fontSize(18f)
                        fontWeightSemiBold()
                        margin(top = 24f, bottom = 8f)
                    }
                }

                DonutChart {
                    title = "本月订单"
                    centerText = "1,248"
                    height = 280f
                    slice("已完成", 68, Color(0xFF10B981))
                    slice("处理中", 22, Color(0xFF3B82F6))
                    slice("已取消", 10, Color(0xFFEF4444))
                    labels {
                        showPercentage = true
                    }
                    legend {
                        visible = true
                    }
                    style {
                        selectedOffset = 10f
                    }
                }
            }
        }
    }
}
