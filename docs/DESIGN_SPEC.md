# ALG-Library 统一 UI 设计规范（Design Specification）

> 本文档是 `com.sakana.liquidglass`（`v1.2.0+`）的官方设计规范与代码 Token 映射指南。
> 以 **Apple Human Interface Guidelines（HIG，含 2025-12 排版更新与 iOS 26 Liquid Glass 规范）** 为可用性、无障碍与材质分层主基准，融合 **Material Design 3、Microsoft Fluent 2、IBM Carbon、Atlassian Design System、Ant Design v6** 的工程实践，消解彼此冲突的刻度与断点。

---

## 一、六大设计系统核心基线对比

| 设计系统 | 间距基准与刻度 | 网格与水槽 (Gutter) | 响应式断点 (dp / px) | 排版 / 对比度基准 | 最小触控目标 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Apple HIG** | 遵循 Safe Area、Margins 与 Layout Guides | 平台自适应（Compact / Regular Size Classes） | 按 Size Class 自适应 | iOS/iPadOS 默认 `17pt` / 最小 `11pt`；支持 `≥200%` 放大；`≤17pt` `4.5:1`、`≥18pt` 或 Bold `3:1` | iOS/iPadOS `44×44pt` |
| **Material Design 3** | **8dp 宏观 + 4dp 精细/排版基线** | 流式自适应 + 1–3 窗格 | Compact `<600` / Medium `600–839` / Expanded `840–1199` / Large `1200–1599` / Extra-large `≥1600` | 语义化 Type Scale + 4dp 排版基线对齐 | **`48×48dp`**，相邻间隔 `≥8dp` |
| **Microsoft Fluent 2** | **4px 基准**，17 档（`2/6/10` 仅用于图标光学校正） | 12 列典型框架 | `small 320–479` / `medium 480–639` / `large 640–1023` / `x-large 1024–1365` / `xx-large 1366–1919` / `xxx-large ≥1920` | 跨平台测量（Web `px` / Android `dp` / iOS `pt`）；图标居中、文本左对齐 | iOS & Web `44×44`，Android `48×48` |
| **IBM Carbon** | **8px mini-unit**；`$spacing-01 (2px)` ~ `$spacing-13 (160px)` | 2x Grid；4 / 8 / 16 列，Gutter `32px` 或无水槽 | `Small 320` / `Medium 672` / `Large 1056` / `X-Large 1312` / `Max 1584` | Token 静态不变、随断点换档；**父容器（Stack）管 `gap`，子组件不带 `margin`** | 遵循 WCAG 与组件最小高度 |
| **Atlassian** | **8px 基准**（`space.100 = 8px`）；`025(2)` ~ `1000(80)` + 负向 Token | 顶层容器对齐网格，配合 Bleed 处理负间距 | 按容器宽度弹性缩放 | Small `0–8` / Medium `12–24` / Large `32–80` | 保留充足交互留白 |
| **Ant Design v6** | 基础网格单位 **`8`**（偶数原则） | **24 列** Flexbox 栅格（衍生自 12 列），**建议单行最多 4 盒** | `xs <576` / `sm ≥576` / `md ≥768` / `lg ≥992` / `xl ≥1200` / `xxl ≥1600` / `xxxl ≥1920` | 统一设计画板 `1440px`（内容区 `1168px`）；Gutter 固定、列宽弹性 | 桌面高密度为主，移动端需补强 |

### 冲突裁定原则（零混用）
1. **间距刻度**：唯一采用 **8dp 宏观主刻度 + 4dp 微观半步刻度**；`2dp` 仅限描边、图标光学校正或极紧凑角标偏移；常规布局严禁出现 `5, 7, 9, 10, 11, 13, 14, 15, 18, 22, 28` 等魔数。
2. **网格列数**：主结构统一 **4 / 8 / 12 列**；**24 列**仅作为高密度仪表盘/课表子网格（单行最多 4 盒），同一页面禁止混用 16 列与 24 列。
3. **触控热区**：Android 强制 **`48×48dp`**（视觉可纤细，命中区必须达标）；相邻可点击目标间隔 **`≥8dp`**。
4. **间距归属**：遵循 Carbon Stack 理念——子组件不硬编码外部 `margin`，统一由父容器 `Arrangement.spacedBy` / `gap` 分配。

---

## 二、间距与圆角 Token（`LiquidGlassTheme.spacing` / `radii`）

### 2.1 唯一间距刻度（`LiquidGlassSpacing`）

| 代码 API (`LiquidGlassTheme.spacing.*`) | 数值 | 倍数 (8dp基准) | 允许场景 |
| :--- | :---: | :---: | :--- |
| `space0` | `0.dp` | `0×` | 清零 / 贴边 |
| `space025` | `2.dp` | `0.25×` | **受限微调**：描边、图标光学校正、角标偏移 |
| `space050` | `4.dp` | `0.5×` | 紧密关联元素（图标与文字微距、分段器内缩、标签与输入微距） |
| `space100` | **`8.dp`** | **`1×`** | **基准单位**：`minTouchTargetSpacing`、按钮图标间距、芯片组间距 |
| `space150` | `12.dp` | `1.5×` | 列表行垂直内边距、弹窗内部段落间距、输入框水平/垂直内边距 |
| `space200` | **`16.dp`** | **`2×`** | **标准间距**：Compact 页边距、标准卡片内边距、默认水槽、按钮水平内边距 |
| `space300` | **`24.dp`** | **`3×`** | 弹窗内边距、区块分隔、Medium/Expanded 页边距与窗格间距 |
| `space400` | `32.dp` | `4×` | Large/XL 页边距、主模块大间距、空状态留白 |
| `space500` | `40.dp` | `5×` | 页面级大段落过渡 |
| `space600` | **`48.dp`** | `6×` | `minTouchTarget`（Android 最小触控热区参考） |
| `space800` | `64.dp` | `8×` | 悬浮底部导航栏标准高度 / 桌面大屏英雄区留白 |

语义图标阶梯：`iconSm = 16.dp`、`iconMd = 20.dp`、`iconLg = 24.dp`。

### 2.2 统一圆角阶梯（`LiquidGlassTheme.radii`）

| 代码 API (`LiquidGlassTheme.radii.*`) | 数值 | 典型用途 |
| :--- | :---: | :--- |
| `sm` | `8.dp` | 小型内嵌徽标 / 分段滑块内圆角下限 |
| `md` | `12.dp` | 输入框（`AppleGlassTextField`）、玻璃行（`AppleGlassRow`）、分段器（`LiquidGlassSegmentedControl`） |
| `lg` | `16.dp` | 主/次按钮（`ApplePrimaryButton` / `AppleSecondaryButton`）、紧凑卡片 |
| `xl` | `24.dp` | 标准卡片（`AppleSectionCard`）、通用玻璃容器（`LiquidGlassSurface`） |
| `xxl` | `28.dp` | 居中弹窗（`LiquidGlassDialog`）、锚点弹层（`LiquidGlassAnchoredMorphPopover`）、大变形面板 |

> **光学参数例外说明**：AGSL 着色器参数（如 `blurRadius`、`refractionHeight`、`refractionAmount`）与玻璃高光描边（`0.6.dp`–`1.2.dp`）属于光学微调参数，不强制套用 4/8dp 间距刻度。

---

## 三、响应式断点与网格（`LiquidGlassTheme.layout`）

通过 `LiquidGlassWindowSizeClass` 与 `LiquidGlassLayoutMetrics`（`rememberLiquidGlassLayoutMetrics()`）统一驱动：

| `sizeClass` | 宽度范围 | `columns` | `subGridColumns` | `maxBoxesPerRow` | `recommendedPanes` | `margin` | `gutter` | `dialogMaxWidth` | `navBarMaxWidth` | `maxContentWidth` |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `Compact` | `< 600.dp` | 4 | 4 | 1 | 1 | `16.dp` | `16.dp` | `392.dp` | `440.dp` | `600.dp` |
| `Medium` | `600–839.dp` | 8 | 12 | 2 | 1 | `24.dp` | `16.dp` | `480.dp` | `440.dp` | `840.dp` |
| `Expanded` | `840–1199.dp` | 12 | 24 | 4 | 2 | `24.dp` | `24.dp` | `560.dp` | `440.dp` | `1200.dp` |
| `Large` | `1200–1599.dp` | 12 | 24 | 4 | 2 | `32.dp` | `24.dp` | `560.dp` | `440.dp` | `1200.dp` |
| `ExtraLarge` | `≥ 1600.dp` | 12 | 24 | 4 | 3 | `32.dp` | `24.dp` | `560.dp` | `440.dp` | `1440.dp` |

**安全区原则**：所有顶/底浮层边距必须叠加在系统 `Safe Area / WindowInsets`（`LocalStableStatusBarTop.current` + `navigationBars` + `ime`）之上，禁止硬编码状态栏高度。

---

## 四、语义排版与无障碍（`LiquidGlassTheme.typography`）

严格对齐 Apple HIG `2025-12` Dynamic Type 规范——`Large Title` 至 `Title 3` 默认字重为 **`Normal (Regular)`**，`Emphasized` 变体为 **`Bold / SemiBold`**；全局字号硬下限为 **`11.sp`**，禁止小数 `.sp`。

| 语义角色 (`LiquidGlassTheme.typography.*`) | 字号 / 行高 | 默认字重 | 强调变体 (`*Emphasized`) | 字距 (`letterSpacing`) | 典型用途 |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `largeTitle` | `32 / 40.sp` | Normal | Bold | `0.35.sp` | 页面顶部大标题 |
| `title1` | `28 / 34.sp` | Normal | Bold | `0.38.sp` | 模块主标题 / 滚动数字（`AnimatedCounterText`） |
| `title2` | `22 / 28.sp` | Normal | Bold | `-0.26.sp` | 卡片组 / 弹层标题 |
| `title3` | `20 / 25.sp` | Normal | SemiBold | `-0.45.sp` | 子区块标题 |
| `headline` | `16 / 22.sp` | **SemiBold** | — | `-0.31.sp` | 列表主标题 / 强调条目 |
| `body` | **`16 / 24.sp`** | Normal | SemiBold | `-0.31.sp` | **默认正文基准** |
| `callout` | `15 / 21.sp` | Normal | SemiBold | `-0.23.sp` | 辅助说明段落 |
| `subhead` | `14 / 20.sp` | Normal | SemiBold | `-0.15.sp` | 按钮文案、表单输入、行标题 |
| `footnote` | `13 / 18.sp` | Normal | SemiBold | `-0.08.sp` | Toast 提示、脚注、胶囊筛选标签 |
| `caption1` | `12 / 16.sp` | Normal | SemiBold | `0.sp` | 表单标签、列表副标题、时间戳 |
| `caption2`（硬下限） | **`11 / 14.sp`** | Normal | SemiBold | `0.06.sp` | 底部导航短标签、数字角标 |
| `monoBody` | `13 / 18.sp` | Normal | — | 默认 | 等宽代码 / Token / URL 输入 |

### 无障碍与 Dynamic Type 铁律
1. **触控热区**：所有可点击控件热区 `≥ 48.dp`（含 `AppleSlimSlider`、`LiquidGlassSegmentedControl`、`LiquidGlassCircleButton`、`AppleSelectablePill`、可点击 `LiquidGlassPagerIndicator`）；相邻交互目标间隔 `≥ 8.dp`。
2. **字体放大耐受**：核心正文支持系统字体放大 **`≥ 200%`**，容器严禁锁死文本高度（改用 `heightIn(min = ...)` / `defaultMinSize`）；`LiquidGlassSegmentedControl` 按 `fontScale` 动态增高（**禁止在 `BoxWithConstraints` 外套 `IntrinsicSize`**）；`LiquidGlassBottomNavBar` 短标签按 HIG 建议上限 `1.25f` 并补 `TextOverflow.Ellipsis`。
3. **TalkBack 语义**：自定义 `pointerInput` 控件必须显式暴露 `semantics`（滑块：`progressBarRangeInfo` + `setProgress`；导航栏/分段器：`selectableGroup` + `Role.Tab` + `selected` + `onClick` 动作；离屏采样层：`clearAndSetSemantics {}`）；`AppleSwitchRow` 整行 `toggleable`；模态弹窗/锚点弹层接入 `BackHandler` 与 `isTraversalGroup = true`。

---

## 五、iOS 26 Liquid Glass 材质分层与降级规范

对应 Apple HIG 2026 `materials.json` 与 `LiquidGlassTheme.accessibility`：

1. **功能层与内容层严格分离**
   - **功能层（允许 Liquid Glass）**：`LiquidGlassBottomNavBar`、悬浮按钮 `LiquidGlassCircleButton`、锚点弹层 `LiquidGlassAnchoredMorphPopover`、弹窗 `LiquidGlassDialog`、悬浮提示 `LiquidGlassToastPill`、顶栏 `TopProgressiveBlurEdge`。
   - **内容层（使用常规材质）**：列表、正文、表单与常规信息卡片一律使用 `AppleSectionCard`（基于 `colors.cardSurface`）。**例外**：滑块拇指、分段器滑块等瞬时激活交互控件可在按压/拖拽态呈现 Liquid Glass。
2. **Regular vs Clear 双变体**
   - **Regular（默认 `crystalClear = false`）**：带模糊与亮度自适应，用于文字密集的弹窗、导航、侧栏或复杂背景。
   - **Clear（`crystalClear = true`）**：高透玻璃，**仅限**覆盖在照片/视频/媒体等富视觉背景上；**当底层内容偏亮时，必须传入 `clearDimmingAlpha = 0.35f` 叠加暗色压暗层**以保证前景对比度。
3. **无障碍降级开关（`LiquidGlassTheme`）**
   - `reduceTransparency = true`：全库自动跳过实时 AGSL 折射/模糊（包括 `TopProgressiveBlurEdge` 与 `LiquidGlassBottomNavBar`），回退至高不透明稳固表面。
   - `highContrast = true`：自动切换高对比度配色（`withHighContrast()`）并加粗玻璃描边至 `1.2.dp`。

---

## 六、WCAG 2.2 AA 色彩对比度基准（内置预设实测）

| 颜色组合 | 实测对比度 | 结论 | 规范映射 |
| :--- | :---: | :---: | :--- |
| `SakanaLight` 雾海青 `#4A777D` on `#FFFFFF` / `#F5F5F7` | `4.97:1` / `4.56:1` | **PASS AA** | `onAccent = Color.White` |
| `SakanaLight` `accentSoftText #396166` on `#E4F0F2` | `5.87:1` | **PASS AA** | 浅青胶囊文字安全组合 |
| `SakanaDark` `onAccent #071A1D` on `#6BA6AE` | **`6.55:1`** | **PASS AA** | 修复原白字 `2.73:1` 缺陷 |
| `KoiCoral` `#FF7868` / `#FF8879` + `onSecondaryAccent #210A08` | **`7.32:1` / `8.14:1`** | **PASS AAA** | 修复原白字 `2.58:1` / `2.32:1` 缺陷 |
| Light `labelTertiary #707078` on `#F5F5F7` / `#FFFFFF` | `4.51:1` / `4.91:1` | **PASS AA** | 占位符与辅助说明 |
| Dark `labelTertiary #8A8A91` on `#1C1C1E` | `4.96:1` | **PASS AA** | 占位符与辅助说明 |
| Light `success #1E7E34` on `#FFFFFF` / `#F5F5F7` | `5.14:1` / `4.72:1` | **PASS AA** | 浅底成功态文字安全组合 |

---

## 七、业务页面与组件一致性审查清单（Audit Checklist）

将 `ALG-Library` 接入业务 App 后，按以下 6 项逐页巡检：

1. **间距与归属**：无 `5, 7, 9, 10, 11, 13, 14, 15, 18, 22, 28` 等非刻度布局魔数；子组件不自带外部 `margin`。
2. **断点与网格**：共用 `LiquidGlassTheme.layout`；常规页面 4/8/12 列，仪表盘 24 列子网格且单行 `≤ 4` 盒。
3. **触控热区与间隔**：所有可点击项 `≥ 48.dp`，相邻交互目标间隔 `≥ 8.dp`。
4. **字号与无障碍**：无 `< 11.sp` 与小数 `.sp` 字号；`200%` 字体放大不裁切/重叠；TalkBack 可完整操作自定义控件且无重复朗读。
5. **材质与降级**：功能层与内容层严格分离；亮底 `crystalClear = true` 配 `clearDimmingAlpha = 0.35f`；开启 `reduceTransparency` / `highContrast` 后界面清晰可用。
6. **对比度与安全区**：双主题均通过 WCAG 2.2 AA；全部顶/底浮层读取 `LocalStableStatusBarTop.current` 与 IME inset。
