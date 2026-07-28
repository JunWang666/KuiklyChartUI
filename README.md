# KuiklyChart

KuiklyChart 是基于 [KuiklyUI](https://github.com/Tencent-TDS/KuiklyUI) Canvas
实现的跨平台图表组件库。组件、坐标计算和交互逻辑全部位于 `commonMain`，
一套代码支持 Android、iOS、Web 与 HarmonyOS。

## 功能

- 折线图：多序列趋势、数据点、数值标签、坐标轴和网格线
- 柱状图：分组对比、单序列颜色或逐柱配色、正负值与数值标签
- 面积图：作为折线图的填充扩展
- 声明式 DSL：`Chart`、`LineChart` 和 `BarChart` 三个入口
- 基础交互：点击数据项、选中高亮、双击复位
- 手势交互：拖拽平移、双指缩放、视口变化回调
- 自动量程：生成易读的坐标刻度，柱状图自动包含零基线
- 多平台：Android、iOS、JS 使用标准 KMP 构建，HarmonyOS 使用独立构建入口

## 快速开始

将组件发布到 Maven Local：

```shell
./gradlew :KuiklyChart:publishToMavenLocal
```

在业务的 `commonMain` 中添加依赖：

```kotlin
dependencies {
    implementation("com.tencent.kuiklybase:KuiklyChart:1.0.0")
}
```

最小折线图：
![img.png](docs/img/img.png)

```kotlin
LineChart {
    title = "近一周访问趋势"
    height = 280f

    line("访问量") {
        points(
            "周一" to 42,
            "周二" to 58,
            "周三" to 51,
            "周四" to 76,
            "周五" to 89
        )
        color = Color(0xFF3B82F6)
        showPoints = true
    }

    grid {
        horizontalVisible = true
        dashed = true
    }

    onPointSelected { selection ->
        println("${selection.point.label}: ${selection.point.value}")
    }
}
```

分组柱状图与逐柱配色：

![img_1.png](docs/img/img_1.png)

```kotlin
BarChart {
    title = "季度营收"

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
}
```

折线、柱状和面积可以通过 `Chart` 混合：

```kotlin
Chart {
    area("区间") {
        points("1月" to 20, "2月" to 31, "3月" to 28)
        fillColor = Color(0x333B82F6)
    }
    line("目标") {
        points("1月" to 24, "2月" to 24, "3月" to 24)
    }
}
```

## 交互

```kotlin
LineChart {
    line("访问量") { /* points... */ }

    interaction {
        enabled = true
        selectionRadius = 24f
        panEnabled = true
        zoomEnabled = true
        minimumZoom = 1f
        maximumZoom = 4f
    }

    onPointSelected { selection -> /* 点击数据项 */ }
    onViewportChanged { viewport -> /* 平移或缩放 */ }
}
```

- 单击折线点或柱条：选中并高亮
- 横向拖拽：在放大后平移数据
- 双指捏合：缩放到 `minimumZoom..maximumZoom`
- 双击：恢复最小缩放和初始位置

## 工程结构

```text
KuiklyChartUI/
├── KuiklyChart/       # commonMain 组件、DSL、Canvas 渲染与跨平台测试
├── shared/            # 可运行的 Kuikly 示例页
├── androidApp/        # Android 示例宿主
├── docs/chart-api.md  # 完整 API 文档
└── settings.ohos.gradle.kts
```

## 运行与验证

```shell
# Android 示例
./gradlew :androidApp:runDebug

# Android 单元测试
./gradlew :KuiklyChart:testDebugUnitTest

# JS 编译和浏览器测试
./gradlew :KuiklyChart:jsTest :shared:compileKotlinJs

# HarmonyOS KMP 构建
./gradlew -c settings.ohos.gradle.kts :KuiklyChart:compileKotlinOhosArm64
```

示例页名称为 `chart`。iOS、Web 和 HarmonyOS 宿主可按照 Kuikly 官方工程接入方式加载
`shared` 产物。

## 文档

完整属性、事件、数据模型和设计说明见 [docs/chart-api.md](docs/chart-api.md)。

## License

KuiklyChart 遵循仓库中的 [LICENSE](LICENSE)。

