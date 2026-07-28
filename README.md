# KuiklyChart

KuiklyChart 是基于 [KuiklyUI](https://github.com/Tencent-TDS/KuiklyUI) Canvas
实现的跨平台图表组件库。组件、坐标计算和交互逻辑全部位于 `commonMain`，
一套代码支持 Android、iOS、Web 与 HarmonyOS。

## 功能

- 折线图：多序列趋势、数据点、数值标签、坐标轴和网格线
- 柱状图：分组对比、单序列颜色或逐柱配色、正负值与数值标签
- 面积图：作为折线图的填充扩展
- 饼图：切片占比、自动配色、百分比标签、图例与点击选中
- 环形图：可配置内外半径、中心文本、切片突出显示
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

### 发布到 GitHub Packages

仓库通过 [Publish GitHub Package](.github/workflows/publish.yml) 工作流自动发布 Maven 包：

1. 在 GitHub Releases 创建并发布 `v1.0.0` 形式的语义化版本。
2. 工作流会使用去掉 `v` 的标签值作为 Maven 版本，先运行组件测试。
3. 测试通过后，发布 `com.tencent.kuiklybase:kuiklychart:<version>` 到仓库 Packages。

也可以打开仓库的 **Actions → Publish GitHub Package → Run workflow**，选择要发布的
分支并输入版本号（例如 `1.0.1`）手动发布。版本号可以带 `v` 前缀。

工作流使用仓库自动生成的 `GITHUB_TOKEN`，不需要额外配置发布 Secret。同一 Maven
版本不能重复发布；重新发布时需要使用新的版本号。

消费 GitHub Packages 中的组件时，添加 Maven 仓库：

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/junwang666/kuiklychartui")
    credentials {
        username = providers.gradleProperty("githubUser").orNull
            ?: System.getenv("GITHUB_USER")
        password = providers.gradleProperty("githubToken").orNull
            ?: System.getenv("GITHUB_TOKEN")
    }
}
```

下载 GitHub Packages 中的公开 Maven 包同样需要认证。建议在消费方本机的
`~/.gradle/gradle.properties` 配置凭据，不要提交到仓库：

```properties
githubUser=你的GitHub用户名
githubToken=具有read:packages权限的Personal Access Token
```

在业务的 `commonMain` 中添加依赖：

```kotlin
dependencies {
    implementation("com.tencent.kuiklybase:kuiklychart:1.0.0")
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

饼图和环形图：

```kotlin
PieChart {
    title = "设备分布"
    slice("Android", 52, Color(0xFF3B82F6))
    slice("iOS", 31, Color(0xFF8B5CF6))
    slice("Web", 17, Color(0xFF10B981))
    labels {
        showPercentage = true
    }
    onSliceSelected { selection ->
        println("${selection.slice.label}: ${selection.percentage}")
    }
}

DonutChart {
    title = "订单状态"
    centerText = "1,248"
    slice("已完成", 68, Color(0xFF10B981))
    slice("处理中", 22, Color(0xFF3B82F6))
    slice("已取消", 10, Color(0xFFEF4444))
    style {
        innerRadiusRatio = 0.58f
        selectedOffset = 10f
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
