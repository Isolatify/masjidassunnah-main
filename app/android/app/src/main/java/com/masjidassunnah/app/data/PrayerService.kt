package com.masjidassunnah.app.data

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Fetches, parses and caches the Masjidbox timetable.
 *
 * Two 7-day windows are requested — the past week and the coming week — because a
 * 7-day span always contains a Friday, and Masjidbox only emits the `jumuah` field
 * when the requested window includes one.
 */
object PrayerService {
    const val API_URL = "https://api.masjidbox.com/1.0/masjidbox/landing/athany/masjidassunnah"
    const val API_KEY = "JejYcMS7hsOsZTPDk2ZhKOAlW9IyQ6Px"

    private const val CACHE_NAME = "prayer-days"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val prefetching = AtomicBoolean(false)

    /** The cached timetable, if one has ever been written. */
    fun cachedDays(): List<DayEntry>? = DiskCache.read(CACHE_NAME)

    /** The cached timetable, or an empty list — the form the UI wants. */
    fun cachedDaysOrEmpty(): List<DayEntry> = cachedDays().orEmpty()

    suspend fun load(): LoadOutcome<List<DayEntry>> = withContext(Dispatchers.IO) {
        val cached = cachedDays()
        try {
            val fresh = fetchWindow()
            val pruned = prune(fresh)
            DiskCache.write(pruned, CACHE_NAME)
            LoadOutcome.fresh(pruned)
        } catch (error: Throwable) {
            LoadOutcome.failed(cached, message(error))
        }
    }

    /**
     * One extra week on demand, for the Prayer page's edge prefetching.
     * Best-effort: returns `[]` rather than throwing, because prefetching
     * must never surface an error to the user.
     */
    suspend fun fetchExtraWeek(begin: String): List<DayEntry> =
        withContext(Dispatchers.IO) {
            try {
                request(begin, 7)
            } catch (_: Throwable) {
                emptyList()
            }
        }

    /**
     * Keeps at least two days of runway around [key], fetching one extra week
     * past whichever edge the user is approaching. Best-effort and single-flight:
     * a failure is silent, the arrows simply stay disabled until a later attempt
     * succeeds.
     */
    suspend fun prefetchWeekIfNeeded(key: String, days: List<DayEntry>): List<DayEntry> {
        if (days.isEmpty()) return days
        if (!prefetching.compareAndSet(false, true)) return days

        return withContext(Dispatchers.IO) {
            try {
                val first = days.first().dateKey
                val last = days.last().dateKey
                val runway = 2

                val lowerEdge = Sydney.keyOffset(key, -runway)
                val upperEdge = Sydney.keyOffset(key, runway)

                // Nearing the oldest day → fetch the week before it. Nearing the
                // newest → fetch the week after it. The overlap day keeps the two
                // batches stitched together.
                val begin = when {
                    lowerEdge != null && lowerEdge <= first -> Sydney.keyOffset(first, -7)
                    upperEdge != null && upperEdge >= last -> last
                    else -> null
                } ?: return@withContext days

                val fetched = fetchExtraWeek(begin)
                if (fetched.isEmpty()) return@withContext days

                val merged = LinkedHashMap<String, DayEntry>()
                for (day in days) merged[day.dateKey] = day
                var added = false
                for (day in fetched) {
                    if (!merged.containsKey(day.dateKey)) {
                        merged[day.dateKey] = day
                        added = true
                    }
                }
                if (!added) return@withContext days
                merged.values.sortedBy { it.dateKey }
            } finally {
                prefetching.set(false)
            }
        }
    }

    // MARK: - Networking

    private fun fetchWindow(): List<DayEntry> {
        val todayKey = Sydney.todayKey
        val pastKey = Sydney.keyOffset(todayKey, -6)
            ?: throw IllegalStateException("Bad date")

        val past = request(pastKey, 7)
        val future = request(null, 7)

        val merged = LinkedHashMap<String, DayEntry>()
        for (entry in past) merged[entry.dateKey] = entry
        for (entry in future) if (!merged.containsKey(entry.dateKey)) merged[entry.dateKey] = entry

        val sorted = merged.values.sortedBy { it.dateKey }
        if (sorted.isEmpty()) throw IllegalStateException("Empty timetable")
        return sorted
    }

    private fun request(begin: String?, days: Int): List<DayEntry> {
        val query = buildString {
            append("get=at")
            append("&days=$days")
            if (begin != null) append("&begin=$begin")
        }

        val body = Http.get(
            "$API_URL?$query",
            headers = mapOf("apikey" to API_KEY),
        )

        val response = json.decodeFromString<MasjidboxResponse>(body)
        return DayBuilder.buildAll(response.timetable)
    }

    // MARK: - Cache hygiene

    /**
     * Keeps a two-week window centred on today so the cache cannot grow forever
     * while still covering navigation in both directions.
     */
    private fun prune(days: List<DayEntry>): List<DayEntry> {
        if (days.isEmpty()) return days
        val lowerBound = Sydney.keyOffset(Sydney.todayKey, -7) ?: return days
        val upperBound = Sydney.keyOffset(Sydney.todayKey, 14) ?: return days
        return days.filter { it.dateKey >= lowerBound && it.dateKey <= upperBound }
    }

    private fun message(error: Throwable): String = Http.message(
        error = error,
        offline = "You're offline. Showing the last saved prayer times.",
        generic = "Couldn't reach the prayer time service.",
        label = "Timetable service",
    )
}
