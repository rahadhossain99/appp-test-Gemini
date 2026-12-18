package com.lumi.ai.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.lumi.ai.data.LumiPalette

// ── Neutral Light Tokens (No brown/coffee tones) ──────────────────────────────
private val LightBg = Color(0xFFFAFBF8)
private val LightSurface = Color(0xFFFAFBF8)
private val LightSurfaceLow = Color(0xFFF3F6F1)
private val LightSurfaceCont = Color(0xFFECF0EA)
private val LightSurfaceHigh = Color(0xFFE5EAE2)
private val LightSurfaceHighest = Color(0xFFDDE3DA)
private val LightOnSurface = Color(0xFF171D1A)
private val LightOnSurfaceVar = Color(0xFF434E48)
private val LightOutline = Color(0xFF717D76)
private val LightOutlineVar = Color(0xFFC4CEC7)

// ── Neutral Dark Tokens ───────────────────────────────────────────────────────
private val DarkBg = Color(0xFF101412)
private val DarkSurface = Color(0xFF101412)
private val DarkSurfaceLow = Color(0xFF171C19)
private val DarkSurfaceCont = Color(0xFF1D231F)
private val DarkSurfaceHigh = Color(0xFF262D28)
private val DarkSurfaceHighest = Color(0xFF303833)
private val DarkOnSurface = Color(0xFFE3EAE4)
private val DarkOnSurfaceVar = Color(0xFFB5C0B8)
private val DarkOutline = Color(0xFF7E8A82)
private val DarkOutlineVar = Color(0xFF3E4842)

private fun buildLightScheme(palette: LumiPalette): ColorScheme = when (palette) {
    LumiPalette.MATCHA -> lightColorScheme(
        primary = Color(0xFF2E6B3E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD3EED7),
        onPrimaryContainer = Color(0xFF0A2E14),
        secondary = Color(0xFF4C6353),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCEE9D4),
        onSecondaryContainer = Color(0xFF0D2014),
        tertiary = Color(0xFF2F6570),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC5EBF3),
        onTertiaryContainer = Color(0xFF032026),
        background = LightBg,
        onBackground = LightOnSurface,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceHigh,
        onSurfaceVariant = LightOnSurfaceVar,
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = LightSurfaceLow,
        surfaceContainer = LightSurfaceCont,
        surfaceContainerHigh = LightSurfaceHigh,
        surfaceContainerHighest = LightSurfaceHighest,
        outline = LightOutline,
        outlineVariant = LightOutlineVar,
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF)
    )

    LumiPalette.SOLAR_AMBER -> lightColorScheme(
        primary = Color(0xFF9C5D00),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFE4B5),
        onPrimaryContainer = Color(0xFF331B00),
        secondary = Color(0xFF6A5E3E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFF3E4BA),
        onSecondaryContainer = Color(0xFF231B05),
        tertiary = Color(0xFF2B6B5F),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC5F0E5),
        onTertiaryContainer = Color(0xFF00211B),
        background = Color(0xFFFFFBF4),
        onBackground = Color(0xFF1E1B16),
        surface = Color(0xFFFFFBF4),
        onSurface = Color(0xFF1E1B16),
        surfaceVariant = Color(0xFFECE6DA),
        onSurfaceVariant = Color(0xFF4F483B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF9F4EA),
        surfaceContainer = Color(0xFFF3EDE1),
        surfaceContainerHigh = Color(0xFFECE6DA),
        surfaceContainerHighest = Color(0xFFE5DFD2),
        outline = Color(0xFF807767),
        outlineVariant = Color(0xFFD2CBBF),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF)
    )

    LumiPalette.ROYAL_INDIGO -> lightColorScheme(
        primary = Color(0xFF3E4EB8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDCE1FF),
        onPrimaryContainer = Color(0xFF081457),
        secondary = Color(0xFF565D78),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDBE1FF),
        onSecondaryContainer = Color(0xFF131932),
        tertiary = Color(0xFF6D4F8E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFEFDBFF),
        onTertiaryContainer = Color(0xFF270B46),
        background = Color(0xFFFAF9FF),
        onBackground = Color(0xFF1A1B24),
        surface = Color(0xFFFAF9FF),
        onSurface = Color(0xFF1A1B24),
        surfaceVariant = Color(0xFFE5E6F2),
        onSurfaceVariant = Color(0xFF47495A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F3FC),
        surfaceContainer = Color(0xFFECEDF8),
        surfaceContainerHigh = Color(0xFFE5E6F2),
        surfaceContainerHighest = Color(0xFFDDE0EE),
        outline = Color(0xFF76788A),
        outlineVariant = Color(0xFFC6C8D9),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF)
    )

    LumiPalette.DEEP_TEAL -> lightColorScheme(
        primary = Color(0xFF006A6A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFBFEFEF),
        onPrimaryContainer = Color(0xFF002020),
        secondary = Color(0xFF486464),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCCE8E8),
        onSecondaryContainer = Color(0xFF042020),
        tertiary = Color(0xFF3E5F82),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD1E5FF),
        onTertiaryContainer = Color(0xFF001C36),
        background = Color(0xFFF6FCFC),
        onBackground = Color(0xFF161D1D),
        surface = Color(0xFFF6FCFC),
        onSurface = Color(0xFF161D1D),
        surfaceVariant = Color(0xFFDFECEC),
        onSurfaceVariant = Color(0xFF3F4C4C),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEFF7F7),
        surfaceContainer = Color(0xFFE7F1F1),
        surfaceContainerHigh = Color(0xFFDFECEC),
        surfaceContainerHighest = Color(0xFFD7E5E5),
        outline = Color(0xFF6E7D7D),
        outlineVariant = Color(0xFFBFCFCF),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF)
    )

    LumiPalette.CORAL -> lightColorScheme(
        primary = Color(0xFFBA453B),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDAD4),
        onPrimaryContainer = Color(0xFF410502),
        secondary = Color(0xFF725753),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFEDBD5),
        onSecondaryContainer = Color(0xFF291613),
        tertiary = Color(0xFF49647A),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFCFE6FA),
        onTertiaryContainer = Color(0xFF051F33),
        background = Color(0xFFFFF8F7),
        onBackground = Color(0xFF211A19),
        surface = Color(0xFFFFF8F7),
        onSurface = Color(0xFF211A19),
        surfaceVariant = Color(0xFFF2E2DF),
        onSurfaceVariant = Color(0xFF534442),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFCF2F0),
        surfaceContainer = Color(0xFFF7E9E6),
        surfaceContainerHigh = Color(0xFFF2E2DF),
        surfaceContainerHighest = Color(0xFFEBDBD8),
        outline = Color(0xFF857370),
        outlineVariant = Color(0xFFD7C2BE),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF)
    )
}

private fun buildDarkScheme(palette: LumiPalette): ColorScheme = when (palette) {
    LumiPalette.MATCHA -> darkColorScheme(
        primary = Color(0xFF96D6A2),
        onPrimary = Color(0xFF003915),
        primaryContainer = Color(0xFF175229),
        onPrimaryContainer = Color(0xFFD3EED7),
        secondary = Color(0xFFB2CCB8),
        onSecondary = Color(0xFF1E3526),
        secondaryContainer = Color(0xFF354C3C),
        onSecondaryContainer = Color(0xFFCEE9D4),
        background = DarkBg,
        onBackground = DarkOnSurface,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceHigh,
        onSurfaceVariant = DarkOnSurfaceVar,
        surfaceContainerLowest = Color(0xFF0B0E0C),
        surfaceContainerLow = DarkSurfaceLow,
        surfaceContainer = DarkSurfaceCont,
        surfaceContainerHigh = DarkSurfaceHigh,
        surfaceContainerHighest = DarkSurfaceHighest,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVar
    )

    LumiPalette.SOLAR_AMBER -> darkColorScheme(
        primary = Color(0xFFFFBA5C),
        onPrimary = Color(0xFF4F2B00),
        primaryContainer = Color(0xFF754300),
        onPrimaryContainer = Color(0xFFFFE4B5),
        secondary = Color(0xFFD5C69D),
        onSecondary = Color(0xFF393014),
        secondaryContainer = Color(0xFF514628),
        onSecondaryContainer = Color(0xFFF3E4BA),
        background = Color(0xFF15130E),
        onBackground = Color(0xFFEBE4D8),
        surface = Color(0xFF15130E),
        onSurface = Color(0xFFEBE4D8),
        surfaceVariant = Color(0xFF2D281F),
        onSurfaceVariant = Color(0xFFC2B9A8),
        surfaceContainerLowest = Color(0xFF0F0D09),
        surfaceContainerLow = Color(0xFF1C1913),
        surfaceContainer = Color(0xFF231F18),
        surfaceContainerHigh = Color(0xFF2D281F),
        surfaceContainerHighest = Color(0xFF383228),
        outline = Color(0xFF8E8575),
        outlineVariant = Color(0xFF4A4336)
    )

    LumiPalette.ROYAL_INDIGO -> darkColorScheme(
        primary = Color(0xFFB7C4FF),
        onPrimary = Color(0xFF142478),
        primaryContainer = Color(0xFF293898),
        onPrimaryContainer = Color(0xFFDCE1FF),
        secondary = Color(0xFFC1C6DF),
        onSecondary = Color(0xFF292F47),
        secondaryContainer = Color(0xFF3F455E),
        onSecondaryContainer = Color(0xFFDBE1FF),
        background = Color(0xFF11131C),
        onBackground = Color(0xFFE4E6F2),
        surface = Color(0xFF11131C),
        onSurface = Color(0xFFE4E6F2),
        surfaceVariant = Color(0xFF262A38),
        onSurfaceVariant = Color(0xFFB7BBD0),
        surfaceContainerLowest = Color(0xFF0C0D15),
        surfaceContainerLow = Color(0xFF181A24),
        surfaceContainer = Color(0xFF1E212D),
        surfaceContainerHigh = Color(0xFF262A38),
        surfaceContainerHighest = Color(0xFF313545),
        outline = Color(0xFF808599),
        outlineVariant = Color(0xFF3F4457)
    )

    LumiPalette.DEEP_TEAL -> darkColorScheme(
        primary = Color(0xFF82D5D5),
        onPrimary = Color(0xFF003737),
        primaryContainer = Color(0xFF004F4F),
        onPrimaryContainer = Color(0xFFBFEFEF),
        secondary = Color(0xFFB0CCCC),
        onSecondary = Color(0xFF1B3535),
        secondaryContainer = Color(0xFF314B4B),
        onSecondaryContainer = Color(0xFFCCE8E8),
        background = Color(0xFF0E1414),
        onBackground = Color(0xFFDCE6E6),
        surface = Color(0xFF0E1414),
        onSurface = Color(0xFFDCE6E6),
        surfaceVariant = Color(0xFF232D2D),
        onSurfaceVariant = Color(0xFFB0BFBF),
        surfaceContainerLowest = Color(0xFF090F0F),
        surfaceContainerLow = Color(0xFF151C1C),
        surfaceContainer = Color(0xFF1B2323),
        surfaceContainerHigh = Color(0xFF232D2D),
        surfaceContainerHighest = Color(0xFF2D3838),
        outline = Color(0xFF7A8989),
        outlineVariant = Color(0xFF3B4848)
    )

    LumiPalette.CORAL -> darkColorScheme(
        primary = Color(0xFFFFB4A8),
        onPrimary = Color(0xFF64150E),
        primaryContainer = Color(0xFF932D24),
        onPrimaryContainer = Color(0xFFFFDAD4),
        secondary = Color(0xFFE3BEB8),
        onSecondary = Color(0xFF422A26),
        secondaryContainer = Color(0xFF5A3F3B),
        onSecondaryContainer = Color(0xFFFEDBD5),
        background = Color(0xFF181110),
        onBackground = Color(0xFFEDE0DD),
        surface = Color(0xFF181110),
        onSurface = Color(0xFFEDE0DD),
        surfaceVariant = Color(0xFF302523),
        onSurfaceVariant = Color(0xFFCBB8B4),
        surfaceContainerLowest = Color(0xFF120C0B),
        surfaceContainerLow = Color(0xFF201817),
        surfaceContainer = Color(0xFF271E1D),
        surfaceContainerHigh = Color(0xFF302523),
        surfaceContainerHighest = Color(0xFF3B2F2D),
        outline = Color(0xFF93817E),
        outlineVariant = Color(0xFF4F403E)
    )
}

@Composable
fun LumiTheme(
    palette: LumiPalette = LumiPalette.MATCHA,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) buildDarkScheme(palette) else buildLightScheme(palette)

    MaterialTheme(
        colorScheme = scheme,
        typography = LumiTypography,
        content = content
    )
}
