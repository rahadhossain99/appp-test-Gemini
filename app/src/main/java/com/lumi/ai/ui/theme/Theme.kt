package com.lumi.ai.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.lumi.ai.data.LumiPalette

// 5 Sunlit Pastel-Tonal Light & paired Dark palettes (ZERO brown/coffee tones)

private val MatchaLight = lightColorScheme(
    primary = Color(0xFF3E6A1C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC5F09A),
    onPrimaryContainer = Color(0xFF102003),
    secondary = Color(0xFF55624A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9E7C9),
    onSecondaryContainer = Color(0xFF141E0C),
    tertiary = Color(0xFF2E6A67),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB3ECE9),
    onTertiaryContainer = Color(0xFF00201E),
    background = Color(0xFFF6FBF0),
    onBackground = Color(0xFF181D15),
    surface = Color(0xFFF6FBF0),
    onSurface = Color(0xFF181D15),
    surfaceVariant = Color(0xFFE0E8D7),
    onSurfaceVariant = Color(0xFF43493E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F6E9),
    surfaceContainer = Color(0xFFE9F0E1),
    surfaceContainerHigh = Color(0xFFE3EAD9),
    surfaceContainerHighest = Color(0xFFDCE4D2),
    outline = Color(0xFF737A6C),
    outlineVariant = Color(0xFFC3CBBB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val MatchaDark = darkColorScheme(
    primary = Color(0xFFA9D380),
    onPrimary = Color(0xFF1A3700),
    primaryContainer = Color(0xFF2A5006),
    onPrimaryContainer = Color(0xFFC5F09A),
    secondary = Color(0xFFBDCBAD),
    onSecondary = Color(0xFF283420),
    secondaryContainer = Color(0xFF3E4A34),
    onSecondaryContainer = Color(0xFFD9E7C9),
    tertiary = Color(0xFF97D0CD),
    onTertiary = Color(0xFF003735),
    tertiaryContainer = Color(0xFF11504D),
    onTertiaryContainer = Color(0xFFB3ECE9),
    background = Color(0xFF10150D),
    onBackground = Color(0xFFE1E5DA),
    surface = Color(0xFF10150D),
    onSurface = Color(0xFFE1E5DA),
    surfaceVariant = Color(0xFF43493E),
    onSurfaceVariant = Color(0xFFC3CBBB),
    surfaceContainerLowest = Color(0xFF0B0F08),
    surfaceContainerLow = Color(0xFF181D15),
    surfaceContainer = Color(0xFF1C2218),
    surfaceContainerHigh = Color(0xFF262C22),
    surfaceContainerHighest = Color(0xFF31382C),
    outline = Color(0xFF8D9485),
    outlineVariant = Color(0xFF43493E)
)

private val SolarAmberLight = lightColorScheme(
    primary = Color(0xFF7D5800),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE08D),
    onPrimaryContainer = Color(0xFF261900),
    secondary = Color(0xFF675E40),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEEE2BC),
    onSecondaryContainer = Color(0xFF211B05),
    tertiary = Color(0xFF3C675A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBFECDD),
    onTertiaryContainer = Color(0xFF002119),
    background = Color(0xFFFFFBF2),
    onBackground = Color(0xFF1E1C16),
    surface = Color(0xFFFFFBF2),
    onSurface = Color(0xFF1E1C16),
    surfaceVariant = Color(0xFFEEE4CC),
    onSurfaceVariant = Color(0xFF4B4739),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF5E7),
    surfaceContainer = Color(0xFFF5EEDE),
    surfaceContainerHigh = Color(0xFFEEE7D5),
    surfaceContainerHighest = Color(0xFFE8E0CB),
    outline = Color(0xFF7C7768),
    outlineVariant = Color(0xFFCEC7B4)
)

private val SolarAmberDark = darkColorScheme(
    primary = Color(0xFFF6C244),
    onPrimary = Color(0xFF412D00),
    primaryContainer = Color(0xFF5D4200),
    onPrimaryContainer = Color(0xFFFFE08D),
    secondary = Color(0xFFD2C6A1),
    onSecondary = Color(0xFF373016),
    secondaryContainer = Color(0xFF4E462B),
    onSecondaryContainer = Color(0xFFEEE2BC),
    tertiary = Color(0xFFA3D0C1),
    onTertiary = Color(0xFF0A372D),
    tertiaryContainer = Color(0xFF244F43),
    onTertiaryContainer = Color(0xFFBFECDD),
    background = Color(0xFF15130E),
    onBackground = Color(0xFFE8E2D6),
    surface = Color(0xFF15130E),
    onSurface = Color(0xFFE8E2D6),
    surfaceVariant = Color(0xFF4B4739),
    onSurfaceVariant = Color(0xFFCEC7B4),
    surfaceContainerLowest = Color(0xFF100E09),
    surfaceContainerLow = Color(0xFF1D1B15),
    surfaceContainer = Color(0xFF211F19),
    surfaceContainerHigh = Color(0xFF2C2923),
    surfaceContainerHighest = Color(0xFF37342D),
    outline = Color(0xFF97907F),
    outlineVariant = Color(0xFF4B4739)
)

private val RoyalIndigoLight = lightColorScheme(
    primary = Color(0xFF3E52B8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF001453),
    secondary = Color(0xFF575D7A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE1FF),
    onSecondaryContainer = Color(0xFF141B33),
    tertiary = Color(0xFF6B4E8A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEFDBFF),
    onTertiaryContainer = Color(0xFF250B42),
    background = Color(0xFFF9F9FF),
    onBackground = Color(0xFF1A1B22),
    surface = Color(0xFFF9F9FF),
    onSurface = Color(0xFF1A1B22),
    surfaceVariant = Color(0xFFE2E4F1),
    onSurfaceVariant = Color(0xFF454652),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FC),
    surfaceContainer = Color(0xFFECEDF7),
    surfaceContainerHigh = Color(0xFFE6E7F2),
    surfaceContainerHighest = Color(0xFFE0E2EC),
    outline = Color(0xFF757684),
    outlineVariant = Color(0xFFC5C6D4)
)

private val RoyalIndigoDark = darkColorScheme(
    primary = Color(0xFFB7C4FF),
    onPrimary = Color(0xFF002387),
    primaryContainer = Color(0xFF22379E),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFC0C5E6),
    onSecondary = Color(0xFF293049),
    secondaryContainer = Color(0xFF3F4661),
    onSecondaryContainer = Color(0xFFDCE1FF),
    tertiary = Color(0xFFD7B7FA),
    onTertiary = Color(0xFF3B1E58),
    tertiaryContainer = Color(0xFF533670),
    onTertiaryContainer = Color(0xFFEFDBFF),
    background = Color(0xFF11131A),
    onBackground = Color(0xFFE2E2EC),
    surface = Color(0xFF11131A),
    onSurface = Color(0xFFE2E2EC),
    surfaceVariant = Color(0xFF454652),
    onSurfaceVariant = Color(0xFFC5C6D4),
    surfaceContainerLowest = Color(0xFF0C0E14),
    surfaceContainerLow = Color(0xFF191B23),
    surfaceContainer = Color(0xFF1D1F28),
    surfaceContainerHigh = Color(0xFF282A33),
    surfaceContainerHighest = Color(0xFF33353E),
    outline = Color(0xFF8F909E),
    outlineVariant = Color(0xFF454652)
)

private val DeepTealLight = lightColorScheme(
    primary = Color(0xFF006A6A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9CF1F0),
    onPrimaryContainer = Color(0xFF002020),
    secondary = Color(0xFF4A6363),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF43617E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDE5FF),
    onTertiaryContainer = Color(0xFF001D33),
    background = Color(0xFFF4FBFB),
    onBackground = Color(0xFF161D1D),
    surface = Color(0xFFF4FBFB),
    onSurface = Color(0xFF161D1D),
    surfaceVariant = Color(0xFFDBE6E5),
    onSurfaceVariant = Color(0xFF3F4949),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF6F6),
    surfaceContainer = Color(0xFFE8F1F0),
    surfaceContainerHigh = Color(0xFFE2ECEB),
    surfaceContainerHighest = Color(0xFFDCE6E5),
    outline = Color(0xFF6F7979),
    outlineVariant = Color(0xFFBEC9C8)
)

private val DeepTealDark = darkColorScheme(
    primary = Color(0xFF80D5D4),
    onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF004F4F),
    onPrimaryContainer = Color(0xFF9CF1F0),
    secondary = Color(0xFFB0CCCB),
    onSecondary = Color(0xFF1B3534),
    secondaryContainer = Color(0xFF324B4B),
    onSecondaryContainer = Color(0xFFCCE8E7),
    tertiary = Color(0xFFABC9EA),
    onTertiary = Color(0xFF11324D),
    tertiaryContainer = Color(0xFF2B4965),
    onTertiaryContainer = Color(0xFFCDE5FF),
    background = Color(0xFF0E1515),
    onBackground = Color(0xFFDDE4E3),
    surface = Color(0xFF0E1515),
    onSurface = Color(0xFFDDE4E3),
    surfaceVariant = Color(0xFF3F4949),
    onSurfaceVariant = Color(0xFFBEC9C8),
    surfaceContainerLowest = Color(0xFF090F0F),
    surfaceContainerLow = Color(0xFF161D1D),
    surfaceContainer = Color(0xFF1A2121),
    surfaceContainerHigh = Color(0xFF252B2B),
    surfaceContainerHighest = Color(0xFF303636),
    outline = Color(0xFF899392),
    outlineVariant = Color(0xFF3F4949)
)

private val CoralLight = lightColorScheme(
    primary = Color(0xFFB33849),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9DC),
    onPrimaryContainer = Color(0xFF400010),
    secondary = Color(0xFF74565A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9DC),
    onSecondaryContainer = Color(0xFF2B1518),
    tertiary = Color(0xFF4F5D8E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDDE1FF),
    onTertiaryContainer = Color(0xFF091A47),
    background = Color(0xFFFFF8F8),
    onBackground = Color(0xFF211A1B),
    surface = Color(0xFFFFF8F8),
    onSurface = Color(0xFF211A1B),
    surfaceVariant = Color(0xFFF3DDDF),
    onSurfaceVariant = Color(0xFF514345),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF1F2),
    surfaceContainer = Color(0xFFF7EBEC),
    surfaceContainerHigh = Color(0xFFF1E5E6),
    surfaceContainerHighest = Color(0xFFEBDFE0),
    outline = Color(0xFF837375),
    outlineVariant = Color(0xFFD6C2C4)
)

private val CoralDark = darkColorScheme(
    primary = Color(0xFFFFB2BB),
    onPrimary = Color(0xFF66041D),
    primaryContainer = Color(0xFF8F1F33),
    onPrimaryContainer = Color(0xFFFFD9DC),
    secondary = Color(0xFFE3BEC1),
    onSecondary = Color(0xFF42292D),
    secondaryContainer = Color(0xFF5A3F43),
    onSecondaryContainer = Color(0xFFFFD9DC),
    tertiary = Color(0xFFB7C4FA),
    onTertiary = Color(0xFF202E5C),
    tertiaryContainer = Color(0xFF374574),
    onTertiaryContainer = Color(0xFFDDE1FF),
    background = Color(0xFF181213),
    onBackground = Color(0xFFECDFE0),
    surface = Color(0xFF181213),
    onSurface = Color(0xFFECDFE0),
    surfaceVariant = Color(0xFF514345),
    onSurfaceVariant = Color(0xFFD6C2C4),
    surfaceContainerLowest = Color(0xFF120C0D),
    surfaceContainerLow = Color(0xFF211A1B),
    surfaceContainer = Color(0xFF251E1F),
    surfaceContainerHigh = Color(0xFF302829),
    surfaceContainerHighest = Color(0xFF3B3334),
    outline = Color(0xFF9F8C8F),
    outlineVariant = Color(0xFF514345)
)

private val LumiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun colorSchemeFor(palette: LumiPalette, darkTheme: Boolean): ColorScheme = when (palette) {
    LumiPalette.MATCHA -> if (darkTheme) MatchaDark else MatchaLight
    LumiPalette.SOLAR_AMBER -> if (darkTheme) SolarAmberDark else SolarAmberLight
    LumiPalette.ROYAL_INDIGO -> if (darkTheme) RoyalIndigoDark else RoyalIndigoLight
    LumiPalette.DEEP_TEAL -> if (darkTheme) DeepTealDark else DeepTealLight
    LumiPalette.CORAL -> if (darkTheme) CoralDark else CoralLight
}

@Composable
fun LumiTheme(
    palette: LumiPalette = LumiPalette.MATCHA,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = colorSchemeFor(palette, darkTheme)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = LumiTypography,
        shapes = LumiShapes,
        content = content
    )
}
