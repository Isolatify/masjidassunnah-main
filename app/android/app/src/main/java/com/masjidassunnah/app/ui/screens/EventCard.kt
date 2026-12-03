package com.masjidassunnah.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.data.Badge
import com.masjidassunnah.app.data.EventDisplay
import com.masjidassunnah.app.ui.components.PrimaryButton
import com.masjidassunnah.app.ui.components.SecondaryButton
import com.masjidassunnah.app.ui.components.SkeletonBlock
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.LocalReduceMotion
import com.masjidassunnah.app.ui.theme.Motion
import com.masjidassunnah.app.ui.theme.softShadow
import kotlinx.coroutines.delay

private val CardShape = RoundedCornerShape(16.dp)

/**
 * A pixel-faithful native port of the website's event card: same image height,
 * same badge treatment, same two-line clamp, same meta rows, same button pair.
 *
 * Behaviour differs from the site in exactly one deliberate way: **View
 * Details** opens a native in-app detail screen rather than the website, so
 * that the only thing ever to leave the app is a **Register** tap.
 */
@Composable
fun EventCard(
    display: EventDisplay,
    onOpenDetail: (EventDisplay) -> Unit,
    onRegister: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Staggered entrance delay, matching the website's `(i % 3) * 90ms` rhythm. */
    entranceDelay: Double = 0.0,
) {
    val reduce = LocalReduceMotion.current
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!reduce && entranceDelay > 0) delay((entranceDelay * 1000).toLong())
        entered = true
    }

    val appear by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = Motion.spring(dampingRatio = 0.85f, stiffness = 300f),
        label = "eventCardAppear",
    )
    val lift by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (entered) 0f else 14f,
        animationSpec = Motion.spring(dampingRatio = 0.85f, stiffness = 300f),
        label = "eventCardLift",
    )

    Column(
        modifier = modifier
            .alpha(appear)
            .offset(y = lift.dp)
            .softShadow(CardShape)
            .clip(CardShape)
            .background(Brand.Surface)
            .border(1.dp, Brand.Line, CardShape),
    ) {
        imageSection(display, onOpenDetail)
        contentSection(display, onOpenDetail, onRegister)
    }
}

// MARK: - Image + badge

@Composable
private fun imageSection(display: EventDisplay, onOpenDetail: (EventDisplay) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(208.dp)
            .clickable { onOpenDetail(display) }
            .semantics { contentDescription = display.title },
    ) {
        val url = display.imageUrl
        if (url.isNullOrBlank()) {
            Placeholder(Modifier.fillMaxSize())
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            ) {
                when (painter.state) {
                    is AsyncImagePainter.State.Loading -> SkeletonBlock(height = 208.dp, radius = 0.dp)
                    is AsyncImagePainter.State.Error -> Placeholder(Modifier.fillMaxSize())
                    else -> androidx.compose.foundation.Image(
                        painter = painter,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }

        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 16.dp),
        ) { AudienceBadge(display.badge) }

        if (display.isPast) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp, top = 16.dp),
            ) { EndedBadge() }
        }
    }
}

@Composable
private fun Placeholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Brand.Slab),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Lucide.CalendarDays,
            contentDescription = null,
            tint = Brand.Muted,
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
fun AudienceBadge(badge: Badge) {
    Text(
        text = badge.label.uppercase(),
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = AppFonts.Inter,
        letterSpacing = 2.4.sp,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .background(badgeBackground(badge.tone), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .semantics { contentDescription = "Audience: ${badge.label}" },
    )
}

@Composable
fun EndedBadge() {
    Text(
        text = "ENDED",
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = AppFonts.Inter,
        letterSpacing = 2.4.sp,
        color = Brand.GreenDeep,
        modifier = Modifier
            .background(Brand.Gold, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

fun badgeBackground(tone: Badge.Tone): Color = when (tone) {
    Badge.Tone.NEUTRAL -> Brand.GreenDeep.copy(alpha = 0.85f)
    Badge.Tone.BROTHERS -> Brand.Green
    Badge.Tone.SISTERS -> Brand.Green
    Badge.Tone.YOUTH -> Brand.Green
    Badge.Tone.CHILDREN -> Brand.Green
}

// MARK: - Content

@Composable
private fun contentSection(
    display: EventDisplay,
    onOpenDetail: (EventDisplay) -> Unit,
    onRegister: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        // The text half of the card taps through to the detail screen,
        // exactly like the website's whole-card link.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenDetail(display) },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = display.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.Ink,
                lineHeight = 27.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            val description = display.description
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    fontSize = 15.sp,
                    color = Brand.Muted,
                    lineHeight = 21.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MetaRow(icon = Lucide.CalendarDays, text = display.displayDate)
                val location = display.location
                if (!location.isNullOrBlank()) {
                    MetaRow(icon = Lucide.MapPin, text = location)
                }
                if (!display.isFree) {
                    val cost = display.event.cost
                    if (!cost.isNullOrBlank()) MetaRow(icon = Lucide.Banknote, text = cost)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryButton(
                text = if (display.isPast) "View recap" else "View Details",
                onClick = { onOpenDetail(display) },
                modifier = Modifier.weight(1f),
                trailing = {
                    Text(
                        text = "→",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                },
                contentDescription = "${if (display.isPast) "View recap" else "View details"} for ${display.title}",
            )

            val registerUrl = display.registrationURL
            if (!display.isPast && display.hasRegisterOption && !registerUrl.isNullOrBlank()) {
                SecondaryButton(
                    text = "Register",
                    onClick = { onRegister(registerUrl) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetaRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = text },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Brand.Green,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = text,
            fontSize = 13.sp,
            color = Brand.InkSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
