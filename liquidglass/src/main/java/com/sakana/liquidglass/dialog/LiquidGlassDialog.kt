package com.sakana.liquidglass.dialog

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.sakana.liquidglass.surface.LiquidGlassSurface
import com.sakana.liquidglass.theme.LiquidGlassTheme
import com.sakana.liquidglass.theme.LocalStableStatusBarTop
import kotlinx.coroutines.launch

/**
 * Centered iOS 26 Liquid Glass modal dialog overlay (distilled from AI-Timetable v1.5.1).
 *
 * Built-in stability safeguards:
 * - Always uses [RoundedCornerShape] (`CornerBasedShape`) for the outer [LiquidGlassSurface] so
 *   `backdrop.lens()` refraction never throws `UnsupportedOperationException`.
 * - Respects [LocalStableStatusBarTop], navigation bar, and IME insets without top-edge jitter.
 * - Supports both wrap-content height (`fixedHeight = false`) and safe-area clamped fixed height
 *   (`fixedHeight = true`), which prevents height collapse/jitter when hosting `HorizontalPager`
 *   or `LazyColumn` inside the dialog.
 */
@Composable
fun LiquidGlassDialog(
    visible: Boolean,
    backdrop: Backdrop?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = LiquidGlassTheme.layout.dialogMaxWidth,
    maxHeight: Dp? = null,
    fixedHeight: Boolean = false,
    minFixedHeight: Dp = 320.dp,
    cornerRadius: Dp = LiquidGlassTheme.radii.xxl,
    blurRadius: Dp = 18.dp,
    refractionHeight: Dp = 14.dp,
    refractionAmount: Dp = 22.dp,
    dismissOnOutsideTap: Boolean = true,
    dismissOnBackPress: Boolean = true,
    scrimAlpha: Float? = null,
    contentVeilColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(LiquidGlassTheme.spacing.space300),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LiquidGlassTheme.colors
    val spacing = LiquidGlassTheme.spacing
    val outerMargin = LiquidGlassTheme.layout.margin
    val resolvedScrimAlpha = scrimAlpha ?: if (colors.isDark) 0.58f else 0.34f
    val resolvedVeil = contentVeilColor ?: if (colors.isDark) Color(0xD916171C) else Color(0xEBFAFBFD)
    val dialogShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val requestedMaxHeight = maxHeight

    val liveStatusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val stableStatusTop = LocalStableStatusBarTop.current
    val safeTopInset = maxOf(liveStatusTop, stableStatusTop)
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottomInset = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val safeBottomInset = maxOf(navBottomInset, imeBottomInset)

    BackHandler(enabled = visible && dismissOnBackPress) {
        onDismissRequest()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180)),
        modifier = modifier.fillMaxSize(),
    ) {
        val outsideInteraction = remember { MutableInteractionSource() }
        val cardInteraction = remember { MutableInteractionSource() }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = resolvedScrimAlpha))
                .clickable(
                    interactionSource = outsideInteraction,
                    indication = null,
                    onClick = { if (dismissOnOutsideTap) onDismissRequest() },
                )
                .clearAndSetSemantics {}
                .padding(
                    top = safeTopInset + spacing.space200,
                    bottom = safeBottomInset + spacing.space200,
                    start = outerMargin,
                    end = outerMargin,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val availableHeight = (this.maxHeight - spacing.space150).coerceAtLeast(180.dp)
            val targetCap = maxHeightCap(availableHeight, maxHeightParam = requestedMaxHeight)
            val heightModifier = if (fixedHeight) {
                val clampedFixed = targetCap.coerceAtLeast(minOf(minFixedHeight, availableHeight))
                Modifier.height(clampedFixed)
            } else {
                Modifier.heightIn(max = targetCap)
            }

            LiquidGlassSurface(
                backdrop = backdrop,
                shape = dialogShape,
                blurRadius = blurRadius,
                refractionHeight = refractionHeight,
                refractionAmount = refractionAmount,
                strongTint = true,
                elevation = 24.dp,
                modifier = Modifier
                    .animateEnterExit(
                        enter = scaleIn(
                            initialScale = 0.93f,
                            animationSpec = spring(
                                dampingRatio = 0.84f,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        ),
                        exit = scaleOut(
                            targetScale = 0.95f,
                            animationSpec = tween(170),
                        ),
                    )
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .then(heightModifier)
                    .semantics { isTraversalGroup = true }
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (fixedHeight) Modifier.fillMaxSize() else Modifier)
                        .background(resolvedVeil)
                        .padding(contentPadding),
                    content = content,
                )
            }
        }
    }
}

private fun maxHeightCap(availableHeight: Dp, maxHeightParam: Dp?): Dp =
    if (maxHeightParam != null) {
        availableHeight.coerceAtMost(maxHeightParam)
    } else {
        availableHeight
    }

/**
 * Apple-style spring-animated pill/dot pager indicator.
 * Supports optional direct tap-to-page jumping and per-page active accent customization.
 */
@Composable
fun LiquidGlassPagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    onPageSelected: ((Int) -> Unit)? = null,
    activeColor: Color = LiquidGlassTheme.colors.accent,
    inactiveColor: Color = LiquidGlassTheme.colors.labelTertiary.copy(alpha = 0.35f),
    activeColorProvider: ((pageIndex: Int) -> Color)? = null,
    activeWidth: Dp = LiquidGlassTheme.spacing.space300,
    dotSize: Dp = LiquidGlassTheme.spacing.space100,
    dotSpacing: Dp = LiquidGlassTheme.spacing.space100,
) {
    val safeCount = pageCount.coerceAtLeast(1)
    val spacing = LiquidGlassTheme.spacing
    val isInteractive = onPageSelected != null
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            if (isInteractive) spacing.space0 else dotSpacing,
            Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(safeCount) { index ->
            val selected = currentPage == index
            val dotWidth by animateDpAsState(
                targetValue = if (selected) activeWidth else dotSize,
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "liquid_pager_dot_$index",
            )
            val resolvedColor = if (selected) {
                activeColorProvider?.invoke(index) ?: activeColor
            } else {
                inactiveColor
            }
            if (onPageSelected != null) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 28.dp, minHeight = spacing.minTouchTarget)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onPageSelected(index) },
                        )
                        .semantics {
                            this.selected = selected
                            contentDescription = "${index + 1} / $safeCount"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .height(dotSize)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(resolvedColor),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .height(dotSize)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(resolvedColor),
                )
            }
        }
    }
}

/**
 * Ready-to-use multi-page centered iOS 26 Liquid Glass onboarding / walkthrough / wizard dialog
 * combining [LiquidGlassDialog] (safe-area fixed height), [HorizontalPager], and
 * [LiquidGlassPagerIndicator].
 */
@Composable
fun LiquidGlassPagerDialog(
    visible: Boolean,
    backdrop: Backdrop?,
    pageCount: Int,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    resetToInitialPageOnShow: Boolean = true,
    maxWidth: Dp = LiquidGlassTheme.layout.dialogMaxWidth,
    preferredHeight: Dp = 588.dp,
    cornerRadius: Dp = LiquidGlassTheme.radii.xxl,
    dismissOnOutsideTap: Boolean = true,
    dismissOnBackPress: Boolean = true,
    pageVerticalScroll: Boolean = true,
    pageContentSpacing: Dp = LiquidGlassTheme.spacing.space150,
    showFooterDivider: Boolean = true,
    indicatorActiveColorProvider: ((pageIndex: Int) -> Color)? = null,
    header: (@Composable (currentPage: Int, pageCount: Int, onDismiss: () -> Unit) -> Unit)? = null,
    footer: (@Composable (currentPage: Int, pageCount: Int, goToPage: (Int) -> Unit, onDismiss: () -> Unit) -> Unit)? = null,
    pageContent: @Composable ColumnScope.(page: Int) -> Unit,
) {
    val safePageCount = pageCount.coerceAtLeast(1)
    val safeInitialPage = initialPage.coerceIn(0, safePageCount - 1)
    val colors = LiquidGlassTheme.colors
    val spacing = LiquidGlassTheme.spacing
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { safePageCount },
    )

    LaunchedEffect(visible, safeInitialPage, resetToInitialPageOnShow) {
        if (visible && resetToInitialPageOnShow) {
            pagerState.scrollToPage(safeInitialPage)
        }
    }

    val glassDivider = if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.07f)
    val goToPage: (Int) -> Unit = { target ->
        val clamped = target.coerceIn(0, safePageCount - 1)
        scope.launch { pagerState.animateScrollToPage(clamped) }
    }

    LiquidGlassDialog(
        visible = visible,
        backdrop = backdrop,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        maxWidth = maxWidth,
        maxHeight = preferredHeight,
        fixedHeight = true,
        cornerRadius = cornerRadius,
        dismissOnOutsideTap = dismissOnOutsideTap,
        dismissOnBackPress = dismissOnBackPress,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (header != null) {
                header(pagerState.currentPage, safePageCount, onDismissRequest)
                Spacer(Modifier.height(spacing.space150))
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { page ->
                val scrollModifier = if (pageVerticalScroll) {
                    Modifier.verticalScroll(rememberScrollState())
                } else {
                    Modifier
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(scrollModifier)
                        .padding(vertical = spacing.space050),
                    verticalArrangement = Arrangement.spacedBy(pageContentSpacing),
                ) {
                    pageContent(page)
                }
            }

            if (safePageCount > 1 || footer != null) {
                Spacer(Modifier.height(spacing.space150))
                if (showFooterDivider) {
                    HorizontalDivider(color = glassDivider, thickness = 0.6.dp)
                    Spacer(Modifier.height(spacing.space150))
                }
            }

            if (safePageCount > 1) {
                LiquidGlassPagerIndicator(
                    pageCount = safePageCount,
                    currentPage = pagerState.currentPage,
                    onPageSelected = goToPage,
                    activeColorProvider = indicatorActiveColorProvider,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (footer != null) {
                if (safePageCount > 1) {
                    Spacer(Modifier.height(spacing.space100))
                }
                footer(pagerState.currentPage, safePageCount, goToPage, onDismissRequest)
            }
        }
    }
}
