package com.lumi.ai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Bengali-safe Material 3 Expressive Typography.
 * - Uses system SansSerif fallback (resolves Noto Sans Bengali on Android; zero Hind Siliguri).
 * - Uses 1.35x line-height on headings and 1.6x line-height on body text.
 * - Applies tabular numerals ("tnum") for timestamps and counters.
 */
private val LumiSansFamily = FontFamily.SansSerif
private val LumiMonoFamily = FontFamily.Monospace

private fun TextStyle.tabularNums(): TextStyle =
    copy(fontFeatureSettings = "tnum")

val LumiTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 43.sp,
        letterSpacing = (-0.3).sp
    ).tabularNums(),
    headlineMedium = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.2).sp
    ).tabularNums(),
    headlineSmall = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ).tabularNums(),
    titleLarge = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 27.sp
    ).tabularNums(),
    titleMedium = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ).tabularNums(),
    titleSmall = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ).tabularNums(),
    bodyLarge = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ).tabularNums(),
    bodyMedium = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 23.sp
    ).tabularNums(),
    bodySmall = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 20.sp
    ).tabularNums(),
    labelLarge = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ).tabularNums(),
    labelMedium = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ).tabularNums(),
    labelSmall = TextStyle(
        fontFamily = LumiSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ).tabularNums()
)

val LumiCodeTextStyle = TextStyle(
    fontFamily = LumiMonoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 20.sp
)
