package com.masjidassunnah.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand

/** The small, quiet, letter-spaced label that opens a section — Inter, like the site's `--font-label`. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    // Captions at 11sp need 4.5:1 — secondary `text-muted` is AA-large only,
    // so section labels take the darker secondary text.
    color: Color = Brand.InkSoft,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier.semantics { heading() },
        fontFamily = AppFonts.Inter,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.6.sp,
        color = color,
    )
}

/**
 * The website's `.eyebrow` — an uppercase label flanked by two hairline gold
 * rules. Used above section headings; on dark green panels the label itself
 * turns gold so it stays legible.
 */
@Composable
fun EyebrowLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Brand.Green,
    ruleColor: Color = Brand.Gold,
    /** Letter-spacing in points. The site uses `0.14em` (≈1.54pt at 11pt). */
    tracking: Float = 1.54f,
    showRules: Boolean = true,
) {
    Row(
        modifier = modifier.semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showRules) Rule(ruleColor)
        Text(
            text = text.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = tracking.sp,
            color = color,
        )
        if (showRules) Rule(ruleColor)
    }
}

@Composable
private fun Rule(color: Color) {
    Box(
        Modifier
            .width(26.dp)
            .height(1.dp)
            .background(color),
    )
}
