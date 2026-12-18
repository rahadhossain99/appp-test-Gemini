package com.lumi.ai.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumi.ai.data.LumiPalette

object LumiRadii {
    val None = 0.dp
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val LargeIncreased = 20.dp
    val ExtraLarge = 28.dp
    val ExtraLargeIncreased = 32.dp
    val ExtraExtraLarge = 48.dp

    fun nested(outer: Dp, padding: Dp): Dp = (outer - padding).coerceAtLeast(0.dp)
}

val LumiShapes = Shapes(
    extraSmall = RoundedCornerShape(LumiRadii.ExtraSmall),
    small = RoundedCornerShape(LumiRadii.Small),
    medium = RoundedCornerShape(LumiRadii.Medium),
    large = RoundedCornerShape(LumiRadii.LargeIncreased),
    extraLarge = RoundedCornerShape(LumiRadii.ExtraLarge)
)

data class LumiExtendedColors(
    val palette: LumiPalette,
    val gradientStart: Color,
    val gradientEnd: Color,
    val highlight: Color,
    val navTint: Color,
    val codeSurface: Color,
    val codeOnSurface: Color
)

val LocalLumiColors = staticCompositionLocalOf {
    LumiExtendedColors(
        palette = LumiPalette.MATCHA,
        gradientStart = LumiPalette.MATCHA.primary,
        gradientEnd = LumiPalette.MATCHA.gradientEnd,
        highlight = LumiPalette.MATCHA.highlight,
        navTint = LumiPalette.MATCHA.navTint,
        codeSurface = Color(0xFF1E241E),
        codeOnSurface = Color(0xFFEAF2E7)
    )
}

private fun buildLightScheme(p: LumiPalette): ColorScheme = lightColorScheme(
    primary = p.primary,
    onPrimary = Color.White,
    primaryContainer = p.containerHigh,
    onPrimaryContainer = Color(0xFF132210),
    secondary = p.primary.copy(alpha = 0.85f),
    onSecondary = Color.White,
    secondaryContainer = p.navTint,
    onSecondaryContainer = Color(0xFF182218),
    tertiary = Color(0xFF1D4ED8),
    onTertiary = Color.White,
    tertiaryContainer = p.highlight,
    onTertiaryContainer = Color(0xFF201F14),
    background = p.surface,
    onBackground = Color(0xFF181C18),
    surface = p.surface,
    onSurface = Color(0xFF181C18),
    surfaceVariant = p.container,
    onSurfaceVariant = Color(0xFF475148),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = p.surface,
    surfaceContainer = p.container,
    surfaceContainerHigh = p.containerHigh,
    surfaceContainerHighest = p.navTint,
    outline = Color(0xFF7B857C),
    outlineVariant = Color(0xFFD6DDD6)
)

private fun buildDarkScheme(p: LumiPalette): ColorScheme = darkColorScheme(
    primary = p.gradientEnd,
    onPrimary = Color(0xFF11200E),
    primaryContainer = p.primary.copy(alpha = 0.35f),
    onPrimaryContainer = Color(0xFFF2F6F1),
    secondary = p.gradientEnd.copy(alpha = 0.85f),
    onSecondary = Color(0xFF11200E),
    secondaryContainer = Color(0xFF232B24),
    onSecondaryContainer = Color(0xFFE3EAE2),
    background = Color(0xFF101310),
    onBackground = Color(0xFFE8ECE7),
    surface = Color(0xFF101310),
    onSurface = Color(0xFFE8ECE7),
    surfaceVariant = Color(0xFF1C211C),
    onSurfaceVariant = Color(0xFFB5BEB5),
    surfaceContainerLowest = Color(0xFF0C0F0C),
    surfaceContainerLow = Color(0xFF161A16),
    surfaceContainer = Color(0xFF1C211C),
    surfaceContainerHigh = Color(0xFF232923),
    surfaceContainerHighest = Color(0xFF2B322B),
    outline = Color(0xFF838C83),
    outlineVariant = Color(0xFF333B33)
)

@Composable
fun LumiTheme(
    palette: LumiPalette,
    darkMode: Boolean,
    content: @Composable () -> Unit
) {
    val scheme = if (darkMode) buildDarkScheme(palette) else buildLightScheme(palette)
    val extended = LumiExtendedColors(
        palette = palette,
        gradientStart = palette.primary,
        gradientEnd = palette.gradientEnd,
        highlight = if (darkMode) palette.primary.copy(alpha = 0.25f) else palette.highlight,
        navTint = if (darkMode) Color(0xFF1F2520) else palette.navTint,
        codeSurface = if (darkMode) Color(0xFF181C18) else Color(0xFF1B201C),
        codeOnSurface = Color(0xFFEDF2EC)
    )

    CompositionLocalProvider(LocalLumiColors provides extended) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            motionScheme = MotionScheme.expressive(),
            shapes = LumiShapes,
            typography = LumiTypography,
            content = content
        )
    }
}
