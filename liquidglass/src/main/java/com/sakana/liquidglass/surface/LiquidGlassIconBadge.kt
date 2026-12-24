package com.sakana.liquidglass.surface

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.sakana.liquidglass.motion.rememberApplePressScaleState
import com.sakana.liquidglass.shape.SquircleShape
import com.sakana.liquidglass.theme.LiquidGlassTheme

/**
 * Crisp iOS-style status dot or pill counter badge designed to sit cleanly outside clipped
 * circular/rounded Liquid Glass controls without getting clipped by the glass boundary.
 */
@Composable
fun LiquidGlassBadge(
    modifier: Modifier = Modifier,
    count: Int = 0,
    showDot: Boolean = false,
    containerColor: Color = LiquidGlassTheme.colors.secondaryAccent,
    contentColor: Color = LiquidGlassTheme.colors.onSecondaryAccent,
    ringColor: Color = LiquidGlassTheme.colors.background,
    dotSize: Dp = LiquidGlassTheme.spacing.space100,
    maxCount: Int = 99,
) {
    val showCounter = count > 0
    if (!showCounter && !showDot) return
    val spacing = LiquidGlassTheme.spacing
    val typography = LiquidGlassTheme.typography

    if (showCounter) {
        val label = if (count > maxCount) "$maxCount+" else count.toString()
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(1.5.dp, ringColor, CircleShape)
                .padding(horizontal = spacing.space050, vertical = spacing.space025),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = typography.caption2Emphasized,
                color = contentColor,
                maxLines = 1,
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(containerColor)
                .border(1.5.dp, ringColor, CircleShape),
        )
    }
}

/**
 * iOS 26-style Liquid Glass icon tile / app-badge component supporting two visual modes:
 * 1. **Real Backdrop Glass Mode** (`backdrop != null` and `containerBrush == null`): renders
 *    true AGSL lens refraction through [LiquidGlassSurface] (always using [RoundedCornerShape]
 *    for safe `CornerBasedShape` SDF refraction) with optional soft tinted glass wash.
 * 2. **Luminous Gradient / Tinted Glass Tile Mode** (`containerBrush != null` or `backdrop == null`):
 *    renders an Apple G2-continuous [SquircleShape] (or [RoundedCornerShape]) icon tile with
 *    layered diagonal glass caustic sheen, crisp specular rim, and optional spring press feedback.
 *
 * Also supports an unclipped top-end notification dot or counter badge ([showBadgeDot] / [badgeCount]).
 */
@Composable
fun LiquidGlassIconBadge(
    icon: ImageVector,
    contentDescription: String? = null,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = size * 0.48f,
    cornerRadius: Dp = size * 0.28f,
    tint: Color = LiquidGlassTheme.colors.accent,
    iconTint: Color? = null,
    containerBrush: Brush? = null,
    containerTintAlpha: Float = 0.14f,
    crystalClear: Boolean = false,
    clearDimmingAlpha: Float = 0f,
    useSquircleWhenStatic: Boolean = true,
    elevation: Dp = 8.dp,
    showBadgeDot: Boolean = false,
    badgeCount: Int = 0,
    badgeColor: Color = LiquidGlassTheme.colors.secondaryAccent,
    badgeContentColor: Color = LiquidGlassTheme.colors.onSecondaryAccent,
    onClick: (() -> Unit)? = null,
) {
    val colors = LiquidGlassTheme.colors
    val a11y = LiquidGlassTheme.accessibility
    val spacing = LiquidGlassTheme.spacing
    val hasBadge = badgeCount > 0 || showBadgeDot
    val useLiveGlass = backdrop != null && containerBrush == null && !a11y.reduceTransparency
    val resolvedIconTint = iconTint ?: if (containerBrush != null) Color.White else tint

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (useLiveGlass) {
            val glassShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
            LiquidGlassSurface(
                backdrop = backdrop,
                shape = glassShape,
                blurRadius = if (crystalClear) 3.dp else 5.dp,
                refractionHeight = if (crystalClear) 14.dp else 11.dp,
                refractionAmount = if (crystalClear) 24.dp else 18.dp,
                chromaticAberration = true,
                crystalClear = crystalClear,
                clearDimmingAlpha = clearDimmingAlpha,
                elevation = elevation,
                onClick = onClick,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (containerTintAlpha > 0.001f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(tint.copy(alpha = containerTintAlpha.coerceIn(0f, 1f))),
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = resolvedIconTint,
                    modifier = Modifier
                        .size(iconSize)
                        .align(Alignment.Center),
                )
            }
        } else {
            val tileShape = remember(cornerRadius, useSquircleWhenStatic) {
                if (useSquircleWhenStatic) SquircleShape(cornerRadius) else RoundedCornerShape(cornerRadius)
            }
            val interactionSource = if (onClick != null) remember { MutableInteractionSource() } else null
            val scaleState = interactionSource?.let { rememberApplePressScaleState(it, pressedScale = 0.945f) }
            val causticSheen = remember(colors.isDark, containerBrush != null) {
                Brush.linearGradient(
                    0.00f to Color.White.copy(alpha = if (containerBrush != null) 0.34f else if (colors.isDark) 0.12f else 0.32f),
                    0.42f to Color.Transparent,
                    0.78f to Color.Transparent,
                    1.00f to Color.Black.copy(alpha = if (containerBrush != null) 0.14f else if (colors.isDark) 0.18f else 0.05f),
                    start = Offset.Zero,
                    end = Offset.Infinite,
                )
            }
            val rimBrush = remember(colors.isDark, containerBrush != null) {
                if (containerBrush != null || colors.isDark) {
                    Brush.linearGradient(
                        0.00f to Color.White.copy(alpha = if (containerBrush != null) 0.42f else 0.22f),
                        0.45f to Color.White.copy(alpha = 0.08f),
                        1.00f to Color.White.copy(alpha = if (containerBrush != null) 0.18f else 0.12f),
                        start = Offset.Zero,
                        end = Offset.Infinite,
                    )
                } else {
                    Brush.linearGradient(
                        0.00f to Color.White.copy(alpha = 0.55f),
                        0.50f to tint.copy(alpha = 0.18f),
                        1.00f to Color.Black.copy(alpha = 0.12f),
                        start = Offset.Zero,
                        end = Offset.Infinite,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (scaleState != null) {
                            Modifier.graphicsLayer {
                                val s = scaleState.value
                                scaleX = s
                                scaleY = s
                            }
                        } else {
                            Modifier
                        }
                    )
                    .then(
                        if (elevation > 0.dp && containerBrush != null) {
                            Modifier.shadow(
                                elevation = elevation,
                                shape = tileShape,
                                ambientColor = tint.copy(alpha = 0.28f),
                                spotColor = tint.copy(alpha = 0.34f),
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(tileShape)
                    .then(
                        if (containerBrush != null) {
                            Modifier.background(containerBrush)
                        } else {
                            Modifier.background(
                                tint.copy(
                                    alpha = containerTintAlpha.coerceIn(0.05f, 1f)
                                        .let { if (colors.isDark) (it * 1.35f).coerceAtMost(0.45f) else it }
                                )
                            )
                        }
                    )
                    .background(causticSheen)
                    .border(
                        width = if (containerBrush != null) 0.85.dp else 0.75.dp,
                        brush = rimBrush,
                        shape = tileShape,
                    )
                    .then(
                        if (onClick != null && interactionSource != null) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = resolvedIconTint,
                    modifier = Modifier.size(iconSize),
                )
            }
        }

        if (hasBadge) {
            LiquidGlassBadge(
                count = badgeCount,
                showDot = showBadgeDot,
                containerColor = badgeColor,
                contentColor = badgeContentColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = spacing.space025, y = -spacing.space025),
            )
        }
    }
}
