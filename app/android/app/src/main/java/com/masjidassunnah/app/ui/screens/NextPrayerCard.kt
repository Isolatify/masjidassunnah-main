package com.masjidassunnah.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.data.Countdown
import com.masjidassunnah.app.data.TimeFormat
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.components.SectionLabel
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Motion
import java.time.Instant

/**
 * The hero of the Home and Prayer screens: the live countdown to the next prayer.
 *
 * Counts down to the athan, switches to a clearly labelled *Iqamah in* countdown
 * once the athan has passed, then rolls to the next prayer — tomorrow's Fajr
 * when the day is done.
 */
@Composable
fun NextPrayerCard(
    state: Countdown.State?,
    now: Instant,
    modifier: Modifier = Modifier,
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val appear by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = Motion.spring(),
        label = "nextPrayerAppear",
    )
    val lift by animateFloatAsState(
        targetValue = if (entered) 0f else 10f,
        animationSpec = Motion.spring(),
        label = "nextPrayerLift",
    )

    val isTomorrow = state?.isNextDay == true

    // `Card` paints its own surface, so the green belongs *in* it — layering
    // green behind a white card would hide every piece of white text.
    Card(
        modifier = modifier
            .alpha(appear)
            .offset(y = lift.dp),
        padding = 0.dp,
        background = Brand.Green,
        border = Color.White.copy(alpha = 0.10f),
    ) {
        Box(Modifier.fillMaxWidth()) {
            // Kept inside the card by the clip `Card` already applied.
            Calligraphy(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 60.dp, y = (-40).dp),
                tint = Color.White,
                opacity = 0.07f,
                spacing = 62f,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .semantics { contentDescription = summary(state, now) },
            ) {
                header(isTomorrow)
                Spacer(Modifier.height(18.dp))
                body(state, now)
                Spacer(Modifier.height(18.dp))
                if (state != null) footer(state)
            }
        }
    }
}

// MARK: - Pieces

@Composable
private fun header(isTomorrow: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionLabel(text = "Next prayer", color = Brand.OnGreenDim)
        Spacer(Modifier.width(12.dp))
        if (isTomorrow) {
            Text(
                text = "TOMORROW",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                color = Brand.OnGreen,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun body(state: Countdown.State?, now: Instant) {
    if (state == null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Timetable unavailable",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.OnGreen,
            )
            Text(
                text = "We'll show the next prayer as soon as the times load.",
                fontSize = 15.sp,
                color = Brand.OnGreenDim,
                lineHeight = 21.sp,
            )
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Rolls over with a slide when the countdown moves to a new prayer or
        // phase (athan → iqamah, next day's Fajr) instead of snapping.
        AnimatedContent(
            targetState = state.prayer.key to state.phase,
            transitionSpec = {
                if (initialState == targetState) {
                    fadeIn(Motion.easeOut(280)) togetherWith fadeOut(Motion.easeOut(280))
                } else {
                    (fadeIn(Motion.easeOut(340)) +
                        slideInVertically(initialOffsetY = { it / 3 })) togetherWith
                        (fadeOut(Motion.easeOut(340)) +
                            slideOutVertically(targetOffsetY = { -it / 3 }))
                }
            },
            label = "nextPrayerRoll",
        ) { key ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = state.prayer.name,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp,
                    color = Brand.OnGreen,
                )
                Text(
                    text = state.label.uppercase(),
                    fontFamily = AppFonts.Inter,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.8.sp,
                    color = Brand.OnGreenDim,
                )
                // The countdown itself — gold numerals, the website's display-board
                // style — and the one thing that ticks every second.
                Text(
                    text = Countdown.clockString(state.target, now),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = AppFonts.Inter,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    letterSpacing = 1.sp,
                    color = Brand.Gold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun footer(state: Countdown.State) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TimeColumn(
            label = "Athan",
            value = TimeFormat.string(state.prayer.athan),
            modifier = Modifier.weight(1f),
        )
        Box(
            Modifier
                .width(1.dp)
                .height(34.dp)
                .background(Color.White.copy(alpha = 0.22f)),
        )
        TimeColumn(
            label = "Iqamah",
            value = TimeFormat.string(state.prayer.iqamah),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TimeColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.semantics { contentDescription = "$label $value" },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = AppFonts.Inter,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.2.sp,
            color = Brand.OnGreenDim,
        )
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = AppFonts.Inter,
            style = TextStyle(fontFeatureSettings = "tnum"),
            color = Brand.OnGreen,
        )
    }
}

private fun summary(state: Countdown.State?, now: Instant): String {
    if (state == null) return "Next prayer unavailable"
    val countdown = Countdown.durationString(state.target, now)
    return "${state.prayer.name}, ${state.label}, $countdown remaining. " +
        "Athan ${TimeFormat.string(state.prayer.athan)}, " +
        "iqamah ${TimeFormat.string(state.prayer.iqamah)}."
}
