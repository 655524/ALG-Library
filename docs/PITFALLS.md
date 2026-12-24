# Android Liquid Glass & Jetpack Compose UI 实战避坑手册

本手册持续沉淀从实际 Android 项目（`AndroidReader`、`AI-Timetable` 等）中踩过的真实 UI / AGSL / Compose 动画与交互坑。

原则：**能靠组件 API 直接防呆的问题，已经固化在 `:liquidglass` 源码里；不属于控件封装范畴的通用 Compose / Backdrop 实战经验，统一沉淀于此。**

---

## 1. 将 `SquircleShape` 等自定义 `Shape` 传入 `backdrop.lens()` 直接闪退

- **来源案例**：`AI-Timetable v1.5.0` → `v1.5.1`（首次启动新手引导弹窗直接崩溃）。
- **典型报错**：
  `UnsupportedOperationException: Only RoundedRectangularShape or CornerBasedShape is supported in lens effects`
- **根因**：
  `io.github.kyant0:backdrop` 的 `lens()` 着色器需要读取解析圆角半径来计算 SDF（Signed Distance Field），底层仅接受 `CornerBasedShape`（如 `RoundedCornerShape`、`CircleShape`）。传入基于 `Outline.Generic(Path)` 的 `SquircleShape` 时会直接抛异常。
- **反例**：
  ```kotlin
  // 危险：直接调用底层 drawBackdrop + lens() 时若传入 SquircleShape 会直接崩
  Modifier.drawBackdrop(
      backdrop = backdrop,
      shape = { SquircleShape(30.dp) },
      effects = {
          blur(18.dp.toPx())
          lens(14.dp.toPx(), 22.dp.toPx()) // 崩溃！
      },
  )
  ```
- **正确做法**：
  1. `ALG-Library` 的 `LiquidGlassSurface`、`LiquidGlassMorphCard`、`LiquidGlassDynamicMorphCard` 均已内置 `if (shape is CornerBasedShape)` 守卫，避免崩溃。
  2. **需要真实透镜折射效果的玻璃容器**（弹窗、浮层、导航栏、按钮）请使用 `RoundedCornerShape(...)` 或 `CircleShape`；`SquircleShape` 留给普通卡片（`AppleSectionCard`）或静态/渐变图标徽章（`LiquidGlassIconBadge`）。

---

## 2. 居中玻璃弹窗内嵌 `HorizontalPager` + `verticalScroll` 导致高度塌陷或翻页抖动

- **来源案例**：`AI-Timetable v1.5.1` 新手引导 4 页弹窗。
- **现象**：
  多页内容高度不同，切换页面时弹窗上下剧烈伸缩；或者在 `Column` 里给 `HorizontalPager` 设了 `Modifier.weight(1f)`，外层却没有明确高度上限，导致内容高度坍塌或被裁切。
- **根因**：
  `HorizontalPager` 内部各页若各自携带 `verticalScroll`，外层容器在 `wrapContentHeight` 模式下无法给出稳定约束。
- **正确做法**：
  - 直接使用 `ALG-Library v1.1.0` 新增的 `LiquidGlassPagerDialog` 或 `LiquidGlassDialog(maxHeight = 588.dp, fixedHeight = true)`。
  - 若自行实现，必须在 `BoxWithConstraints` 中扣除状态栏、导航栏与软键盘（IME）安全区后计算出固定高度（如 `(this.maxHeight - 12.dp).coerceAtMost(588.dp)`），再交给外层玻璃容器。
  - **注意作用域遮蔽**：在 `BoxWithConstraints` 内部，`this.maxHeight` 会遮蔽外层同名的 `maxHeight` 函数参数，需提前用局部变量（如 `requestedMaxHeight`）承接参数。

---

## 3. `HorizontalPager` 监听 `currentPage` 同步状态，导致编程跳转中途停在前一页

- **来源案例**：`AI-Timetable v1.4.0` → `v1.5.0`（「回本周」按钮点第一下跳到本周前一周，必须点第二下才到位）。
- **现象**：
  外部状态（例如 `selectedWeek`）与 `PagerState` 双向同步时，代码调用 `pagerState.animateScrollToPage(target)` 跨页滚动，动画滑过中间页时会突然刹停在目标页的前一页。
- **根因**：
  `LaunchedEffect(pagerState.currentPage)` 在平滑滚动**尚未结束**、刚越过中线进入中间页时就会触发，把中间页写回外部状态 `onPageChanged(intermediate)`；外部状态变化又触发另一侧的 `LaunchedEffect(selectedPage)` 发起新一轮 `animateScrollToPage(intermediate)`，直接打断了原本的跳转动画。
- **反例**：
  ```kotlin
  // 危险：currentPage 在动画途中会高频变化，引发状态回写打断动画
  LaunchedEffect(pagerState.currentPage) {
      onSelectedWeekChange(pagerState.currentPage + 1)
  }
  ```
- **正确做法**：
  改用 `snapshotFlow { pagerState.settledPage }`（仅在滑动/动画彻底落稳后触发），并加一个 `programmaticTargetPage` 锁，防止编程跳转期间反向回写：
  ```kotlin
  var programmaticTargetPage by remember { mutableStateOf<Int?>(null) }

  // 1) 外部状态变化 -> 驱动 Pager 跳转
  LaunchedEffect(targetPage) {
      if (pagerState.currentPage != targetPage) {
          programmaticTargetPage = targetPage
          try {
              pagerState.animateScrollToPage(targetPage)
          } finally {
              if (programmaticTargetPage == targetPage) {
                  programmaticTargetPage = null
              }
          }
      }
  }

  // 2) 仅在用户手势落稳且非编程跳转时同步回外部状态
  LaunchedEffect(pagerState) {
      snapshotFlow { pagerState.settledPage }
          .distinctUntilChanged()
          .collect { settled ->
              if (programmaticTargetPage == null && settled != latestTargetPage) {
                  onPageSelected(settled)
              }
          }
  }
  ```

---

## 4. 沉浸式页面（阅读器 / 横屏网页）切回时，顶栏与顶部渐进模糊剧烈跳动

- **来源案例**：`AndroidReader` 与 `AI-Timetable` 内嵌全屏页返回主界面。
- **现象**：
  退出隐藏状态栏的沉浸式界面瞬间，主页面顶部栏先贴到屏幕最顶（`0.dp`），几百毫秒后突然向下跳回状态栏下方。
- **根因**：
  `WindowInsets.statusBars` 在系统栏重新展示动画完成前会短暂返回 `0.dp`。
- **正确做法**：
  使用 `ALG-Library` 内置的 `LiquidGlassTheme(provideStableStatusBarTop = true)` 或手动调用 `rememberStableStatusBarTop()`，底层结合 `ViewCompat.getRootWindowInsets(view).getInsetsIgnoringVisibility(statusBars + displayCutout)` 按屏幕方向缓存稳定高度，并通过 `LocalStableStatusBarTop.current` 供顶栏、`TopProgressiveBlurEdge`、`LiquidGlassToastHost` 与 `LiquidGlassDialog` 统一读取。

---

## 5. 根 `LayerBackdrop` 未先绘制底色，导致液态玻璃折射出现黑块或脏边

- **来源案例**：`AndroidReader` 早期液态玻璃集成阶段。
- **现象**：
  当页面内容未铺满整屏、或存在透明背景区时，玻璃组件边缘的 AGSL 透镜把未初始化的透明像素采样进来，渲染成发黑脏块。
- **正确做法**：
  始终使用 `rememberLiquidGlassBackdrop(backgroundColor)`（或手动在 `rememberLayerBackdrop` 中先 `drawRect(backgroundColor)` 再 `drawContent()`），确保离屏图层永不出现未填充底色的透明像素。

---

## 6. 给圆形 `LiquidGlassCircleButton` 叠角标红点被 `clip(CircleShape)` 裁切

- **来源案例**：`AI-Timetable` 顶栏 AI 通知红点按钮。
- **现象**：
  如果把红点/数字角标写在 `LiquidGlassSurface` 的 `content` 内部，由于玻璃容器自身执行了 `.clip(CircleShape)`，位于右上角的角标会被圆弧切掉一半；若改为业务层单独套 `Box`，又容易忘记把 `morphTriggerVisibility` / `onGloballyPositioned` 挂到最外层导致按钮缩放隐藏时红点孤零零悬在空中。
- **正确做法**：
  - 直接使用 `v1.1.0` 的 `LiquidGlassCircleButton(showBadgeDot = true)` 或 `badgeCount = n`（或 `LiquidGlassIconBadge`）。
  - 组件内部始终以固定外层 `Box(modifier = modifier.size(size))` 包裹，角标作为 `LiquidGlassSurface` 的非裁切兄弟节点叠加在右上角，既不被圆弧裁切，也能与 `morphTriggerVisibility` / 锚点坐标捕获完全联动，且动态开关角标时不重建内部 `LiquidGlassSurface` 状态。

---

## 7. 120Hz 液态玻璃变形弹层掉帧（冷启动首帧卡顿 + 动画中重建 Shader）

- **来源案例**：`AndroidReader v2.0.2` 弹层帧率深度优化。
- **现象**：
  锚点弹层（`LiquidGlassAnchoredMorphPopover`）或悬浮球（`LiquidGlassMultiStageMorphOrb`）展开时掉到 40–60fps，前几帧明显卡顿。
- **根因**：
  1. 在组合阶段（Composition）读取动画进度导致每帧全树重组；
  2. 弹层首次挂载（冷组合）与弹簧动画时钟在同一帧启动，首帧被布局耗时吃掉导致跳帧；
  3. 动画期间每帧 `new RoundedCornerShape(r.dp)` 触发 GC，且 7 通道色散 + 内阴影每帧高负荷重算。
- **正确做法**（已内置在 `LiquidGlassDynamicMorphCard` 与变形容器中）：
  1. 动画值只在 `Modifier.layout`、`Modifier.graphicsLayer`、`onDrawSurface` 阶段读取；
  2. 使用 `cachedRoundedCornerShape(radiusDp)` 129 档预缓存圆角池；
  3. 首次展开前先执行 `withFrameNanos { }` 让冷组合帧完成后再起跑弹簧；
  4. 变形中（`isActivelyMorphing = true`）暂时关闭 7 通道色散与 `InnerShadow`、适当收敛模糊半径，静止瞬间无缝切回全画质。

---

## 8. 滚动弹层内的滑块 / 分段器误触与抢占手势

- **来源案例**：`AndroidReader` 与 `AI-Timetable` 设置弹层内嵌 `AppleSlimSlider` 与 `LiquidGlassSegmentedControl`。
- **现象**：
  手指在设置弹窗里上下滚动时，恰好落在滑块或分段器上，导致数值被误改或页面滚不动。
- **正确做法**：
  - 放进纵向滚动容器的滑块务必传 `AppleSlimSlider(..., scrollSafe = true)`；
  - `LiquidGlassSegmentedControl` 默认已内置横纵斜率仲裁，纵向位移超过阈值立即放权给父滚动容器并回弹预览态；
  - 编写自定义水平拖拽控件时，同样在 `awaitEachGesture` 内比较 `abs(dx)` 与 `abs(dy)` 与 `viewConfiguration.touchSlop`，切勿在 `awaitFirstDown` 后立即无条件 `change.consume()`。

---

## 9. 禁止将 `AndroidView(WebView)` 等原生硬件视图与 Compose UI 一同包裹在 `layerBackdrop` 内

- **来源案例**：`AI-Timetable v1.6.0` → `v1.6.1`（教务导课页顶部地址栏整块刷白消失）。
- **现象**：
  页面空态初次打开时，与 `AndroidView(WebView)` 同处一个 `Column.layerBackdrop(...)` 内的顶部地址栏（关闭按钮、输入框、刷新按钮、状态条、分割线）整块变纯白不可见，而 `layerBackdrop` 外部的卡片和底部悬浮栏正常显示。
- **根因**：
  `LayerBackdropNode.draw` 每帧调用两次 `drawContent()`（第二次录进离屏 `GraphicsLayer` / `RenderNode`）。在 Android 14+ / Chromium WebView 上，将原生硬件 `WebView` 双次录制进离屏图层（尤其空网页未触发后续重绘时）会干扰渲染状态，导致同组 Compose 兄弟节点被刷白。
- **反例**：
  ```kotlin
  // 危险：layerBackdrop 同时包裹纯 Compose 顶栏与原生 WebView
  Column(
      modifier = Modifier
          .fillMaxSize()
          .layerBackdrop(backdrop),
  ) {
      TopBar() // 在部分 Android 14+ / 定制 ROM 上会被整块刷白！
      AndroidView(factory = { WebView(it) })
  }
  ```
- **正确做法**：
  1. 顶部栏等不需要被下方玻璃采样的纯 Compose UI 彻底移出 `layerBackdrop`。
  2. 严禁把 `AndroidView(WebView)`（以及 `SurfaceView` / `TextureView` 等原生硬件渲染视图）包裹进 `layerBackdrop`。
  3. 当 `WebView` 处于活跃状态时，其上方悬浮玻璃控件传 `backdrop = null` 启用库内置的高光半透明降级材质；仅在纯 Compose 空态或非原生视图页面启用实时 `layerBackdrop`：
     ```kotlin
     val emptyStateBackdrop = rememberLiquidGlassBackdrop()
     val activeBackdrop = if (hasLoadedUrl) null else emptyStateBackdrop

     Column(modifier = Modifier.fillMaxSize()) {
         TopBar() // 完全脱离 layerBackdrop，永不被刷白
         if (!hasLoadedUrl) {
             EmptyStateContent(modifier = Modifier.weight(1f).layerBackdrop(emptyStateBackdrop))
         } else {
             AndroidView(
                 factory = { WebView(it) },
                 modifier = Modifier.weight(1f), // 不包裹任何 layerBackdrop
             )
         }
     }
     LiquidGlassSurface(backdrop = activeBackdrop) { /* 底部悬浮栏 */ }
     ```

---

## 10. 自定义手势控件 TalkBack 失明、离屏层重复朗读、`BoxWithConstraints` 禁套 `IntrinsicSize` 与 Clear 玻璃亮底压暗

- **来源案例**：`ALG-Library v1.2.0` 全量设计规范与 Apple HIG 2026 无障碍审查。
- **典型问题**：
  1. 用 `pointerInput` 自建的滑块、分段器、水滴导航栏在开启 TalkBack 后无法聚焦操作；且导航栏用于透镜折射采样的离屏层（`alpha = 0.001f`）仍保留在无障碍树中，会导致屏幕阅读器重复朗读隐藏 Tab。
  2. 为防止大字体裁切，若误在 `BoxWithConstraints` 外层加 `Modifier.height(IntrinsicSize.Min)`，因为 `BoxWithConstraints` 是 `SubcomposeLayout`，运行时会直接抛异常崩溃。
  3. 使用高透 `crystalClear = true`（对应 Apple HIG 2026 Clear Liquid Glass）覆盖在明亮图片/界面上方时，前景白字/图标对比度骤降。
- **正确做法**：
  1. `pointerInput` 控件必须显式补齐 `semantics`（滑块用 `progressBarRangeInfo` + `setProgress`，导航/分段器用 `selectableGroup` + `Role.Tab` + `selected` + `onClick` 动作），且离屏采样层统一挂 `Modifier.clearAndSetSemantics {}`。
  2. 避免在 `BoxWithConstraints` 外套 `IntrinsicSize`；自适应高度改为基于 `LocalDensity.current.fontScale` 动态计算 `maxOf(baseHeight, ...)`。
  3. 仅在富视觉媒体背景上开启 `crystalClear = true`，亮底场景传入 `clearDimmingAlpha = 0.35f` 叠加暗色压暗层；文字密集弹窗/导航一律使用默认 Regular 玻璃；普通内容层使用 `AppleSectionCard`。
