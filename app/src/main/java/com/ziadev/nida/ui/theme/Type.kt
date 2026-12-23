package com.ziadev.nida.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.ziadev.nida.R

/**
 * Cairo static typeface family bundled in res/font/ (SIL OFL 1.1).
 * Every standard weight maps directly to its authentic static .ttf file —
 * zero synthetic bolding or fallback weight interpolation.
 */
val CairoFontFamily = FontFamily(
    Font(R.font.cairo_extralight, FontWeight.ExtraLight),
    Font(R.font.cairo_light, FontWeight.Light),
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold),
    Font(R.font.cairo_extrabold, FontWeight.ExtraBold),
    Font(R.font.cairo_black, FontWeight.Black)
)

private val NoPad = PlatformTextStyle(includeFontPadding = false)
private val Trim = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
private val TrimBoth = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)

/**
 * Calibrated Material 3 typography scale tuned specifically for Cairo's Arabic metrics:
 * - Zero letter-spacing (0.sp) everywhere to preserve Arabic cursive joining.
 * - PlatformTextStyle(includeFontPadding = false) + LineHeightStyle for tight vertical rhythm.
 * - Tabular numerals ("tnum") on hero countdowns to eliminate horizontal jitter across ticks.
 */
val NidaTypography = Typography(
    // Countdown numerals inside the 12-sided cookie hero
    displayLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 54.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = NoPad,
        lineHeightStyle = TrimBoth
    ),
    displayMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    displaySmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Screen hero headings (الأذان، مواقيت الشهر، خطوات الترحيب)
    headlineLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Next prayer name inside the cookie hero (e.g. الظهر)
    headlineMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Sheet & dialog headings
    headlineSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Top bar titles
    titleLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Row titles, cards, prominent options
    titleMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Section headers (الصلاة الجاية، مواقيت اليوم)
    titleSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Prayer rows and primary body copy
    bodyLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Standard secondary body copy
    bodyMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Footnotes, notices, helper text
    bodySmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Buttons & bottom action bar
    labelLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Captions, date labels, badges
    labelMedium = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    ),
    // Micro-labels inside the hero ("باقي · ساعة : دقيقة", "عدّى ٦٢٪")
    labelSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        platformStyle = NoPad,
        lineHeightStyle = Trim
    )
)
