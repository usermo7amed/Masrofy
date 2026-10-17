package com.masrofy.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.masrofy.app.R

/**
 * Cairo — bundled locally under res/font (OFL license, see /licenses/Cairo-OFL.txt).
 * Chosen for full Arabic-script coverage plus a warm, rounded terminal shape that
 * reads as friendly and modern rather than a generic system sans, matching the
 * Material 3 Expressive direction. Bundled as static weights rather than fetched
 * through Google Play Services downloadable fonts, so text renders identically
 * offline and on first launch — consistent with Masrofy's local-first design.
 */
val CairoFamily = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold),
)

@Suppress("DEPRECATION")
private val CairoPlatformStyle = PlatformTextStyle(
    includeFontPadding = false,
)

private val CairoLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

/**
 * Adaptive Typography tuned for Cairo & bilingual (Arabic / English) layouts.
 *
 * 1. letterSpacing = 0.sp: Critical for Arabic cursive script to prevent broken ligatures.
 * 2. lineBreak = LineBreak.Heading: Prevents orphan words wrapping onto new lines in titles.
 * 3. lineBreak = LineBreak.Paragraph: Balanced paragraph breaks.
 * 4. Tuned line heights: Cairo's vertical bounds are larger than Latin glyphs.
 *    Proportionate line heights (1.3x-1.4x) avoid vertical clipping of diacritics.
 * 5. Screen-proportional title sizes: Prevents screen headers and metric labels
 *    from awkwardly breaking onto 2-3 lines on standard mobile screens.
 */
val MasrofyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 54.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    displayMedium = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    displaySmall = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    headlineLarge = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    headlineMedium = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    headlineSmall = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    titleLarge = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    titleSmall = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    bodyLarge = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Paragraph,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Paragraph,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Paragraph,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    labelLarge = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    labelMedium = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
    labelSmall = TextStyle(
        fontFamily = CairoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Heading,
        platformStyle = CairoPlatformStyle,
        lineHeightStyle = CairoLineHeightStyle,
    ),
)
