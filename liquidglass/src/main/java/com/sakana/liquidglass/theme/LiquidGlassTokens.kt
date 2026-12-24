package com.sakana.liquidglass.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Unified 8dp macro / 4dp micro spacing scale (v2.0 spec).
 *
 * - `space025 (2.dp)` is strictly reserved for hairline strokes, optical icon alignment,
 *   and compact badge offsets.
 * - `space100 (8.dp)` is the base unit and minimum separation between adjacent touch targets.
 * - `space600 (48.dp)` is the Android minimum touch target reference.
 */
@Immutable
data class LiquidGlassSpacing(
    val space0: Dp = 0.dp,
    val space025: Dp = 2.dp,
    val space050: Dp = 4.dp,
    val space100: Dp = 8.dp,
    val space150: Dp = 12.dp,
    val space200: Dp = 16.dp,
    val space300: Dp = 24.dp,
    val space400: Dp = 32.dp,
    val space500: Dp = 40.dp,
    val space600: Dp = 48.dp,
    val space800: Dp = 64.dp,
) {
    /** Android minimum interactive touch target size (48dp). */
    val minTouchTarget: Dp get() = space600

    /** Minimum separation between adjacent interactive touch targets (8dp). */
    val minTouchTargetSpacing: Dp get() = space100

    /** Standard semantic icon sizing ladder. */
    val iconSm: Dp get() = space200
    val iconMd: Dp get() = 20.dp
    val iconLg: Dp get() = space300
}

/**
 * Unified corner radius ladder aligned to the 4dp/8dp grid.
 */
@Immutable
data class LiquidGlassRadii(
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 28.dp,
)

/**
 * Semantic typography scale aligned with Apple HIG 2025-12 Dynamic Type specifications
 * (Default vs Emphasized weights) and Android `sp` baseline.
 *
 * Hard floor: `11.sp` (`caption2`). Never use `< 11.sp` or fractional `.sp` literals.
 */
@Immutable
data class LiquidGlassTypography(
    val largeTitle: TextStyle = TextStyle(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.35.sp,
    ),
    val largeTitleEmphasized: TextStyle = TextStyle(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.35.sp,
    ),
    val title1: TextStyle = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.38.sp,
    ),
    val title1Emphasized: TextStyle = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.38.sp,
    ),
    val title2: TextStyle = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.26).sp,
    ),
    val title2Emphasized: TextStyle = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.26).sp,
    ),
    val title3: TextStyle = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.45).sp,
    ),
    val title3Emphasized: TextStyle = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.45).sp,
    ),
    val headline: TextStyle = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.31).sp,
    ),
    val body: TextStyle = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.31).sp,
    ),
    val bodyEmphasized: TextStyle = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.31).sp,
    ),
    val callout: TextStyle = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.23).sp,
    ),
    val calloutEmphasized: TextStyle = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.23).sp,
    ),
    val subhead: TextStyle = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.15).sp,
    ),
    val subheadEmphasized: TextStyle = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.15).sp,
    ),
    val footnote: TextStyle = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.08).sp,
    ),
    val footnoteEmphasized: TextStyle = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.08).sp,
    ),
    val caption1: TextStyle = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    val caption1Emphasized: TextStyle = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    val caption2: TextStyle = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.06.sp,
    ),
    val caption2Emphasized: TextStyle = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.06.sp,
    ),
    val monoBody: TextStyle = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = FontFamily.Monospace,
    ),
)

/**
 * Accessibility degradation toggles aligned with Apple HIG 2026 (`materials.json`):
 * - [reduceTransparency]: replaces live AGSL refraction/blur layers with opaque solid surfaces.
 * - [highContrast]: boosts text, border, and accent contrast to exceed WCAG AA thresholds.
 */
@Immutable
data class LiquidGlassAccessibilityConfig(
    val reduceTransparency: Boolean = false,
    val highContrast: Boolean = false,
)

/**
 * Unified 5-tier responsive breakpoints reconciling Material Design 3 Window Size Classes
 * and Ant Design v6 wide-screen caps.
 */
enum class LiquidGlassWindowSizeClass {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge,
}

/**
 * Responsive layout metrics computed from [LiquidGlassWindowSizeClass].
 */
@Immutable
data class LiquidGlassLayoutMetrics(
    val sizeClass: LiquidGlassWindowSizeClass,
    val columns: Int,
    val subGridColumns: Int,
    val maxBoxesPerRow: Int,
    val recommendedPanes: Int,
    val margin: Dp,
    val gutter: Dp,
    val dialogMaxWidth: Dp,
    val navBarMaxWidth: Dp,
    val maxContentWidth: Dp,
)

fun resolveLiquidGlassLayoutMetrics(widthDp: Dp): LiquidGlassLayoutMetrics {
    val w = widthDp.value
    return when {
        w < 600f -> LiquidGlassLayoutMetrics(
            sizeClass = LiquidGlassWindowSizeClass.Compact,
            columns = 4,
            subGridColumns = 4,
            maxBoxesPerRow = 1,
            recommendedPanes = 1,
            margin = 16.dp,
            gutter = 16.dp,
            dialogMaxWidth = 392.dp,
            navBarMaxWidth = 440.dp,
            maxContentWidth = 600.dp,
        )
        w < 840f -> LiquidGlassLayoutMetrics(
            sizeClass = LiquidGlassWindowSizeClass.Medium,
            columns = 8,
            subGridColumns = 12,
            maxBoxesPerRow = 2,
            recommendedPanes = 1,
            margin = 24.dp,
            gutter = 16.dp,
            dialogMaxWidth = 480.dp,
            navBarMaxWidth = 440.dp,
            maxContentWidth = 840.dp,
        )
        w < 1200f -> LiquidGlassLayoutMetrics(
            sizeClass = LiquidGlassWindowSizeClass.Expanded,
            columns = 12,
            subGridColumns = 24,
            maxBoxesPerRow = 4,
            recommendedPanes = 2,
            margin = 24.dp,
            gutter = 24.dp,
            dialogMaxWidth = 560.dp,
            navBarMaxWidth = 440.dp,
            maxContentWidth = 1200.dp,
        )
        w < 1600f -> LiquidGlassLayoutMetrics(
            sizeClass = LiquidGlassWindowSizeClass.Large,
            columns = 12,
            subGridColumns = 24,
            maxBoxesPerRow = 4,
            recommendedPanes = 2,
            margin = 32.dp,
            gutter = 24.dp,
            dialogMaxWidth = 560.dp,
            navBarMaxWidth = 440.dp,
            maxContentWidth = 1200.dp,
        )
        else -> LiquidGlassLayoutMetrics(
            sizeClass = LiquidGlassWindowSizeClass.ExtraLarge,
            columns = 12,
            subGridColumns = 24,
            maxBoxesPerRow = 4,
            recommendedPanes = 3,
            margin = 32.dp,
            gutter = 24.dp,
            dialogMaxWidth = 560.dp,
            navBarMaxWidth = 440.dp,
            maxContentWidth = 1440.dp,
        )
    }
}

@Composable
fun rememberLiquidGlassLayoutMetrics(): LiquidGlassLayoutMetrics {
    val widthDp = LocalConfiguration.current.screenWidthDp.dp
    return resolveLiquidGlassLayoutMetrics(widthDp)
}

val LocalLiquidGlassSpacing = staticCompositionLocalOf { LiquidGlassSpacing() }
val LocalLiquidGlassTypography = staticCompositionLocalOf { LiquidGlassTypography() }
val LocalLiquidGlassRadii = staticCompositionLocalOf { LiquidGlassRadii() }
val LocalLiquidGlassAccessibility = staticCompositionLocalOf { LiquidGlassAccessibilityConfig() }
val LocalLiquidGlassLayoutMetrics = staticCompositionLocalOf { resolveLiquidGlassLayoutMetrics(390.dp) }
