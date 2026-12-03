package com.masjidassunnah.app.state

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.masjidassunnah.app.data.DayEntry
import com.masjidassunnah.app.data.DiskCache
import com.masjidassunnah.app.data.EventDisplay
import com.masjidassunnah.app.data.EventsService
import com.masjidassunnah.app.data.Hadith
import com.masjidassunnah.app.data.HadithService
import com.masjidassunnah.app.data.PrayerService
import com.masjidassunnah.app.data.Sydney
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant

/**
 * Global app state: owns the data, the clock, and the loading → home transition.
 *
 * State is held as Compose snapshots rather than flows because every reader is a
 * composable and every writer runs on the main dispatcher.
 */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    enum class Phase { LOADING, READY }

    var phase by mutableStateOf(Phase.LOADING)
        private set

    /** The selected tab, so any screen can hand off to another one. */
    var tab by mutableStateOf(Tab.HOME)

    // Data -----------------------------------------------------------------

    var days by mutableStateOf<List<DayEntry>>(emptyList())
        private set

    var events by mutableStateOf<List<EventDisplay>>(emptyList())
        private set

    var hadith by mutableStateOf<Hadith?>(null)
        private set

    // Status ----------------------------------------------------------------

    var prayerNotice by mutableStateOf<String?>(null)
        private set

    var eventsNotice by mutableStateOf<String?>(null)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    /** True while a full-screen detail overlay is up — the tab bar hides. */
    var detailOpen by mutableStateOf(false)
        private set

    /**
     * The open event detail — the app's single push-stack entry. Back closes
     * this first, then unwinds to Home, and only exits from Home's root.
     */
    private val detailState = mutableStateOf<EventDisplay?>(null)
    var detail: EventDisplay?
        get() = detailState.value
        set(value) {
            detailState.value = value
            detailOpen = value != null
        }

    /**
     * True once the first events response — success *or* failure — has come
     * back, so the Events page knows the difference between "still loading"
     * and "genuinely empty".
     */
    var eventsLoaded by mutableStateOf(false)
        private set

    /** Drives every countdown. Advanced once a second while the app is visible. */
    var now by mutableStateOf(Instant.now())
        private set

    /** Set by Settings; falls back to "User". */
    var displayName by mutableStateOf<String?>(null)
        private set

    private var bootstrapped = false
    private var ticker: Job? = null
    private var prefetchJob: Job? = null
    private var visible = true

    private val prefs by lazy {
        application.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    // MARK: - Lifecycle

    /** Called once from the root screen. */
    fun bootstrap() {
        if (bootstrapped) return
        bootstrapped = true

        DiskCache.init(getApplication())

        viewModelScope.launch {
            displayName = prefs.getString(NAME_KEY, null)

            // 1. Paint immediately from disk — no spinner over data we already have.
            val cachedDays = withContext(Dispatchers.IO) { PrayerService.cachedDaysOrEmpty() }
            val cachedEvents = withContext(Dispatchers.IO) { EventsService.cachedEvents().orEmpty() }
            val cachedHadith = withContext(Dispatchers.IO) { HadithService.cachedHadiths().firstOrNull() }

            if (cachedDays.isNotEmpty()) days = cachedDays
            if (cachedEvents.isNotEmpty()) events = sortEvents(cachedEvents)
            if (cachedHadith != null) hadith = cachedHadith

            // 2. Reveal. With a cached payload on screen the app opens straight
            //    away and refreshes behind it, so a slow or dead network never
            //    holds the splash screen hostage. Without one we wait for the
            //    first response so the splash hands over to real content — never
            //    to a blank page.
            if (days.isNotEmpty() || events.isNotEmpty()) {
                delay(320)
                phase = Phase.READY
                startTicker()
                refresh()
            } else {
                refresh()
                delay(600)
                phase = Phase.READY
                startTicker()
            }
        }
    }

    /** Pull-to-refresh and silent background refreshes. */
    fun refresh() {
        if (isRefreshing) return
        isRefreshing = true

        viewModelScope.launch {
            try {
                val prayer = async { PrayerService.load() }
                val eventResult = async { EventsService.load() }
                val dailyHadith = async { HadithService.todaysHadith() }

                val loadedPrayer = prayer.await()
                if (!loadedPrayer.value.isNullOrEmpty()) days = loadedPrayer.value!!
                prayerNotice = loadedPrayer.error

                val loadedEvents = eventResult.await()
                if (loadedEvents.value != null) events = sortEvents(loadedEvents.value!!)
                eventsNotice = loadedEvents.error
                eventsLoaded = true

                dailyHadith.await()?.let { hadith = it }
            } finally {
                isRefreshing = false
            }
        }
    }

    /**
     * Keeps at least two days of runway around [key], fetching one extra week
     * past whichever edge the user is approaching. Best-effort: a failure is
     * silent, the day arrows simply stay disabled until a later attempt succeeds.
     */
    fun prefetchWeekIfNeeded(key: String) {
        if (prefetchJob?.isActive == true || days.isEmpty()) return
        prefetchJob = viewModelScope.launch {
            val updated = PrayerService.prefetchWeekIfNeeded(key, days)
            if (updated !== days) days = updated
        }
    }

    private fun sortEvents(list: List<EventDisplay>): List<EventDisplay> =
        list.sortedWith(
            compareByDescending<EventDisplay> { it.isPast }
                .thenBy { it.sortKey }
        )

    // MARK: - Clock

    /** Ticks only while the activity is in front, so the app is quiet in the background. */
    fun setAppVisible(isVisible: Boolean) {
        visible = isVisible
        if (isVisible && phase == Phase.READY) startTicker() else stopTicker()
    }

    private fun startTicker() {
        if (ticker?.isActive == true) return
        ticker = viewModelScope.launch {
            while (isActive && visible) {
                now = Instant.now()
                delay(1_000)
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    // MARK: - Derived state

    val todayKey: String get() = Sydney.key(now)

    val today: DayEntry?
        get() = days.firstOrNull { it.dateKey == todayKey } ?: days.firstOrNull()

    val tomorrow: DayEntry?
        get() {
            val current = today ?: return null
            val key = Sydney.keyOffset(current.dateKey, 1) ?: return null
            return days.firstOrNull { it.dateKey == key }
        }

    val nextPrayer: com.masjidassunnah.app.data.Countdown.State?
        get() = com.masjidassunnah.app.data.Countdown.next(now, today, tomorrow)

    /** The three nearest upcoming events for the Home screen. */
    val upcomingEvents: List<EventDisplay>
        get() = events.filter { !it.isPast }.take(3)

    /** `Salaam, ABDUL` — first name if we have one, otherwise "User". */
    val firstName: String
        get() = displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "User"

    val greeting: String get() = "Salaam, $firstName"

    /** Persists the greeting name from Settings. */
    fun saveDisplayName(name: String?) {
        displayName = name?.trim()?.takeIf { it.isNotEmpty() }
        prefs.edit().apply {
            if (displayName == null) remove(NAME_KEY) else putString(NAME_KEY, displayName)
        }.apply()
    }

    companion object {
        private const val PREFS = "masjid-profile"
        private const val NAME_KEY = "profile.displayName"
    }
}
