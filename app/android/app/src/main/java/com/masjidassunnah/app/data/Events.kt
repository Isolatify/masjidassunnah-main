package com.masjidassunnah.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// MARK: - Wire format

/** One entry of an event's `dates_json` array. */
@Serializable
data class DateSpec(
    val date_start: String? = null,
    val date_end: String? = null,
    val date_type: String? = null,
    val recurring_pattern: String? = null,
    val weekdays: List<String>? = null,
    val display: String? = null,
)

@Serializable
data class Event(
    val id: String? = null,
    val title: String? = null,
    val slug: String? = null,
    val description: String? = null,
    val status: String? = null,
    val audience: List<String>? = null,
    val location: String? = null,
    val cost: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("cover_image") val coverImage: String? = null,
    @SerialName("full_image") val fullImage: String? = null,
    @SerialName("date_start") val dateStart: String? = null,
    @SerialName("date_end") val dateEnd: String? = null,
    @SerialName("date_type") val dateType: String? = null,
    @SerialName("recurring_pattern") val recurringPattern: String? = null,
    @SerialName("dates_json") val datesJson: List<DateSpec>? = null,
    @SerialName("form_id") val formId: String? = null,
    @SerialName("register_url") val registerUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

// MARK: - Occurrence expansion

/**
 * Ported from `web/src/lib/eventTime.js` — expands date ranges and recurring
 * patterns into the concrete days an event is active, as `yyyy-MM-dd` keys.
 */
object EventTime {
    private val weekdayToIndex = mapOf(
        "Sun" to 0, "Mon" to 1, "Tue" to 2, "Wed" to 3,
        "Thu" to 4, "Fri" to 5, "Sat" to 6,
    )

    private const val RECUR_BACK_DAYS = 366
    private const val RECUR_FWD_DAYS = 366
    private const val MAX_RANGE_DAYS = 62
    private const val MAX_RECURRING_DAYS = 400

    private val shortFormat: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    private val weekdayFormat: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH)

    /** `2026-11-21` (or an ISO instant) → that calendar day. */
    fun parseDay(str: String?): LocalDate? {
        if (str.isNullOrBlank()) return null
        return Sydney.parseDay(str.trim().take(10))
    }

    fun shortDate(date: String?): String {
        val d = parseDay(date) ?: return ""
        return d.format(shortFormat)
    }

    fun isRecurring(event: Event): Boolean =
        event.dateType == "recurring" || !event.recurringPattern.isNullOrBlank()

    /** Human label for a recurrence: `Every Saturday`, `Daily`, `Monthly`, … */
    fun recurringLabel(
        pattern: String?,
        dateType: String?,
        dateStart: String?,
        weekdays: List<String>?,
    ): String? {
        val p = resolvePattern(pattern, dateType, weekdays) ?: return null
        return when (p) {
            "daily" -> "Daily"
            "monthly" -> "Monthly"
            "yearly" -> "Yearly"
            "weekly" -> {
                val start = parseDay(dateStart)
                if (start != null) "Every ${start.format(weekdayFormat)}" else "Weekly"
            }
            "custom" ->
                if (!weekdays.isNullOrEmpty()) "Every ${weekdays.joinToString(", ")}"
                else "Weekly"
            else -> p
        }
    }

    private fun resolvePattern(
        pattern: String?,
        dateType: String?,
        weekdays: List<String>?,
    ): String? {
        if (!pattern.isNullOrBlank()) return pattern
        if (dateType != "recurring") return null
        return if (!weekdays.isNullOrEmpty()) "custom" else "weekly"
    }

    fun recurringLabel(event: Event, first: DateSpec? = null): String? =
        recurringLabel(
            pattern = event.recurringPattern,
            dateType = event.dateType,
            dateStart = first?.date_start ?: event.dateStart,
            weekdays = first?.weekdays,
        )

    /** `dates_json`, or the event's top-level columns as a single entry. */
    fun effectiveEntries(event: Event): List<DateSpec> {
        val list = event.datesJson?.filter { !it.date_start.isNullOrBlank() }.orEmpty()
        if (list.isNotEmpty()) return list
        if (!event.dateStart.isNullOrBlank()) {
            return listOf(
                DateSpec(
                    date_start = event.dateStart,
                    date_end = event.dateEnd,
                    date_type = event.dateType,
                    recurring_pattern = event.recurringPattern,
                )
            )
        }
        return emptyList()
    }

    /** Every day a simple start–end span covers. */
    private fun expandSpan(spec: DateSpec): List<String> {
        val start = parseDay(spec.date_start) ?: return emptyList()
        var end = start
        if (!spec.date_end.isNullOrBlank() && spec.date_end != spec.date_start) {
            parseDay(spec.date_end)?.let { end = it }
        }
        val out = mutableListOf<String>()
        var cursor = start
        var guard = 0
        while (!cursor.isAfter(end) && guard < MAX_RANGE_DAYS) {
            out += Sydney.key(cursor)
            cursor = cursor.plusDays(1)
            guard++
        }
        return out
    }

    private fun expandRecurring(spec: DateSpec, today: LocalDate): List<String> {
        val start = parseDay(spec.date_start) ?: return emptyList()
        var pattern = resolvePattern(spec.recurring_pattern, spec.date_type, spec.weekdays)
            ?: return emptyList()
        if (pattern == "custom" && spec.weekdays.isNullOrEmpty()) pattern = "weekly"

        val windowStart = today.minusDays(RECUR_BACK_DAYS.toLong())
        var windowEnd = today.plusDays(RECUR_FWD_DAYS.toLong())

        val from = if (start.isAfter(windowStart)) start else windowStart
        var to = windowEnd
        val entryEnd = parseDay(spec.date_end)
        if (entryEnd != null && entryEnd.isBefore(to)) to = entryEnd
        if (from.isAfter(to)) return emptyList()

        val out = mutableListOf<String>()
        fun push(d: LocalDate) {
            if (out.size >= MAX_RECURRING_DAYS) return
            if (d.isBefore(from) || d.isAfter(to)) return
            out += Sydney.key(d)
        }

        when (pattern) {
            "custom" -> {
                val wanted = spec.weekdays
                    ?.mapNotNull { weekdayToIndex[it] }
                    ?.toSet()
                    ?: return emptyList()
                var cursor = from
                var guard = 0
                val limit = RECUR_BACK_DAYS + RECUR_FWD_DAYS + 2
                while (!cursor.isAfter(to) && guard < limit && out.size < MAX_RECURRING_DAYS) {
                    if (wanted.contains(Sydney.weekdayIndex(cursor))) push(cursor)
                    cursor = cursor.plusDays(1)
                    guard++
                }
            }

            "daily" -> {
                var cursor = from
                while (!cursor.isAfter(to) && out.size < MAX_RECURRING_DAYS) {
                    push(cursor)
                    cursor = cursor.plusDays(1)
                }
            }

            "weekly" -> {
                // Weekly cadence stays aligned to the original start date.
                val diffDays = ChronoUnit.DAYS.between(start, from)
                val k = maxOf(0, Math.ceil(diffDays / 7.0).toInt())
                var cursor = start.plusDays(7L * k)
                while (!cursor.isAfter(to) && out.size < MAX_RECURRING_DAYS) {
                    push(cursor)
                    cursor = cursor.plusDays(7)
                }
            }

            "monthly" -> {
                val dom = start.dayOfMonth
                var cursor = start
                var guard = 0
                while (!cursor.isAfter(to) && guard < 800) {
                    if (out.size < MAX_RECURRING_DAYS) push(cursor)
                    val yearMonth = java.time.YearMonth.of(cursor.year, cursor.monthValue)
                    val day = minOf(dom, yearMonth.lengthOfMonth())
                    val next = yearMonth.atDay(day)
                    if (!next.isAfter(cursor)) break
                    cursor = next
                    guard++
                }
            }

            "yearly" -> {
                var cursor = start
                var guard = 0
                while (!cursor.isAfter(to) && guard < 200) {
                    if (out.size < MAX_RECURRING_DAYS) push(cursor)
                    val nextYear = cursor.year + 1
                    val yearMonth = java.time.YearMonth.of(nextYear, start.monthValue)
                    val day = minOf(start.dayOfMonth, yearMonth.lengthOfMonth())
                    val next = yearMonth.atDay(day)
                    if (!next.isAfter(cursor)) break
                    cursor = next
                    guard++
                }
            }
        }
        return out
    }

    /** Every day the event is active, ascending and de-duplicated. */
    fun occurrences(event: Event, today: LocalDate): List<String> {
        val out = linkedSetOf<String>()
        for (spec in effectiveEntries(event)) {
            val days = if (isRecurring(event)) expandRecurring(spec, today) else expandSpan(spec)
            out.addAll(days)
        }
        return out.sorted()
    }
}

// MARK: - Display model

data class Badge(val label: String, val tone: Tone) {
    enum class Tone { NEUTRAL, BROTHERS, SISTERS, YOUTH, CHILDREN }

    companion object {
        fun from(audience: List<String>?): Badge {
            val list = audience.orEmpty()
            if (list.isEmpty() || list.contains("All")) return Badge("Open to all", Tone.NEUTRAL)
            if (list.size == 1) return Badge("${list[0]} only", toneFor(list[0]))
            return Badge(list.joinToString(" & "), Tone.NEUTRAL)
        }

        fun toneFor(audience: String): Tone = when (audience) {
            "Brothers" -> Tone.BROTHERS
            "Sisters" -> Tone.SISTERS
            "Youth" -> Tone.YOUTH
            "Children" -> Tone.CHILDREN
            else -> Tone.NEUTRAL
        }
    }
}

/**
 * An event decorated with everything the UI needs: its expanded occurrence
 * dates, whether it has already passed, and the derived labels.
 * Mirrors `decorate()` in `web/src/pages/EventsPage.jsx`.
 */
data class EventDisplay(
    val event: Event,
    /** Every concrete day the event is active, ascending. */
    val occurrences: List<String>,
    /** The nearest occurrence from today onwards (nil when everything passed). */
    val nextDate: String?,
    /** The most recent occurrence before today. */
    val lastDate: String?,
    val isPast: Boolean,
    val createdKey: String,
) {
    val id: String get() = event.id ?: (event.slug ?: event.title ?: "")
    val title: String get() = event.title ?: "Untitled event"
    val slug: String? get() = event.slug
    val location: String? get() = event.location
    val description: String? get() = event.description

    val imageUrl: String?
        get() = event.fullImage ?: event.coverImage ?: event.imageUrl

    /** Events page sorts "soonest first" on this; nil sorts last. */
    val sortKey: String get() = nextDate ?: "9999-12-31"

    /** `21 Nov 2026`, a range, or a recurrence phrase — as the website shows it. */
    val displayDate: String
        get() {
            val first = event.datesJson?.firstOrNull()

            val display = first?.display
            if (!display.isNullOrBlank()) {
                val label = EventTime.recurringLabel(event, first)
                return if (label != null) "$display · $label" else display
            }

            if (EventTime.isRecurring(event)) {
                EventTime.recurringLabel(event, first)?.let { return it }
            }

            val start = event.dateStart
            val end = event.dateEnd
            if (!end.isNullOrBlank() && end != start && !start.isNullOrBlank()) {
                return "${EventTime.shortDate(start)} – ${EventTime.shortDate(end)}"
            }
            return EventTime.shortDate(start)
        }

    /** The pill that sits over the card image. */
    val badge: Badge get() = Badge.from(event.audience)

    /** Only a registration button ever leaves the app. */
    val hasRegisterOption: Boolean
        get() = !event.formId.isNullOrBlank() || !event.registerUrl.isNullOrBlank()

    val isFree: Boolean
        get() {
            val cost = event.cost?.trim()
            return cost.isNullOrEmpty() || cost.equals("free", ignoreCase = true)
        }

    /** Where the Register button goes: the website's own registration flow. */
    val registrationURL: String?
        get() {
            val formId = event.formId
            val slug = event.slug
            if (!formId.isNullOrBlank() && !slug.isNullOrBlank()) {
                return "https://masjidassunnah.vercel.app/events/$slug/register"
            }
            val raw = event.registerUrl
            if (!raw.isNullOrBlank()) return raw
            return null
        }

    val detailURL: String?
        get() = event.slug?.takeIf { it.isNotBlank() }
            ?.let { "https://masjidassunnah.vercel.app/events/$it" }

    companion object {
        /** Mirrors `decorate()`: expands occurrences and derives past/upcoming state. */
        fun decorate(event: Event, nowKey: String = Sydney.todayKey): EventDisplay {
            val days = EventTime.occurrences(event, Sydney.parseDay(nowKey) ?: LocalDate.now(Sydney.zone))
            val upcoming = days.filter { it >= nowKey }
            val past = days.filter { it < nowKey }
            return EventDisplay(
                event = event,
                occurrences = days,
                nextDate = upcoming.firstOrNull(),
                lastDate = past.lastOrNull(),
                isPast = days.isNotEmpty() && upcoming.isEmpty(),
                createdKey = event.createdAt ?: event.dateStart ?: "",
            )
        }
    }
}
