package com.masjidassunnah.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.data.DayEntry
import com.masjidassunnah.app.data.Sydney
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.EmptyStateView
import com.masjidassunnah.app.ui.components.entrance
import com.masjidassunnah.app.ui.components.NoticeBar
import com.masjidassunnah.app.ui.components.ScreenHeader
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.LocalReduceMotion
import com.masjidassunnah.app.ui.theme.Metrics
import com.masjidassunnah.app.ui.theme.Motion

/**
 * Prayer: the live countdown, then one day's timetable behind left / right
 * day arrows that show the Gregorian and Hijri dates.
 *
 * Timetable data arrives in weekly batches, so approaching either edge of the
 * loaded range quietly fetches the next week — the arrows keep working
 * without ever showing a dead end.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(viewModel: AppViewModel, bottomPadding: Dp) {
    val reduce = LocalReduceMotion.current
    val density = LocalDensity.current

    var selectedKey by remember { mutableStateOf(Sydney.todayKey) }
    var anchorKey by remember { mutableStateOf(Sydney.todayKey) }

    val todayKey = Sydney.key(viewModel.now)

    // Midnight rollover: only people who were looking at today follow the
    // change; anyone who picked another day keeps the day they chose.
    LaunchedEffect(todayKey) {
        if (todayKey == anchorKey) return@LaunchedEffect
        val wasViewingToday = selectedKey == anchorKey
        anchorKey = todayKey
        if (wasViewingToday && todayKey > selectedKey) {
            selectedKey = todayKey
        }
    }

    LaunchedEffect(selectedKey) { viewModel.prefetchWeekIfNeeded(selectedKey) }

    val selectedDay = viewModel.days.firstOrNull { it.dateKey == selectedKey }
    val isViewingToday = selectedKey == todayKey
    val canGoPrevious = Sydney.keyOffset(selectedKey, -1)?.let { key ->
        viewModel.days.any { it.dateKey == key }
    } == true
    val canGoNext = Sydney.keyOffset(selectedKey, 1)?.let { key ->
        viewModel.days.any { it.dateKey == key }
    } == true

    val slidePx = with(density) {
        if (reduce) 0 else 26.dp.roundToPx()
    }

    fun go(to: String) {
        if (to == selectedKey) return
        if (viewModel.days.none { it.dateKey == to }) return
        selectedKey = to
    }

    fun go(delta: Int) {
        val newKey = Sydney.keyOffset(selectedKey, delta) ?: return
        go(to = newKey)
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Prayer")

        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Metrics.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Metrics.SectionGap),
            ) {
                Spacer(Modifier.height(22.dp))

                Box(Modifier.entrance(0)) {
                    NextPrayerCard(state = viewModel.nextPrayer, now = viewModel.now)
                }

                Box(Modifier.entrance(1)) {
                    viewModel.prayerNotice?.let { NoticeBar(text = it) }
                }

                if (viewModel.days.isEmpty() && !viewModel.isRefreshing) {
                    EmptyStateView(
                        title = "Prayer times unavailable",
                        message = "We couldn't load the timetable. Check your connection " +
                            "and try again.",
                        icon = Lucide.WifiOff,
                        actionTitle = "Try again",
                        onAction = { viewModel.refresh() },
                    )
                } else {
                    dayNavigator(
                        selectedKey = selectedKey,
                        selectedDayGregorian = gregorianLine(selectedDay, selectedKey),
                        selectedDayHijri = selectedDay?.hijriLine,
                        isViewingToday = isViewingToday,
                        canGoPrevious = canGoPrevious,
                        canGoNext = canGoNext,
                        slidePx = slidePx,
                        onPrevious = { go(-1) },
                        onNext = { go(1) },
                        onBackToToday = { go(to = todayKey) },
                    )

                    AnimatedContent(
                        targetState = selectedKey,
                        transitionSpec = {
                            // Date keys sort in calendar order, so comparing them
                            // tells the slide which way the new day should arrive.
                            val forward = targetState > initialState
                            val from = if (forward) slidePx else -slidePx
                            val to = if (forward) -slidePx else slidePx
                            (fadeIn(Motion.easeOut(340)) +
                                slideInHorizontally(initialOffsetX = { from })) togetherWith
                                (fadeOut(Motion.easeOut(340)) +
                                    slideOutHorizontally(targetOffsetX = { to }))
                        },
                        label = "timetableTransition",
                    ) { key ->
                        val day = viewModel.days.firstOrNull { it.dateKey == key }
                        TodayTimetable(
                            day = day,
                            highlightKey = if (key == todayKey) {
                                viewModel.nextPrayer?.highlightedKey
                            } else {
                                null
                            },
                            title = if (key == todayKey) "Today's timetable" else "Timetable",
                        )
                    }
                }

                Spacer(Modifier.height(bottomPadding))
            }
        }
    }
}

// MARK: - Day navigator

@Composable
private fun dayNavigator(
    selectedKey: String,
    selectedDayGregorian: String,
    selectedDayHijri: String?,
    isViewingToday: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    slidePx: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToToday: () -> Unit,
) {
    Card(padding = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DayArrow(
                label = "Previous day",
                enabled = canGoPrevious,
                onClick = onPrevious,
            ) { tint ->
                Icon(
                    imageVector = Lucide.ChevronLeft,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }

            AnimatedContent(
                targetState = selectedKey,
                transitionSpec = {
                    val forward = targetState > initialState
                    val from = if (forward) slidePx else -slidePx
                    val to = if (forward) -slidePx else slidePx
                    (fadeIn(Motion.easeOut(340)) +
                        slideInHorizontally(initialOffsetX = { from })) togetherWith
                        (fadeOut(Motion.easeOut(340)) +
                            slideOutHorizontally(targetOffsetX = { to }))
                },
                label = "dayLabelTransition",
                modifier = Modifier.weight(1f),
            ) { key ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = selectedDayGregorian,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Brand.Ink,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                    if (selectedDayHijri != null) {
                        Text(
                            text = selectedDayHijri,
                            fontSize = 14.sp,
                            color = Brand.InkSoft,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                    if (isViewingToday) {
                        Text(
                            text = "TODAY",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.3.sp,
                            color = Color.White,
                            modifier = Modifier
                                .background(Brand.Green, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    } else {
                        Text(
                            text = "Back to today",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Brand.Green,
                            modifier = Modifier
                                .border(1.dp, Brand.Green.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .clickable { onBackToToday() }
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            DayArrow(label = "Next day", enabled = canGoNext, onClick = onNext) { tint ->
                Icon(
                    imageVector = Lucide.ChevronRight,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun DayArrow(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable (Color) -> Unit,
) {
    val tint = if (enabled) Brand.Green else Brand.Muted.copy(alpha = 0.45f)
    val background = if (enabled) Brand.Mist else Brand.Slab
    val description = if (enabled) label else "$label. No more days loaded yet"

    Box(
        modifier = Modifier
            .size(42.dp)
            .background(background, CircleShape)
            .semantics { contentDescription = description }
            .then(if (enabled) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        content(tint)
    }
}

// MARK: - Dates

private fun gregorianLine(day: DayEntry?, key: String): String {
    day?.let { return it.gregorianLine }
    val date = Sydney.parseDay(key) ?: return ""
    return "${Sydney.weekdayName(date)}, ${Sydney.ordinal(date.dayOfMonth)} " +
        "${Sydney.monthName(date)} ${date.year}"
}
