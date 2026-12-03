package com.masjidassunnah.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.data.EventDisplay
import com.masjidassunnah.app.data.Sydney
import com.masjidassunnah.app.data.TimeFormat
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.state.Tab
import com.masjidassunnah.app.ui.components.EmptyStateView
import com.masjidassunnah.app.ui.components.entrance
import com.masjidassunnah.app.ui.components.NoticeBar
import com.masjidassunnah.app.ui.components.ScreenHeader
import com.masjidassunnah.app.ui.components.SectionLabel
import com.masjidassunnah.app.ui.theme.AppFonts
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Metrics
import com.masjidassunnah.app.util.Browser

/**
 * Home: greeting → next prayer → today's timetable → three nearest events →
 * donate → hadith of the day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AppViewModel, bottomPadding: Dp) {
    val context = LocalContext.current

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(title = "", showsLogo = true, textured = true)

            PullToRefreshBox(
                isRefreshing = viewModel.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Metrics.SectionGap),
                ) {
                    // The MIA-style hero: photo, deep scrim, glass facts strip.
                    Box(Modifier.entrance(0)) {
                        HomeHero(
                            greeting = viewModel.greeting,
                            blessing = blessing(viewModel),
                            jumuahLine = jumuahLine(viewModel),
                        )
                    }

                    // The gold ribbon marquee — today's programmes, scrolling by.
                    MarqueeRibbon(
                        items = viewModel.upcomingEvents.map { it.title },
                        onOpenEvents = { viewModel.tab = Tab.EVENTS },
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = Metrics.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(Metrics.SectionGap),
                    ) {
                        Box(Modifier.entrance(1)) {
                            viewModel.prayerNotice?.let { NoticeBar(text = it) }
                        }

                        // The countdown jumps to the full Prayer tab.
                        Box(
                            modifier = Modifier
                                .entrance(1)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { viewModel.tab = Tab.PRAYER }
                                .semantics {
                                    contentDescription = "Next prayer. Opens the Prayer tab."
                                },
                        ) {
                            NextPrayerCard(
                                state = viewModel.nextPrayer,
                                now = viewModel.now,
                            )
                        }

                        Box(Modifier.entrance(2)) {
                            TodayTimetable(
                                day = viewModel.today,
                                highlightKey = viewModel.nextPrayer?.highlightedKey,
                            )
                        }

                        Box(Modifier.entrance(3)) {
                            eventsSection(
                                viewModel = viewModel,
                                onOpenDetail = { viewModel.detail = it },
                                onRegister = { Browser.open(context, it) },
                            )
                        }

                        Box(Modifier.entrance(4)) {
                            DonateCard(onOpen = { Browser.open(context, it) })
                        }

                        Box(Modifier.entrance(5)) {
                            HadithCard(hadith = viewModel.hadith)
                        }

                        Spacer(Modifier.height(bottomPadding))
                    }
                }
            }
        }

        DetailOverlay(
            display = viewModel.detail,
            onClose = { viewModel.detail = null },
            onRegister = { Browser.open(context, it) },
            viewModel = viewModel,
        )
    }
}

// MARK: - Greeting

/** The next Jumu'ah khutbah time for the hero facts strip. */
private fun jumuahLine(viewModel: AppViewModel): String {
    val day = viewModel.days.firstOrNull { it.weekday == 5 && it.dateKey >= viewModel.todayKey }
        ?: viewModel.days.firstOrNull { it.weekday == 5 }
    val jumuah = day?.prayer("jumuah")
    return jumuah?.athan?.let { "Khutbah ${TimeFormat.string(it)}" } ?: "Khutbah every Friday"
}

private fun blessing(viewModel: AppViewModel): String =
    when (Sydney.minutesOfDay(viewModel.now) / 60) {
        in 0..11 -> "A peaceful morning to you."
        in 12..16 -> "A blessed afternoon to you."
        in 17..20 -> "A blessed evening to you."
        else -> "A restful night to you."
    }

// MARK: - Events

@Composable
private fun eventsSection(
    viewModel: AppViewModel,
    onOpenDetail: (EventDisplay) -> Unit,
    onRegister: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionLabel(text = "Upcoming events")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "VIEW ALL",
                    fontFamily = AppFonts.Inter,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    color = Brand.Green,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { viewModel.tab = Tab.EVENTS }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
                Icon(
                    imageVector = Lucide.ArrowRight,
                    contentDescription = null,
                    tint = Brand.Green,
                    modifier = Modifier.size(13.dp),
                )
            }
        }

        val notice = viewModel.eventsNotice
        if (notice != null) NoticeBar(text = notice)

        when {
            viewModel.events.isEmpty() && !viewModel.isRefreshing -> EmptyStateView(
                title = "No upcoming events",
                message = "New programmes will be announced soon. Follow our social media " +
                    "for the latest updates.",
                icon = Lucide.CalendarDays,
            )

            viewModel.upcomingEvents.isEmpty() -> EmptyStateView(
                title = "Nothing scheduled just now",
                message = "Check back soon — the community calendar is updated regularly.",
                icon = Lucide.CalendarDays,
            )

            else -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                viewModel.upcomingEvents.forEachIndexed { index, display ->
                    EventCard(
                        display = display,
                        entranceDelay = index * 0.09,
                        onOpenDetail = onOpenDetail,
                        onRegister = onRegister,
                    )
                }
            }
        }
    }
}
