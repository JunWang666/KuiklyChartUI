# KuiklyChart API

## 1. 入口 DSL

### `Chart`

允许在同一坐标系中混合 `line`、`bars` 和 `area`。

```kotlin
fun ViewContainer<*, *>.Chart(init: ChartScope.() -> Unit)
```

### `LineChart`

仅接受 `line` 序列。误用其他类型会尽早抛出参数错误。

```kotlin
fun ViewContainer<*, *>.LineChart(init: ChartScope.() -> Unit)
```

### `BarChart`

仅接受 `bars` 序列。

```kotlin
fun ViewContainer<*, *>.BarChart(init: ChartScope.() -> Unit)
```

## 2. `ChartScope`

| API | 类型/默认值 | 说明 |
|---|---|---|
| `title` | `String = ""` | 图表标题 |
| `height` | `Float = 280f` | 组件高度 |
| `width` | `Float? = null` | 固定宽度；空值时沿父容器拉伸 |
| `line(name) {}` | DSL | 添加折线序列 |
| `bars(name) {}` | DSL | 添加柱状序列 |
| `area(name) {}` | DSL | 添加面积序列 |
| `xAxis {}` | DSL | 配置分类轴 |
| `yAxis {}` | DSL | 配置数值轴 |
| `grid {}` | DSL | 配置网格 |
| `legend {}` | DSL | 配置图例 |
| `interaction {}` | DSL | 配置点击和手势 |
| `style {}` | DSL | 配置整体视觉 |
| `onPointSelected {}` | 回调 | 数据项被选中 |
| `onViewportChanged {}` | 回调 | 平移或缩放后视口变化 |

## 3. 序列

所有序列都支持：

| 属性/API | 默认值 | 说明 |
|---|---|---|
| `points(vararg Pair<String, Number>)` | — | 一次设置全部分类数据 |
| `point(label, value)` | — | 追加单个数据点 |
| `color` | 自动调色板 | 折线或柱条主色 |
| `fillColor` | 半透明调色板 | 面积填充色 |
| `lineWidth` | `2f` | 折线宽度 |
| `showPoints` | 折线 `true`，柱图 `false` | 是否绘制数据点 |
| `showValueLabels` | `false` | 是否显示数值标签 |
| `barWidthRatio` | `0.72f` | 柱组占分类宽度的比例，范围 `(0, 1]` |
| `colors(vararg Color)` | 空 | 逐柱颜色；不足时循环使用 |

每个序列至少需要一个数据点。多序列按数据索引共享分类位置；建议使用相同的分类标签和数量。

## 4. 坐标轴

`xAxis` 和 `yAxis` 使用 `AxisBuilder`：

| 属性 | 默认值 | 说明 |
|---|---|---|
| `visible` | `true` | 是否显示轴线和标签 |
| `title` | `""` | 轴标题 |
| `labelColor` | `#667085` | 标签颜色 |
| `lineColor` | `#98A2B3` | 轴线颜色 |
| `labelFontSize` | `11f` | 标签字号 |
| `tickCount` | `5` | 期望的数值刻度数，至少为 2 |
| `minimum` | `null` | 固定最小值；空值时自动计算 |
| `maximum` | `null` | 固定最大值；空值时自动计算 |
| `labelFormatter` | `ChartFormat.number` | Y 轴数值格式化函数 |

X 轴为分类轴，标签取各数据点的 `label`。当前 `minimum`、`maximum`、
`tickCount` 和 `labelFormatter` 仅用于 Y 数值轴。

## 5. 网格和图例

`GridBuilder`：

| 属性 | 默认值 |
|---|---|
| `horizontalVisible` | `true` |
| `verticalVisible` | `false` |
| `color` | `#E4E7EC` |
| `lineWidth` | `1f` |
| `dashed` | `true` |

`LegendBuilder`：

| 属性 | 默认值 |
|---|---|
| `visible` | `true` |
| `textColor` | `#344054` |
| `fontSize` | `11f` |

## 6. 交互

`InteractionBuilder`：

| 属性 | 默认值 | 说明 |
|---|---|---|
| `enabled` | `true` | 交互总开关 |
| `selectionRadius` | `24f` | 折线/面积点的点击容差 |
| `panEnabled` | `true` | 允许横向拖拽 |
| `zoomEnabled` | `true` | 允许双指缩放 |
| `minimumZoom` | `1f` | 最小缩放 |
| `maximumZoom` | `4f` | 最大缩放 |

`ChartSelection`：

| 字段 | 说明 |
|---|---|
| `series` / `seriesIndex` | 被选中的序列及索引 |
| `point` / `pointIndex` | 被选中的数据点及索引 |
| `x` / `y` | 数据项在 Canvas 中的坐标 |

`ChartViewport` 提供当前 `zoom` 和 `offsetX`。

## 7. 整体样式

`ChartStyleBuilder`：

| 属性 | 默认值 |
|---|---|
| `backgroundColor` | 白色 |
| `titleColor` | `#101828` |
| `titleFontSize` | `16f` |
| `plotPaddingLeft` | `48f` |
| `plotPaddingTop` | `44f` |
| `plotPaddingRight` | `16f` |
| `plotPaddingBottom` | `42f` |
| `selectedPointColor` | `#F79009` |
| `selectedPointRadius` | `6f` |

长刻度标签或轴标题可能需要增加对应方向的 plot padding。

## 8. 渲染与跨平台设计

- 渲染层只依赖 Kuikly `Canvas`、`ComposeView` 和标准事件。
- 坐标轴量程、分类位置、平移边界和命中测试为纯 Kotlin，实现位于 `ChartMath.kt`。
- 柱状图量程默认包含零，正负值分别向零基线两侧绘制。
- Canvas 绘制被裁剪到 plot 区域，轴标签和图例不会被数据覆盖。
- 未引入 Android、iOS、JS 或 HarmonyOS 专属绘制代码。

## 9. 直接使用不可变配置

大多数场景建议使用顶层 DSL。需要缓存配置时，也可以构造 `ChartConfig`，然后通过
`ChartView` 的 `ChartAttr.chartConfig(config)` 设置。`ChartConfig`、`ChartSeries`、
`AxisConfig`、`GridConfig`、`LegendConfig`、`InteractionConfig` 与 `ChartStyle`
均为不可变数据类。

## 10. 饼图与环形图

### 入口

```kotlin
fun ViewContainer<*, *>.PieChart(init: PieChartScope.() -> Unit)
fun ViewContainer<*, *>.DonutChart(init: PieChartScope.() -> Unit)
```

`PieChart` 的默认内半径为 0；`DonutChart` 的默认内半径比例为 `0.58f`。

### `PieChartScope`

| API | 类型/默认值 | 说明 |
|---|---|---|
| `title` | `String = ""` | 图表标题 |
| `centerText` | `String = ""` | 环形图中心文本 |
| `height` | `Float = 280f` | 组件高度 |
| `width` | `Float? = null` | 固定宽度；空值时沿父容器拉伸 |
| `interactionEnabled` | `true` | 是否启用切片点击 |
| `slice(label, value, color?)` | DSL | 添加正数切片；省略颜色时使用调色板 |
| `labels {}` | DSL | 配置切片标签 |
| `legend {}` | DSL | 配置图例 |
| `style {}` | DSL | 配置半径、背景和选中效果 |
| `onSliceSelected {}` | 回调 | 切片点击回调 |

每个饼图至少需要一个切片，并且切片值必须大于零。组件根据所有切片之和自动计算
`PieSelection.percentage`。

### 标签

`PieLabelBuilder`：

| 属性 | 默认值 | 说明 |
|---|---|---|
| `visible` | `true` | 标签总开关 |
| `showLabel` | `false` | 显示切片名称 |
| `showValue` | `false` | 显示原始数值 |
| `showPercentage` | `true` | 显示百分比 |
| `color` | 白色 | 标签颜色 |
| `fontSize` | `11f` | 标签字号 |
| `minimumSweepDegrees` | `16f` | 小于该角度的切片不绘制内部标签 |

### 样式

`PieChartStyleBuilder`：

| 属性 | 默认值 |
|---|---|
| `backgroundColor` | 白色 |
| `titleColor` | `#101828` |
| `titleFontSize` | `16f` |
| `innerRadiusRatio` | 饼图 `0f`，环形图 `0.58f` |
| `outerRadiusRatio` | `0.82f` |
| `selectedOffset` | `8f` |
| `centerTextColor` | `#344054` |
| `centerTextFontSize` | `13f` |

单击切片后，该切片会沿角平分线向外突出；双击图表可清除选中状态。环形图中心区域
不参与命中测试。
