package com.masjidassunnah.app.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.masjidassunnah.app.R

/**
 * The website's type system, carried over: **Outfit** leads headings and body
 * copy, **Inter** handles labels, eyebrows and everything tabular (timetable
 * numbers, the countdown clock).
 *
 * Outfit is installed as the app-wide default by [WithSiteTypography], so no
 * composable needs to ask for it — only labels opt into Inter deliberately.
 */
object AppFonts {
    val Outfit = FontFamily(
        Font(R.font.outfit_300, FontWeight.Light),
        Font(R.font.outfit_400, FontWeight.Normal),
        Font(R.font.outfit_500, FontWeight.Medium),
        Font(R.font.outfit_600, FontWeight.SemiBold),
        Font(R.font.outfit_700, FontWeight.SemiBold),
    )

    val Inter = FontFamily(
        Font(R.font.inter_400, FontWeight.Normal),
        Font(R.font.inter_500, FontWeight.Medium),
        Font(R.font.inter_600, FontWeight.SemiBold),
        Font(R.font.inter_700, FontWeight.SemiBold),
    )
}

/**
 * Makes Outfit the default face for every `Text` in [content] — exactly how
 * the website sets `--font-body` at the root and never repeats it.
 */
@Composable
fun WithSiteTypography(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        // The reduce-motion switch (system OR app preference) reaches every
        // entrance, press and skeleton that reads this local.
        LocalReduceMotion provides Motion.reduce,
        LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = AppFonts.Outfit),
        content = content,
    )
}
