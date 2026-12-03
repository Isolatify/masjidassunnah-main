package com.masjidassunnah.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AppColorScheme = lightColorScheme(
    primary = Brand.Green,
    onPrimary = Color.White,
    primaryContainer = Brand.Mist,
    onPrimaryContainer = Brand.GreenDeep,
    secondary = Brand.GreenDeep,
    onSecondary = Color.White,
    background = Brand.Surface,
    onBackground = Brand.Ink,
    surface = Brand.Surface,
    onSurface = Brand.Ink,
    surfaceVariant = Brand.Slab,
    onSurfaceVariant = Brand.InkSoft,
    outline = Brand.Line,
    outlineVariant = Brand.Line,
    error = Brand.GreenDeep,
    onError = Color.White,
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = AppFonts.Outfit,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFonts.Outfit,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = AppFonts.Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 27.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.5).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AppFonts.Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AppFonts.Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.6.sp,
    ),
)

/**
 * The app's single theme. White surfaces with green accents — a light-only
 * palette on purpose, so the masjid's brand reads the same on every device.
 */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
    ) {
        // The website's type system: Outfit everywhere, Inter for labels.
        WithSiteTypography(content = content)
    }
}
