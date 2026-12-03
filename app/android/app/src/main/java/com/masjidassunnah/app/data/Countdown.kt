package com.masjidassunnah.app.data

import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The countdown engine behind the Next Prayer card.
 *
 * Ported from `getNextPrayer()` in `web/src/lib/prayerTimes.js`:
 * counts down to the athan, switches to a clearly labelled iqamah countdown once
 * the athan has passed, then rolls to the next prayer — the following day's Fajr
 * when the day is done.
 */
object Countdown {

    enum class Phase {
        ATHAN,
        IQAMAH;

        /** "Iqamah in" / "Fajr in" — the label that makes the switch explicit. */
        fun label(prayerName: String): String = when (this) {
            ATHAN -> "$prayerName in"
            IQAMAH -> "Iqamah in"
        }
    }

    data class State(
        val prayer: Prayer,
        val phase: Phase,
        /** The instant being counted down to. */
        val target: Instant,
        /** True when the countdown has rolled past midnight into tomorrow's Fajr. */
        val isNextDay: Boolean,
    ) {
        val label: String get() = phase.label(prayer.name)

        /** The row the timetable should highlight. */
        val highlightedKey: String get() = prayer.key
    }

    // MARK: - Resolution

    /**
     * - [now] the current instant.
     * - [today] today's timetable in Sydney.
     * - [tomorrow] tomorrow's, used to roll over after Isha.
     */
    fun next(now: Instant, today: DayEntry?, tomorrow: DayEntry?): State? {
        if (today == null) return null

        val nowMinutes = Sydney.minutesOfDay(now)

        // Sunrise is a marker, not a prayed row, so it never enters the rotation.
        val ordered = today.prayers.filter { !it.isMarker && it.hasIqamah }

        for (prayer in ordered) {
            val iqamah = prayer.iqamahInstant ?: continue
            val iqamahMinutes = Sydney.minutesOfDay(iqamah)
            if (nowMinutes >= iqamahMinutes) continue

            val athan = prayer.athanInstant
            if (athan != null && nowMinutes < Sydney.minutesOfDay(athan)) {
                return State(prayer, Phase.ATHAN, athan, isNextDay = false)
            }
            return State(prayer, Phase.IQAMAH, iqamah, isNextDay = false)
        }

        // The day is finished — roll to tomorrow's Fajr.
        val tomorrowFajr = tomorrow?.prayer("fajr")
        val athan = tomorrowFajr?.athanInstant
        if (tomorrowFajr != null && athan != null) {
            return State(tomorrowFajr, Phase.ATHAN, athan, isNextDay = true)
        }
        return null
    }

    /** Looks up one day's timetable by `yyyy-MM-dd`. */
    fun day(key: String, days: List<DayEntry>): DayEntry? =
        days.firstOrNull { it.dateKey == key }

    /** Today and tomorrow in one call — the pair the Home card needs. */
    fun pair(days: List<DayEntry>, now: Instant = Instant.now()): Pair<DayEntry?, DayEntry?> {
        val todayKey = Sydney.key(now)
        val tomorrowKey = Sydney.keyOffset(todayKey, 1)
        return day(todayKey, days) to (tomorrowKey?.let { day(it, days) })
    }

    // MARK: - Display

    data class Parts(
        val hours: Int,
        val minutes: Int,
        val seconds: Int,
        val isNegative: Boolean,
    )

    fun parts(target: Instant, now: Instant = Instant.now()): Parts {
        val delta = ChronoUnit.SECONDS.between(now, target).toInt()
        val clamped = maxOf(0, delta)
        return Parts(
            hours = clamped / 3600,
            minutes = (clamped % 3600) / 60,
            seconds = clamped % 60,
            isNegative = delta < 0,
        )
    }

    fun pad(n: Int): String = String.format(Locale.US, "%02d", maxOf(0, n))

    /** `02:14:30` — the same spoken-aloud rhythm as the masjid's own display board. */
    fun clockString(target: Instant, now: Instant = Instant.now()): String {
        val p = parts(target, now)
        return "${pad(p.hours)}:${pad(p.minutes)}:${pad(p.seconds)}"
    }

    /** `2h 14m 30s` — used where a spelled-out form reads better than a clock. */
    fun durationString(target: Instant, now: Instant = Instant.now()): String {
        val p = parts(target, now)
        return when {
            p.hours > 0 -> "${p.hours}h ${pad(p.minutes)}m ${pad(p.seconds)}s"
            p.minutes > 0 -> "${p.minutes}m ${pad(p.seconds)}s"
            else -> "${p.seconds}s"
        }
    }
}

// MARK: - Time formatting

object TimeFormat {
    private val formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

    /** `4:13 AM` — matches the website's `fmtTime()` output. */
    fun string(instant: Instant?): String {
        if (instant == null) return "--"
        val zoned: ZonedDateTime = instant.atZone(Sydney.zone)
        return formatter.format(zoned).uppercase(Locale.ENGLISH)
    }

    fun string(iso: String?): String = string(Sydney.parse(iso))
}
