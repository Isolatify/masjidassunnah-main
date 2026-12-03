package com.masjidassunnah.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Metrics

/**
 * Friendly inline notice for offline / error states. Never a full-screen error
 * when there is cached data to show behind it.
 */
@Composable
fun NoticeBar(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Lucide.WifiOff,
) {
    val shape = RoundedCornerShape(Metrics.TileRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brand.Gold.copy(alpha = 0.10f))
            .border(1.dp, Brand.Gold.copy(alpha = 0.28f), shape)
            .padding(12.dp)
            .semantics { contentDescription = text },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            // The icon carries meaning: muted gold is 2.6:1 on the tint,
            // primary-strong is 18:1.
            tint = Brand.GreenDeep,
            modifier = Modifier.padding(top = 1.dp).size(16.dp),
        )
        Text(
            text = text,
            fontSize = 13.sp,
            color = Brand.InkSoft,
            lineHeight = 19.sp,
        )
    }
}

/** Friendly, dashed-outline placeholder for an empty list. */
@Composable
fun EmptyStateView(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Lucide.CalendarDays,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(Metrics.CardRadius)
    val dash = LocalDensity.current
    val dashEffect = PathEffect.dashPathEffect(
        intervals = with(dash) { floatArrayOf(6.dp.toPx(), 5.dp.toPx()) },
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brand.Surface)
            .drawBehind {
                val outline = shape.createOutline(size, layoutDirection, this)
                drawOutline(
                    outline = outline,
                    color = Brand.Line,
                    style = Stroke(width = 1.dp.toPx(), pathEffect = dashEffect),
                )
            }
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .semantics { contentDescription = "$title. $message" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .background(Brand.Mist, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Brand.Green,
                modifier = Modifier.size(30.dp),
            )
        }

        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = Brand.Ink,
            textAlign = TextAlign.Center,
        )

        Text(
            text = message,
            fontSize = 15.sp,
            color = Brand.InkSoft,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )

        if (actionTitle != null && onAction != null) {
            Spacer(Modifier.size(4.dp))
            SecondaryButton(text = actionTitle, onClick = onAction, compact = true)
        }
    }
}
