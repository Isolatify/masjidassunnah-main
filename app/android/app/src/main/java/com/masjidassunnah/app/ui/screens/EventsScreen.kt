package com.masjidassunnah.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidassunnah.app.ui.icons.Lucide
import com.masjidassunnah.app.data.EventDisplay
import com.masjidassunnah.app.data.Sydney
import com.masjidassunnah.app.state.AppViewModel
import com.masjidassunnah.app.state.Tab
import com.masjidassunnah.app.ui.components.Card
import com.masjidassunnah.app.ui.components.EmptyStateView
import com.masjidassunnah.app.ui.components.EyebrowLabel
import com.masjidassunnah.app.ui.components.GhostOnGreenButton
import com.masjidassunnah.app.ui.components.Calligraphy
import com.masjidassunnah.app.ui.components.NoticeBar
import com.masjidassunnah.app.ui.components.ScreenHeader
import com.masjidassunnah.app.ui.components.SecondaryButton
import com.masjidassunnah.app.ui.components.SkeletonBlock
import com.masjidassunnah.app.ui.theme.Brand
import com.masjidassunnah.app.ui.theme.Metrics
import com.masjidassunnah.app.util.Browser
import java.time.LocalDate

/** The admin "home max": upcoming events are capped until expanded. */
private const val HOME_MAX = 7

/** One day of the calendar grid. */
private data class CalendarDay(
    val key: String,
    val day: Int,
    val events: List<EventDisplay>,
)

private enum class EventsTab(val label: String) {
    UPCOMING("Upcoming"),
    CALENDAR("Calendar"),
    PAST("Recently passed"),
}

private enum class EventsSort(val label: String) {
    SOONEST("Soonest first"),
    RECENT("Recently added"),
    AZ("Title A–Z"),
}

private val AudienceFilters = listOf("All", "Brothers", "Sisters", "Youth", "Children")

/**
 * Events: a native, pixel-faithful port of the website's Events page — the same
 * hero, heading, tabs, toolbar, calendar, card grid, empty states and closing
 * CTA, rendered natively rather than in a webview.
 *
 * One deliberate divergence: **View Details** opens the native detail overlay
 * instead of the website, so the only control that ever leaves the app is
 * **Register**.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventsScreen(viewModel: AppViewModel, bottomPadding: Dp) {
    val context = LocalContext.current

    var tab by remember { mutableStateOf(EventsTab.UPCOMING) }
    var sort by remember { mutableStateOf(EventsSort.SOONEST) }
    var search by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("All") }
    var calMonth by remember { mutableStateOf(startOfMonth(Sydney.todayKey)) }
    var selectedDay by remember { mutableStateOf(Sydney.todayKey) }
    var showAll by remember { mutableStateOf(false) }

    val homeMax = HOME_MAX

    // A new filter or tab always starts from the capped list again.
    LaunchedEffect(tab, audience, search) { showAll = false }
    LaunchedEffect(Unit) { viewModel.prefetchWeekIfNeeded(Sydney.todayKey) }

    val filtered = remember(viewModel.events, search, audience) {
        viewModel.events.filter { matches(it, search, audience) }
    }
    val upcoming = remember(filtered) { filtered.filter { !it.isPast } }
    val past = remember(filtered) { filtered.filter { it.isPast } }
    val listFor = if (tab == EventsTab.PAST) past else upcoming

    val allVisible = remember(filtered, sort, tab) {
        sortList(if (tab == EventsTab.PAST) past else upcoming, sort, tab == EventsTab.PAST)
    }
    val limit = if (tab == EventsTab.UPCOMING && !showAll) homeMax else Int.MAX_VALUE
    val visible = allVisible.take(limit)
    val capped = visible.size < allVisible.size

    val isSearching = search.trim().isNotEmpty() || audience != "All"

    /** Day key → the events active that day. Built once per filter change. */
    val eventsByDay = remember(filtered) {
        val map = HashMap<String, MutableList<EventDisplay>>()
        for (display in filtered) {
            for (key in display.occurrences) {
                map.getOrPut(key) { mutableListOf() }.add(display)
            }
        }
        map
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(title = Tab.EVENTS.title)

            PullToRefreshBox(
                isRefreshing = viewModel.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    hero()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Metrics.ScreenPadding)
                            .padding(top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(Metrics.SectionGap),
                    ) {
                        headingBlock(
                            tab = tab,
                            audience = audience,
                            loaded = viewModel.eventsLoaded,
                            upcomingCount = listFor.size,
                            visibleCount = visible.size,
                            totalCount = allVisible.size,
                            capped = capped,
                            pastCount = past.size,
                        )

                        tabRow(tab = tab, onSelect = { tab = it })

                        toolbar(
                            search = search,
                            onSearchChange = { search = it },
                            audience = audience,
                            onAudienceChange = { audience = it },
                            sort = sort,
                            onSortChange = { sort = it },
                            showSort = tab != EventsTab.CALENDAR,
                        )

                        viewModel.eventsNotice?.let { NoticeBar(text = it) }

                        when (tab) {
                            EventsTab.CALENDAR -> calendarSection(
                                calMonth = calMonth,
                                selectedDay = selectedDay,
                                filtered = filtered,
                                eventsByDay = eventsByDay,
                                onShiftMonth = { delta ->
                                    calMonth = calMonth.plusMonths(delta.toLong())
                                },
                                onToday = {
                                    calMonth = startOfMonth(Sydney.todayKey)
                                    selectedDay = Sydney.todayKey
                                },
                                onSelectDay = { selectedDay = it },
                                onOpenDetail = { viewModel.detail = it },
                            )

                            else -> gridSection(
                                loaded = viewModel.eventsLoaded,
                                visible = visible,
                                isSearching = isSearching,
                                tab = tab,
                                emptyMessage = emptyMessage(tab, isSearching),
                                onClearFilters = {
                                    search = ""
                                    audience = "All"
                                },
                                onOpenDetail = { viewModel.detail = it },
                                onRegister = { Browser.open(context, it) },
                            )
                        }

                        if (capped) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                SecondaryButton(
                                    text = "Show all ${allVisible.size} events",
                                    onClick = { showAll = true },
                                )
                            }
                        }

                        cta { viewModel.tab = Tab.PRAYER }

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

// MARK: - Hero

@Composable
private fun hero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 236.dp)
            .background(Brand.GreenDeep)
            .clipToBounds(),
    ) {
        Calligraphy(
            modifier = Modifier.matchParentSize(),
            tint = Color.White,
            opacity = 0.06f,
            spacing = 58f,
        )

        // Bottom glow, as on the site's masthead.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Brand.Green.copy(alpha = 0.55f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = Metrics.ScreenPadding)
                .padding(top = 24.dp, bottom = 32.dp),
        ) {
            Text(
                text = "EVENTS & PROGRAMMES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 3.5.sp,
                color = Brand.Gold,
            )

            Text(
                text = "What's on at Masjid As Sunnah.",
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-1).sp,
                lineHeight = 40.sp,
                color = Color.White,
                modifier = Modifier.padding(top = 12.dp),
            )

            Text(
                text = "From weekly classes and community gatherings to seasonal " +
                    "programmes — find what's happening, browse the calendar, and " +
                    "register your place.",
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

// MARK: - Heading

@Composable
private fun headingBlock(
    tab: EventsTab,
    audience: String,
    loaded: Boolean,
    upcomingCount: Int,
    visibleCount: Int,
    totalCount: Int,
    capped: Boolean,
    pastCount: Int,
) {
    val eyebrow = if (audience == "All") "All Programmes" else "$audience' Programmes"

    val heading = when (tab) {
        EventsTab.CALENDAR -> "What's on this month."
        EventsTab.PAST -> "Recently passed."
        EventsTab.UPCOMING ->
            if (audience == "All") "Upcoming & ongoing." else "For the ${audience.lowercase()}."
    }

    val subtitle = when {
        !loaded -> "Loading programmes…"
        tab == EventsTab.CALENDAR -> "Tap a day to see what's on."
        tab == EventsTab.PAST ->
            "$pastCount programme${if (pastCount == 1) "" else "s"} recently held."

        capped -> "Showing $visibleCount of $totalCount programmes."
        else -> "$upcomingCount programme${if (upcomingCount == 1) "" else "s"} listed."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$eyebrow. $heading. $subtitle" },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EyebrowLabel(text = eyebrow)

        Text(
            text = heading,
            fontSize = 33.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.8).sp,
            lineHeight = 40.sp,
            color = Brand.Ink,
        )

        Text(
            text = subtitle,
            fontSize = 15.sp,
            color = Brand.InkSoft,
        )
    }
}

// MARK: - Tabs

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun tabRow(tab: EventsTab, onSelect: (EventsTab) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        // Three equal-weight tabs sharing one row at any width — Upcoming,
        // Calendar and Recently passed never wrap to a second line.
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            for (item in EventsTab.entries) {
                TabButton(
                    label = item.label,
                    selected = tab == item,
                    onClick = { onSelect(item) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brand.Line),
        )
    }
}

@Composable
private fun TabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .semantics {
                contentDescription = label
                this.selected = selected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Brand.Green else Brand.Muted,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(2.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) Brand.Green else Color.Transparent),
        )
    }
}

// MARK: - Toolbar

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun toolbar(
    search: String,
    onSearchChange: (String) -> Unit,
    audience: String,
    onAudienceChange: (String) -> Unit,
    sort: EventsSort,
    onSortChange: (EventsSort) -> Unit,
    showSort: Boolean,
) {
    Card(padding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            searchField(value = search, onChange = onSearchChange)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (filter in AudienceFilters) {
                    AudiencePill(
                        label = filter,
                        selected = audience == filter,
                        onClick = { onAudienceChange(filter) },
                    )
                }
            }

            if (showSort) {
                sortMenu(sort = sort, onSortChange = onSortChange)
            }
        }
    }
}

@Composable
private fun searchField(value: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Brand.Slab)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Lucide.Search,
            contentDescription = null,
            tint = Brand.Muted,
            modifier = Modifier.size(16.dp),
        )

        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = "Search events…",
                    fontSize = 15.sp,
                    color = Brand.Muted,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = Brand.Ink),
                cursorBrush = SolidColor(Brand.Green),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Search events" },
            )
        }

        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onChange("") }
                    .semantics { contentDescription = "Clear search" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.X,
                    contentDescription = null,
                    tint = Brand.Muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun AudiencePill(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = if (selected) Color.White else Brand.InkSoft,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Brand.Green else Brand.Surface)
            .border(1.dp, if (selected) Brand.Green else Brand.Line, shape)
            .clickable { onClick() }
            .semantics {
                contentDescription = "$label audience filter"
                this.selected = selected
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun sortMenu(sort: EventsSort, onSortChange: (EventsSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)

    Box {
        Row(
            modifier = Modifier
                .clip(shape)
                .border(1.dp, Brand.Line, shape)
                .clickable { expanded = true }
                .semantics { contentDescription = "Sort programmes" }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Lucide.ArrowUpDown,
                contentDescription = null,
                tint = Brand.Muted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = sort.label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Brand.InkSoft,
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for (option in EventsSort.entries) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            fontSize = 14.sp,
                            color = if (option == sort) Brand.Green else Brand.Ink,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSortChange(option)
                    },
                )
            }
        }
    }
}

// MARK: - Grid

@Composable
private fun gridSection(
    loaded: Boolean,
    visible: List<EventDisplay>,
    isSearching: Boolean,
    tab: EventsTab,
    emptyMessage: String,
    onClearFilters: () -> Unit,
    onOpenDetail: (EventDisplay) -> Unit,
    onRegister: (String) -> Unit,
) {
    when {
        !loaded -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(3) { SkeletonCard() }
        }

        visible.isEmpty() -> {
            val title = if (tab == EventsTab.PAST) "No past events yet" else "No events found"
            if (isSearching) {
                EmptyStateView(
                    title = title,
                    message = emptyMessage,
                    icon = Lucide.CalendarDays,
                    actionTitle = "Clear filters",
                    onAction = onClearFilters,
                )
            } else {
                EmptyStateView(
                    title = title,
                    message = emptyMessage,
                    icon = Lucide.CalendarDays,
                )
            }
        }

        else -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            visible.forEachIndexed { index, display ->
                EventCard(
                    display = display,
                    entranceDelay = (index % 3) * 0.09,
                    onOpenDetail = onOpenDetail,
                    onRegister = onRegister,
                )
            }
        }
    }
}

@Composable
private fun SkeletonCard() {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brand.Surface)
            .border(1.dp, Brand.Line, shape)
            .semantics { contentDescription = "Loading event" },
    ) {
        SkeletonBlock(width = null, height = 180.dp, radius = 0.dp)
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonBlock(width = 180.dp, height = 17.dp)
            SkeletonBlock(width = null, height = 13.dp)
            SkeletonBlock(width = 140.dp, height = 13.dp)
            SkeletonBlock(width = 120.dp, height = 36.dp, radius = 18.dp)
        }
    }
}

private fun emptyMessage(tab: EventsTab, isSearching: Boolean): String {
    if (isSearching) return "Try adjusting your search or filters."
    if (tab == EventsTab.PAST) return "Programmes you've attended will be listed here."
    return "New events will be announced soon. Follow our social media for the latest updates."
}

// MARK: - Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun calendarSection(
    calMonth: LocalDate,
    selectedDay: String,
    filtered: List<EventDisplay>,
    eventsByDay: Map<String, List<EventDisplay>>,
    onShiftMonth: (Int) -> Unit,
    onToday: () -> Unit,
    onSelectDay: (String) -> Unit,
    onOpenDetail: (EventDisplay) -> Unit,
) {
    val selectedEvents = remember(filtered, selectedDay) {
        filtered.filter { selectedDay in it.occurrences }.sortedBy { it.title }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CalendarCard(
            calMonth = calMonth,
            selectedDay = selectedDay,
            eventsByDay = eventsByDay,
            onShiftMonth = onShiftMonth,
            onToday = onToday,
            onSelectDay = onSelectDay,
        )

        SelectedDayCard(
            selectedDay = selectedDay,
            selectedEvents = selectedEvents,
            onOpenDetail = onOpenDetail,
        )
    }
}

@Composable
private fun CalendarCard(
    calMonth: LocalDate,
    selectedDay: String,
    eventsByDay: Map<String, List<EventDisplay>>,
    onShiftMonth: (Int) -> Unit,
    onToday: () -> Unit,
    onSelectDay: (String) -> Unit,
) {
    val cells = remember(calMonth, eventsByDay) { calendarCells(calMonth, eventsByDay) }
    val shape = RoundedCornerShape(Metrics.CardRadius)
    val todayKey = Sydney.todayKey

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brand.Surface)
            .border(1.dp, Brand.Line, shape),
    ) {
        // Month header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MonthArrow(label = "Previous month") { onShiftMonth(-1) }

            Text(
                text = monthLabel(calMonth),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "TODAY",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brand.Green)
                    .clickable { onToday() }
                    .semantics { contentDescription = "Jump to this month" }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )

            MonthArrow(label = "Next month") { onShiftMonth(1) }
        }

        Box(Modifier.fillMaxWidth().height(1.dp).background(Brand.Line))

        // Weekday header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brand.Slab.copy(alpha = 0.5f))
                .padding(vertical = 12.dp),
        ) {
            for (day in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) {
                Text(
                    text = day.uppercase(),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    color = Brand.Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Box(Modifier.fillMaxWidth().height(1.dp).background(Brand.Line))

        // Day grid, seven per row.
        val rows = cells.chunked(7)
        for ((rowIndex, row) in rows.withIndex()) {
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { column, cell ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(88.dp),
                    ) {
                        if (cell != null) {
                            DayCell(
                                cell = cell,
                                isToday = cell.key == todayKey,
                                isSelected = cell.key == selectedDay,
                                onClick = { onSelectDay(cell.key) },
                            )
                        } else {
                            Box(Modifier.fillMaxSize().background(Brand.Slab.copy(alpha = 0.4f)))
                        }
                    }
                    if (column < 6) {
                        Box(
                            Modifier
                                .width(1.dp)
                                .height(88.dp)
                                .background(Brand.Line),
                        )
                    }
                }
                if (row.size < 7) {
                    repeat(7 - row.size) {
                        Box(Modifier.weight(1f).height(88.dp))
                    }
                }
            }
            if (rowIndex < rows.size - 1) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Brand.Line))
            }
        }
    }
}

@Composable
private fun MonthArrow(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Brand.Slab)
            .clickable { onClick() }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (label.startsWith("Previous")) "‹" else "›",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Brand.InkSoft,
        )
    }
}

@Composable
private fun DayCell(
    cell: CalendarDay,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isSelected) Brand.Mist.copy(alpha = 0.55f) else Color.Transparent)
            .clickable { onClick() }
            .semantics {
                contentDescription = "${cell.day} — ${cell.events.size} programme(s)"
            }
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isToday) Brand.Green else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${cell.day}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isToday) Color.White else Brand.InkSoft,
            )
        }

        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            cell.events.take(3).forEach { display ->
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor(display)),
                )
            }
            if (cell.events.size > 3) {
                Text(
                    text = "+${cell.events.size - 3}",
                    fontSize = 10.sp,
                    color = Brand.Muted,
                )
            }
        }
    }
}

@Composable
private fun SelectedDayCard(
    selectedDay: String,
    selectedEvents: List<EventDisplay>,
    onOpenDetail: (EventDisplay) -> Unit,
) {
    Card(padding = 20.dp) {
        Column {
            EyebrowLabel(text = "Selected day", showRules = false)

            Text(
                text = selectedDayTitle(selectedDay),
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp,
                color = Brand.Ink,
                modifier = Modifier.padding(top = 8.dp),
            )

            if (selectedEvents.isEmpty()) {
                Text(
                    text = "Nothing scheduled on this day. Tap another day with a dot " +
                        "to see its programmes.",
                    fontSize = 15.sp,
                    color = Brand.Muted,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(top = 16.dp),
                )
            } else {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (display in selectedEvents) {
                        SelectedRow(display = display) { onOpenDetail(display) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedRow(display: EventDisplay, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Metrics.TileRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brand.Slab)
            .border(1.dp, Brand.Line, shape)
            .clickable { onClick() }
            .semantics { contentDescription = "View ${display.title}" }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor(display)),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = display.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Brand.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            val location = display.location
            val subtitle = if (!location.isNullOrBlank()) {
                "${display.displayDate} · $location"
            } else {
                display.displayDate
            }
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = Brand.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// MARK: - CTA

@Composable
private fun cta(onPrayerTimes: () -> Unit) {
    val shape = RoundedCornerShape(Metrics.CardRadius)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .heightIn(min = 300.dp)
            .clip(shape)
            .background(Brand.GreenDeep),
    ) {
        Calligraphy(
            modifier = Modifier.matchParentSize(),
            tint = Color.White,
            opacity = 0.06f,
            spacing = 58f,
        )

        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Brand.Green.copy(alpha = 0.5f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EyebrowLabel(
                text = "Stay in the loop",
                color = Brand.Gold,
                ruleColor = Brand.Gold.copy(alpha = 0.7f),
                tracking = 3.5f,
            )

            Text(
                text = "Never miss a gathering.",
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.9).sp,
                lineHeight = 39.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )

            Text(
                text = "Upcoming programmes, events and reflections — no clutter, " +
                    "just the community's calendar.",
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )

            GhostOnGreenButton(
                text = "Prayer times",
                onClick = onPrayerTimes,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}

// MARK: - Filtering & sorting

private fun matches(display: EventDisplay, search: String, audience: String): Boolean {
    val query = search.trim().lowercase()
    if (query.isNotEmpty()) {
        val haystack = listOfNotNull(display.title, display.description, display.location)
            .joinToString(" ")
            .lowercase()
        if (!haystack.contains(query)) return false
    }

    if (audience != "All") {
        val list = display.event.audience.orEmpty()
        if (!list.contains("All") && !list.contains(audience)) return false
    }
    return true
}

private fun sortList(
    list: List<EventDisplay>,
    sort: EventsSort,
    isPast: Boolean,
): List<EventDisplay> {
    val arr = list.toMutableList()
    when (sort) {
        EventsSort.AZ -> arr.sortBy { it.title.lowercase() }
        EventsSort.RECENT -> arr.sortByDescending { it.createdKey }
        EventsSort.SOONEST ->
            if (isPast) {
                arr.sortByDescending { it.lastDate ?: "" }
            } else {
                arr.sortBy { it.sortKey }
            }
    }
    return arr
}

// MARK: - Calendar data

private fun startOfMonth(key: String): LocalDate {
    val date = Sydney.parseDay(key) ?: LocalDate.now(Sydney.zone)
    return date.withDayOfMonth(1)
}

private fun monthLabel(month: LocalDate): String =
    "${Sydney.monthName(month)} ${month.year}"

private fun selectedDayTitle(key: String): String {
    val date = Sydney.parseDay(key) ?: return ""
    return "${Sydney.weekdayName(date)}, ${date.dayOfMonth} ${Sydney.monthName(date)}"
}

/** The month laid out Monday-first, padded with `null` for the leading blanks. */
private fun calendarCells(
    month: LocalDate,
    eventsByDay: Map<String, List<EventDisplay>>,
): List<CalendarDay?> {
    val first = month.withDayOfMonth(1)
    val leading = (Sydney.weekdayIndex(first) + 6) % 7
    val cells = ArrayList<CalendarDay?>(42)
    repeat(leading) { cells.add(null) }

    for (day in 1..month.lengthOfMonth()) {
        val date = month.withDayOfMonth(day)
        val key = Sydney.key(date)
        cells.add(CalendarDay(key = key, day = day, events = eventsByDay[key].orEmpty()))
    }

    while (cells.size % 7 != 0) cells.add(null)
    return cells
}

private fun dotColor(display: EventDisplay): Color {
    val audience = display.event.audience.orEmpty()
    return when {
        audience.contains("Brothers") -> Brand.Green
        audience.contains("Sisters") -> Brand.Green
        audience.contains("Youth") -> Brand.Green
        audience.contains("Children") -> Brand.Green
        else -> Brand.Green
    }
}
