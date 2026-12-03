package com.masjidassunnah.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.data.DayEntry
import com.masjidassunnah.app.data.Prayer
import com.masjidassunnah.app.data.TimeFormat
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.SectionLabel
import com.masjidassunnah.app.ui.components.SkeletonBlock
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand

/**
 * Today's timetable: Gregorian and Hijri dates, then each prayer's athan and
 * iqamah, with the current or next row highlighted. On Fridays the Dhuhr row
 * arrives already relabelled *Jumuah*.
 */
@Composable
fun TodayTimetable(
    day: DayEntry?,
    highlightKey: String?,
    modifier: Modifier = Modifier,
    title: String = "Today's timetable",
) {
    Card(modifier = modifier, padding = 0.dp) {
        dateBlock(day, title)
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brand.Line),
        )
        columnHeader()

        if (day != null) {
            day.prayers.forEachIndexed { index, prayer ->
                row(prayer, isHighlighted = prayer.key == highlightKey)
                if (index < day.prayers.count() - 1) {
                    Box(
                        Modifier
                            .padding(start = 20.dp)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Brand.Line),
                    )
                }
            }
        } else {
            skeletonRows()
        }
    }
}

// MARK: - Dates

@Composable
private fun dateBlock(day: DayEntry?, title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SectionLabel(text = title)
        if (day != null) {
            Text(
                text = day.gregorianLine,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.Ink,
            )
            Text(
                text = day.hijriLine,
                fontSize = 15.sp,
                color = Brand.InkSoft,
            )
        } else {
            SkeletonBlock(width = 190.dp, height = 16.dp)
            SkeletonBlock(width = 150.dp, height = 14.dp)
        }
    }
}

// MARK: - Column header

@Composable
private fun columnHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brand.Slab.copy(alpha = 0.7f))
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .semantics { contentDescription = "Prayer, athan and iqamah times" },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "PRAYER",
            modifier = Modifier.weight(1f),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = Brand.Muted,
        )
        Text(
            text = "ATHAN",
            modifier = Modifier.width(74.dp),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = Brand.Muted,
            textAlign = TextAlign.End,
        )
        Text(
            text = "IQAMAH",
            modifier = Modifier.width(74.dp),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = Brand.Muted,
            textAlign = TextAlign.End,
        )
    }
}

// MARK: - Row

@Composable
private fun row(prayer: Prayer, isHighlighted: Boolean) {
    val label = buildString {
        append(prayer.name)
        if (prayer.athan != null) append(", athan ${TimeFormat.string(prayer.athan)}")
        if (prayer.hasIqamah) append(", iqamah ${TimeFormat.string(prayer.iqamah)}")
        if (isHighlighted) append(", current or next")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHighlighted) Brand.Mist else Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .semantics { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isHighlighted) {
                Box(
                    Modifier
                        .size(7.dp)
                        .background(Brand.Green, CircleShape),
                )
            }
            Text(
                text = prayer.name,
                fontSize = 16.sp,
                fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isHighlighted) Brand.Green else Brand.Ink,
                maxLines = 1,
                softWrap = false,
            )
            // The website's table carries the Arabic name quietly beside each row.
            // It owns the remaining width and stays on one line at every screen
            // width and font scale — Dhuhr and Jumu'ah included.
            Text(
                text = prayer.arabic,
                modifier = Modifier
                    .weight(1f, fill = true)
                    .padding(start = 4.dp),
                fontSize = 11.sp,
                color = if (isHighlighted) Brand.Green.copy(alpha = 0.85f) else Brand.Muted,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = TimeFormat.string(prayer.athan),
            modifier = Modifier.width(74.dp),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = AppFonts.Inter,
            color = if (isHighlighted) Brand.Ink else Brand.InkSoft,
            textAlign = TextAlign.End,
        )

        Text(
            text = TimeFormat.string(prayer.iqamah),
            modifier = Modifier.width(74.dp),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = AppFonts.Inter,
            color = when {
                !prayer.hasIqamah -> Brand.Muted
                isHighlighted -> Brand.Ink
                else -> Brand.InkSoft
            },
            textAlign = TextAlign.End,
        )
    }
}

// MARK: - Loading

@Composable
private fun skeletonRows() {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SkeletonBlock(width = 74.dp, height = 15.dp)
                Spacer(Modifier.weight(1f))
                SkeletonBlock(width = 58.dp, height = 13.dp)
                SkeletonBlock(width = 58.dp, height = 13.dp)
            }
        }
    }
}
