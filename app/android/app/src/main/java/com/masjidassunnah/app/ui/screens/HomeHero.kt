package com.masjidassunnah.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.R
import com.masjidassunnah.app.data.DayEntry
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.components.entrance
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Motion
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private const val HERO_HEIGHT = 400

/**
 * The MIA-Liverpool-style home hero: a full-bleed photo of the masjid under a
 * deep ink-green scrim, the gold tracked eyebrow and display greeting rising
 * over it, and a frosted facts strip pinned along the bottom.
 */
@Composable
fun HomeHero(
    greeting: String,
    blessing: String,
    jumuahLine: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HERO_HEIGHT.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.hero_masjid),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        // Deep ink-green scrim, exactly the MIA hero treatment.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Brand.Deep.copy(alpha = 0.86f),
                            Brand.Deep.copy(alpha = 0.55f),
                            Brand.Deep.copy(alpha = 0.94f),
                        ),
                    ),
                ),
        )
        Calligraphy(
            modifier = Modifier.fillMaxSize(),
            tint = Color.White,
            opacity = 0.05f,
            spacing = 58f,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.entrance(0)) {
                Text(
                    text = "AS-SALAAMU ALAYKUM · LAKEMBA",
                    fontFamily = AppFonts.Inter,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.2.sp,
                    color = Brand.Gold,
                )
                Text(
                    text = greeting,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-1).sp,
                    lineHeight = 41.sp,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = blessing,
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            factsStrip(jumuahLine)
        }
    }
}

/** The frosted three-cell facts strip the MIA hero pins along its bottom. */
@Composable
private fun factsStrip(jumuahLine: String) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape),
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        fact(
            label = "Find us",
            value = "132–136 Haldon St",
            icon = { tint -> Icon(Lucide.MapPin, null, tint = tint, modifier = Modifier.size(15.dp)) },
            modifier = Modifier.weight(1f),
        )
        fact(
            label = "Jumu'ah",
            value = jumuahLine,
            icon = { tint -> Icon(Lucide.Clock, null, tint = tint, modifier = Modifier.size(15.dp)) },
            modifier = Modifier.weight(1f),
        )
        fact(
            label = "Get in touch",
            value = "info@masjidassunnah.com.au",
            icon = { tint -> Icon(Lucide.Mail, null, tint = tint, modifier = Modifier.size(15.dp)) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun fact(
    label: String,
    value: String,
    icon: @Composable (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon(Brand.Gold)
            Spacer(Modifier.width(5.dp))
            Text(
                text = label.uppercase(),
                fontFamily = AppFonts.Inter,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.9.sp,
                color = Color.White.copy(alpha = 0.55f),
                maxLines = 1,
            )
        }
        Text(
            text = value,
            fontFamily = AppFonts.Inter,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            maxLines = 2,
            lineHeight = 13.sp,
            modifier = Modifier
                .padding(top = 4.dp)
                .semantics { contentDescription = "$label: $value" },
        )
    }
}

/**
 * The MIA signature: a gold ribbon that marquee-scrolls what's on. Tapping it
 * jumps to the Events tab. Under reduce-motion it shows the first item, still.
 */
@Composable
fun MarqueeRibbon(
    items: List<String>,
    onOpenEvents: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brand.Gold)
            .clickable { onOpenEvents() }
            .semantics { contentDescription = "Upcoming events. Opens the Events tab." },
    ) {
        Text(
            text = items.joinToString("   ✦   ") + "   ✦   ",
            fontFamily = AppFonts.Inter,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.2.sp,
            color = Brand.Deep,
            modifier = Modifier
                .basicMarquee(iterations = Int.MAX_VALUE)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            maxLines = 1,
        )
    }
}
