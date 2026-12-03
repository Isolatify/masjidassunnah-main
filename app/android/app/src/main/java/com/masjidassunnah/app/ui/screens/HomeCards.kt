package com.masjidassunnah.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import android.content.Intent
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.data.Hadith
import com.masjidassunnah.app.ui.components.ButtonStyle
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.components.PrimaryButton
import com.masjidassunnah.app.ui.components.SectionLabel
import com.masjidassunnah.app.ui.components.SkeletonBlock
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand

// MARK: - Donate

/** "Inspiring text + Pay button" — the Pay button opens the masjid's donation page. */
@Composable
fun DonateCard(onOpen: (String) -> Unit) {
    Card(padding = 0.dp, background = Brand.Cream) {
        Box(Modifier.fillMaxWidth()) {
            // The gold girih bleeds past the edges on purpose — kept inside by
            // the clip `Card` already applied.
            Calligraphy(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 54.dp, y = (-46).dp),
                tint = Brand.Gold,
                opacity = 0.16f,
                spacing = 64f,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionLabel(text = "Support the masjid")

                Text(
                    text = "Every contribution keeps our doors open and our classes running.",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Brand.Ink,
                    lineHeight = 26.sp,
                )

                Text(
                    text = "Masjid As-Sunnah is sustained entirely by the community. " +
                        "Your sadaqah funds the daily operations, educational programmes " +
                        "and welfare of everyone who walks through our doors.",
                    fontSize = 15.sp,
                    color = Brand.InkSoft,
                    lineHeight = 21.sp,
                    maxLines = 4,
                )

                PrimaryButton(
                    text = "Pay",
                    style = ButtonStyle.GOLD,
                    onClick = { onOpen(DONATE_URL) },
                    trailing = {
                        Text(
                            text = "↗",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    },
                    contentDescription = "Pay a donation to Masjid As-Sunnah",
                )
            }
        }
    }
}

private const val DONATE_URL = "https://masjidassunnah.vercel.app/donate"

// MARK: - Hadith of the day

/** `<Messenger> said:` / `<text>` / `<citation>` — one hadith per Sydney day. */
@Composable
fun HadithCard(hadith: Hadith?) {
    val context = LocalContext.current
    Card(background = Brand.Deep, border = Color.White.copy(alpha = 0.08f)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(Color.White.copy(alpha = 0.10f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Lucide.BookOpen,
                        contentDescription = null,
                        tint = Brand.Gold,
                        modifier = Modifier.size(15.dp),
                    )
                }
                SectionLabel(text = "Hadith of the day", color = Brand.Gold)
                Spacer(Modifier.weight(1f))
                if (hadith != null) {
                    // Share the day's hadith — the header's one live action.
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable {
                                val text = buildString {
                                    append("“"); append(hadith.text); append("”")
                                    append(" — "); append(hadith.attribution)
                                    append(" ("); append(hadith.citation); append(")")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(
                                    Intent.createChooser(intent, "Share hadith"),
                                )
                            }
                            .semantics { contentDescription = "Share this hadith" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Lucide.Share2,
                            contentDescription = null,
                            tint = Brand.Gold,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            if (hadith != null) {
                Text(
                    text = hadith.attribution,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    lineHeight = 22.sp,
                )
                Text(
                    text = hadith.text,
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.82f),
                    lineHeight = 23.sp,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .semantics { contentDescription = "Source: ${hadith.citation}" },
                ) {
                    Box(
                        Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(Brand.Gold.copy(alpha = 0.5f)),
                    )
                    Text(
                        text = hadith.citation,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Brand.Gold,
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    SkeletonBlock(width = 180.dp, height = 15.dp)
                    SkeletonBlock(height = 14.dp)
                    SkeletonBlock(height = 14.dp)
                    SkeletonBlock(width = 130.dp, height = 13.dp)
                }
            }
        }
    }
}
