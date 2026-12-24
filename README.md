# ALG-Library（Android Liquid Glass Component Library）

一套从 **图书（AndroidReader）** 与 **课表（AI-Timetable）** 两个原生 Android 项目中提炼、解耦并工程化的 **iOS 26 风格 AGSL 液态玻璃（Liquid Glass）Jetpack Compose 组件库**。

底层基于 [Kyant0/AndroidLiquidGlass (`io.github.kyant0:backdrop`)](https://github.com/Kyant0/AndroidLiquidGlass)，并结合自研 **AGSL `RuntimeShader` 混合透镜着色器**、**120Hz 零重组布局/绘制阶段动画架构**、**解析精确 G2 曲率连续超椭圆（Squircle）** 与 **Apple 风格基础交互控件**，支持深浅色自动适配与无 `Backdrop` 时的优雅降级。

---

## 核心设计亮点与工程沉淀

1. **三层渲染与 120Hz 零重组架构**：
   - 所有手势拖拽、变形缩放、圆角插值与表面高光动画严格在 `Modifier.layout`、`Modifier.graphicsLayer`、`Modifier.drawBehind` / `onDrawSurface` 阶段读取状态，避免动画帧触发 Compose 重组。
   - 内置 129 档 `0.5.dp` 步进预缓存圆角池（`cachedRoundedCornerShape`），消除高帧率变形时的 `RoundedCornerShape` GC 分配。
   - `LiquidGlassDynamicMorphCard` 在变形运动期间自动降级为单次采样折射（关闭 7 通道色散与内阴影、适度收敛模糊半径），静止瞬间无缝恢复完整色散与内凹液面高光。
2. **自定义 AGSL 混合透镜着色器（`inwardPinchLens`）**：
   - 用于底部悬浮导航栏水滴放大镜：垂直轴采用零边界阶跃穹顶折射曲线（`6.75 * t * (1 - t)^2`），保证折射后的导航栏上下边框与外侧平滑衔接；水平轴采用经典凸透镜水滴边缘放大曲线，叠加 7 波段光谱色散。
3. **双层离屏光学采样导航栏（`LiquidGlassBottomNavBar`）**：
   - 未选中层渲染静态低饱和图标；离屏层以 `alpha = 0.001f` 维持绘制通道并被 `layerBackdrop` 以 100% 不透明度捕获为强调色图标；滑动玻璃水滴联合采样「背景 + 底座 + 离屏强调色层」，即使停在两个 Tab 之间，也仅水滴镜头内的像素呈现高亮强调色与边缘折射。
4. **统一设计规范与无障碍升级（`v1.2.0` 新增）**：
   - **完整 Token 底座**：新增 `LiquidGlassSpacing`（8dp 宏观 + 4dp 微观）、`LiquidGlassRadii`、`LiquidGlassTypography`（对齐 Apple HIG 2025-12 Default/Emphasized 字重，`11.sp` 硬下限）、`LiquidGlassWindowSizeClass`（5 档 M3/Ant 统一断点 + 4/8/12 主网格 & 24 列仪表盘子网格）。
   - **Apple HIG 2026 Liquid Glass 材质分层与降级**：支持 `reduceTransparency`（一键切至高不透明实体表面）与 `highContrast`（高对比度配色与描边）；`LiquidGlassSurface(crystalClear = true)` 新增 `clearDimmingAlpha`（亮底富视觉背景建议 `0.35f` 压暗层）。**Regular 玻璃用于文字密集的弹窗/导航/弹层，Clear 仅用于富视觉媒体背景，普通内容层使用 `AppleSectionCard`。**
   - **无障碍全覆盖**：所有交互控件默认保证 **`48.dp` 最小触控热区**（含滑块、分段器、圆形按钮、胶囊筛选器、可点击页码点）；为 `LiquidGlassBottomNavBar`、`LiquidGlassSegmentedControl`、`AppleSlimSlider`、`AppleSwitchRow` 等补齐完整 TalkBack 语义并隔离离屏 `alpha = 0.001f` 图层；弹窗/锚点弹层内置 `BackHandler` 与焦点分组。
   - **WCAG 2.2 AA 对比度达标**：新增 `onAccent`（修复深色 Sakana 雾海青主按钮对比度至 `6.55:1`）与 `onSecondaryAccent`（修复锦鲤珊瑚橙角标对比度至 `7.32:1` / `8.14:1`），校准 `labelTertiary` 与浅色 `success`。
5. **实战避坑与稳定性加固（详见 [设计规范 docs/DESIGN_SPEC.md](docs/DESIGN_SPEC.md) · [实战避坑手册 docs/PITFALLS.md](docs/PITFALLS.md)）**：
   - **非 `CornerBasedShape` 安全守卫**：`LiquidGlassSurface` / `LiquidGlassMorphCard` / `LiquidGlassDynamicMorphCard` 均在调用 `lens()` 前校验 `shape is CornerBasedShape`，防止传入 `SquircleShape` 等自定义路径形状时触发底层异常（沉淀自 `AI-Timetable v1.5.1` 修复）。
   - **安全区定高居中玻璃弹层**：`LiquidGlassDialog` / `LiquidGlassPagerDialog` 默认采用 `RoundedCornerShape` 与 `BoxWithConstraints` 安全区高度约束，避免内嵌 `HorizontalPager` + 滚动内容时出现高度塌陷或翻页抖动。
   - **稳定状态栏高度（`rememberStableStatusBarTop`）**：结合 `getInsetsIgnoringVisibility(statusBars + displayCutout)` 按屏幕方向缓存高度，彻底消除从沉浸式页面返回时顶部渐进模糊、标题栏与弹窗跳动。
   - **非裁切玻璃角标与滚动容器手势仲裁**：`LiquidGlassCircleButton` 与 `LiquidGlassIconBadge` 原生支持不越界裁切的小红点/数字角标；`AppleSlimSlider`（`scrollSafe = true`）与 `LiquidGlassSegmentedControl` 均内置横纵斜率阈值判断，在 `LazyColumn` / `verticalScroll` 弹层内上下滑动不会误触。

---

## 模块与组件全景

包名：`com.sakana.liquidglass`

| 子包 | 核心类 / 组件 | 来源沉淀 | 功能说明 |
| :--- | :--- | :--- | :--- |
| `theme` | `LiquidGlassTheme`、`LiquidGlassColors`、`LiquidGlassPalettes`、`LiquidGlassSpacing`、`LiquidGlassRadii`、`LiquidGlassTypography`、`LiquidGlassAccessibilityConfig`、`LiquidGlassWindowSizeClass`、`rememberLiquidGlassLayoutMetrics`、`rememberStableStatusBarTop`、`rememberLiquidGlassBackdrop` | 阅读器 & 课表解耦 & v1.2 规范底座 | 统一设计 Token 底座、5 档响应式断点、无障碍降级开关（`reduceTransparency` / `highContrast`）；内置 `AppleLight/Dark` 与 `SakanaLight/Dark` 预设（全通过 WCAG 2.2 AA） |
| `shape` | `SquircleShape`、`cachedRoundedCornerShape` | 阅读器 & 课表 | 解析精确 iOS G2 连续超椭圆（`CALayerCornerCurve.continuous`）与 120Hz 预缓存圆角池 |
| `motion` | `rememberApplePressScaleState`、`morphTriggerVisibility`、`AnimatedLiquidDotsIcon`、`AnchorBoundsPx`、`toAnchorBoundsPx`、`blockChildPointerEvents` | 阅读器 & 课表 | Apple 弹簧按压缩放、锚点按钮显隐协同动画、3 圆点液态聚合/分裂图标、根窗口像素坐标捕获与防误触拦截 |
| `shader` | `BackdropEffectScope.inwardPinchLens` | 阅读器 & 课表 | Android 13+ (API 33) 自定义 AGSL 混合透镜与 7 波段色散 `RuntimeShader` 扩展 |
| `surface` | `LiquidGlassSurface`、`LiquidGlassCircleButton`、`LiquidGlassIconBadge`、`LiquidGlassBadge`、`LiquidGlassToastPill`、`LiquidGlassToastHost` | 阅读器 & 课表 | 通用液态玻璃容器（支持 `crystalClear` / `strongTint` / 按压发光 / 无 Backdrop 降级）、带红点/计数角标的圆形玻璃按钮、iOS 26 玻璃折射/渐变图标徽章、顶部悬浮提示胶囊 |
| `dialog` | `LiquidGlassDialog`、`LiquidGlassPagerDialog`、`LiquidGlassPagerIndicator` | 课表 | 居中液态玻璃模态弹窗（安全区定高 + IME 避让 + 自动 `RoundedCornerShape` 防 `lens()` 崩溃）、开箱即用的多页新手引导/向导容器与弹性胶囊页码指示器 |
| `navigation` | `LiquidGlassBottomNavBar`、`GlassNavItem`、`TopProgressiveBlurEdge` | 阅读器 & 课表 | 3–5 Tab 悬浮可拖拽水滴放大镜导航栏（带速度拉伸、触觉反馈、深色底图自适应）、顶部 3 层渐进可变模糊羽化带 |
| `controls` | `LiquidGlassSegmentedControl`、`AppleSlimSlider` | 阅读器 & 课表 | 支持点击与拖拽的液态玻璃分段控制器；轨道微胀 + 拖拽透明水滴滑块 |
| `morph` | `LiquidGlassMorphCard`、`LiquidGlassDynamicMorphCard`、`LiquidGlassAnchoredMorphPopover`、`LiquidGlassMultiStageMorphOrb`、`AppleMenuOrbGlyph` | 阅读器 & 课表 | 静态/动态 120Hz 变形玻璃卡片；从任意按钮/列表行原地膨胀的锚点变形弹层；抽离自阅读器的多阶段右下角悬浮球原地变形容器 |
| `primitives` | `AppleSectionCard`、`AppleGlassRow`、`ApplePrimaryButton`、`AppleSecondaryButton`、`AppleGlassTextField`、`AppleActionNavRow`、`AppleSwitchRow`、`AppleSelectablePill`、`AnimatedCounterText`、`LiquidPulseOrb` | 课表 | 配套 Apple 风格卡片、玻璃列表行、主次按钮、输入框、开关行、胶囊筛选器、滚动数字计数器与双色旋转脉冲光球 |

---

## 环境要求

- **Android**：`minSdk = 26`，`compileSdk = 36`，JDK 17
- **实时 AGSL 透镜折射**：Android 13（API 33）及以上生效；API 26–32 自动优雅降级为高光半透明材质，无崩溃
- **传递依赖**：库内部通过 `api("io.github.kyant0:backdrop:1.0.6")` 导出 `Backdrop`、`layerBackdrop`、`rememberLayerBackdrop`，接入方无需重复声明

---

## 接入方式

### 方式一：通过 JitPack 引入（推荐）

1. 在项目的 `settings.gradle.kts` 中添加 JitPack 仓库：

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

2. 在应用模块的 `build.gradle.kts` 中添加依赖：

```kotlin
dependencies {
    implementation("com.github.655524:ALG-Library:v1.2.0")
}
```

### 方式二：作为本地 Gradle 模块或 Git Submodule 复用

将本仓库的 `liquidglass` 目录纳入工程 `settings.gradle.kts`：

```kotlin
include(":liquidglass")
// 若位于外部目录：
// project(":liquidglass").projectDir = file("E:/ALG Library/liquidglass")
```

然后在 `app/build.gradle.kts` 中直接依赖：

```kotlin
dependencies {
    implementation(project(":liquidglass"))
}
```

---

## 快速上手示例

### 1. 应用根容器：主题 + Backdrop + 顶部渐进模糊 + 底部液态玻璃导航栏 + Toast

```kotlin
@Composable
fun MyLiquidGlassApp() {
    val isDark = isSystemInDarkTheme()
    // 可选 LiquidGlassPalettes.AppleLight / AppleDark 或 SakanaLight / SakanaDark
    val palette = if (isDark) LiquidGlassPalettes.SakanaDark else LiquidGlassPalettes.SakanaLight

    LiquidGlassTheme(
        darkTheme = isDark,
        colors = palette,
        reduceTransparency = false, // 响应系统「降低透明度」设置
        highContrast = false,       // 响应系统「增强对比度」设置
        configureSystemBars = true,
    ) {
        val shellBackdrop = rememberLiquidGlassBackdrop()
        var selectedTab by remember { mutableIntStateOf(0) }
        var toastMessage by remember { mutableStateOf<String?>(null) }

        val navItems = remember {
            listOf(
                GlassNavItem("home", "主页", Icons.Outlined.Home, Icons.Rounded.Home),
                GlassNavItem("explore", "发现", Icons.Outlined.Search, Icons.Rounded.Search),
                GlassNavItem("settings", "设置", Icons.Outlined.Settings, Icons.Rounded.Settings),
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // 1) 主内容层：挂上 layerBackdrop 供所有玻璃组件采样折射
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(shellBackdrop)
            ) {
                // 你的页面内容...
            }

            // 2) 顶部状态栏渐进可变模糊羽化
            TopProgressiveBlurEdge(
                backdrop = shellBackdrop,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // 3) 底部可拖拽水滴放大镜悬浮导航栏
            LiquidGlassBottomNavBar(
                backdrop = shellBackdrop,
                items = navItems,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter),
            )

            // 4) 顶部悬浮玻璃 Toast
            LiquidGlassToastHost(
                message = toastMessage,
                backdrop = shellBackdrop,
                icon = Icons.Rounded.CheckCircle,
            )
        }
    }
}
```

### 2. 锚点原地变形弹层（`LiquidGlassAnchoredMorphPopover`）

```kotlin
var showPopover by remember { mutableStateOf(false) }
var anchorBounds by remember { mutableStateOf<AnchorBoundsPx?>(null) }
var buttonCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

// 触发按钮：配合 morphTriggerVisibility 与 toAnchorBoundsPx() 实现无缝融合
LiquidGlassCircleButton(
    backdrop = shellBackdrop,
    icon = Icons.Rounded.Settings,
    contentDescription = "设置",
    crystalClear = true,
    onClick = {
        anchorBounds = buttonCoords.toAnchorBoundsPx()
        showPopover = true
    },
    modifier = Modifier
        .onGloballyPositioned { buttonCoords = it }
        .morphTriggerVisibility(
            expanded = showPopover,
            iconMotion = MorphIconMotion.GearSpin,
        ),
)

// 放在根容器顶层，点击按钮即从该位置原地液态膨胀展开
LiquidGlassAnchoredMorphPopover(
    visible = showPopover,
    anchorBounds = anchorBounds,
    backdrop = shellBackdrop,
    expandedWidth = 316.dp,
    expandedHeight = 360.dp,
    triggerStyle = MorphTriggerStyle.CircleGlass,
    onDismiss = { showPopover = false },
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("偏好设置", fontWeight = FontWeight.Bold)
        LiquidGlassSegmentedControl(
            items = listOf("浅色", "深色", "跟随系统"),
            selectedIndex = themeIdx,
            onSelect = { themeIdx = it },
        )
        AppleSlimSlider(
            value = progress,
            onValueChange = { progress = it },
            scrollSafe = true,
        )
    }
}
```

### 3. 多阶段悬浮球原地变形容器（`LiquidGlassMultiStageMorphOrb`）

```kotlin
var orbStage by remember { mutableIntStateOf(0) } // 0 = 圆形球, 1 = 快捷菜单, 2 = 详细面板

LiquidGlassMultiStageMorphOrb(
    currentStage = orbStage,
    backdrop = shellBackdrop,
    expandedStages = listOf(
        MorphOrbStageSpec(width = 252.dp, height = 240.dp, cornerRadius = 28.dp, enterInitialScale = 0.44f),
        MorphOrbStageSpec(width = 360.dp, height = 440.dp, cornerRadius = 34.dp, endPadding = 12.dp, bottomPadding = 10.dp, enterInitialScale = 0.76f),
    ),
    onOrbClick = { orbStage = 1 },
    modifier = Modifier.align(Alignment.BottomEnd),
) { stageIdx ->
    when (stageIdx) {
        1 -> { /* 快捷菜单内容，点击某项可切换 orbStage = 2 */ }
        2 -> { /* 展开的大设置卡片内容，点击关闭可回到 orbStage = 0 */ }
    }
}
```

### 4. 居中液态玻璃多页弹窗与玻璃图标徽章（`v1.1.0` 新增）

```kotlin
// 带红点/数字角标的圆形液态玻璃按钮（角标位于圆弧裁切外层，不会被切边）
LiquidGlassCircleButton(
    backdrop = shellBackdrop,
    icon = Icons.Rounded.Notifications,
    contentDescription = "通知",
    badgeCount = 3,
    onClick = { showGuide = true },
)

// iOS 26 液态玻璃图标徽章（传入 backdrop 开启真实折射；传入 containerBrush 切换渐变玻璃质感）
LiquidGlassIconBadge(
    icon = Icons.Rounded.Star,
    backdrop = shellBackdrop,
    size = 52.dp,
    showBadgeDot = true,
    onClick = { /* ... */ },
)

// 安全区定高多页引导弹窗（内置 RoundedCornerShape 防 lens() 崩溃 & 弹性胶囊指示器）
LiquidGlassPagerDialog(
    visible = showGuide,
    backdrop = shellBackdrop,
    pageCount = 3,
    onDismissRequest = { showGuide = false },
    footer = { currentPage, total, goToPage, dismiss ->
        ApplePrimaryButton(
            text = if (currentPage < total - 1) "下一步" else "开始体验",
            onClick = { if (currentPage < total - 1) goToPage(currentPage + 1) else dismiss() },
            modifier = Modifier.fillMaxWidth(),
        )
    },
) { page ->
    Text("第 ${page + 1} 页内容", fontWeight = FontWeight.Bold)
}
```

---

## 规范与实战避坑文档

- 👉 **[统一 UI 设计规范 docs/DESIGN_SPEC.md](docs/DESIGN_SPEC.md)**：提炼自 Apple HIG（含 iOS 26 Liquid Glass）、M3、Fluent 2、Carbon、Atlassian 与 Ant Design v6 的统一间距/圆角/排版/断点/无障碍/对比度规范与 API 映射。
- 👉 **[实战避坑手册 docs/PITFALLS.md](docs/PITFALLS.md)**：持续归档真实项目中的 AGSL 透镜限制、`HorizontalPager` 跳转打断、沉浸式状态栏跳动、120Hz 掉帧、TalkBack 语义、`IntrinsicSize` 崩溃、Clear 玻璃亮底压暗与 `AndroidView(WebView)` 刷白等经验。

---

## 本地构建与发布验证

要求 JDK 17、Android SDK（`compileSdk 36`）与 Gradle 8.10.2：

```powershell
# 编译 Release AAR
.\gradlew.bat :liquidglass:assembleRelease

# 本地模拟 JitPack Maven 发布（写入本地 ~/.m2/repository）
.\gradlew.bat :liquidglass:publishReleasePublicationToMavenLocal
```

编译产物：`liquidglass/build/outputs/aar/liquidglass-release.aar`。

---

## 致谢

- 底层 AGSL Backdrop 引擎：[Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)
- 视觉与交互提炼来源：[AndroidReader](https://github.com/655524/AndroidReader) & [AI-Timetable](https://github.com/655524/AI-Timetable)
