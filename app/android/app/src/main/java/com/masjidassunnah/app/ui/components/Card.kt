package com.masjidassunnah.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Metrics
import com.masjidassunnah.app.ui.theme.softShadow

/**
 * The one card surface used across the app: `surface` white-green, `radius.md`
 * (16dp), `elevation.sm`. One declaration of elevation — no border under a
 * shadow.
 *
 * [border] is overridden only where the card itself is coloured (the green
 * countdown card), so a coloured card paints its own surface instead of sitting
 * on top of a white one.
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    padding: Dp = Metrics.Lg,
    background: Color = Brand.Slab,
    radius: Dp = Metrics.CardRadius,
    border: Color = Color.Transparent,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape)
            .clip(shape)
            .background(background)
            .border(width = 1.dp, color = border, shape = shape)
            .padding(padding),
        content = content,
    )
}
