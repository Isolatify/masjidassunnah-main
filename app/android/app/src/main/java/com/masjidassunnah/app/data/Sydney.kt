package com.masjidassunnah.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Every date computation in the app runs on the masjid's own time zone,
 * never the device's. Prayer days roll over at Sydney midnight.
 */
object Sydney {
    val zone: ZoneId = ZoneId.of("Australia/Sydney")

    private val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val locale: Locale = Locale.ENGLISH

    /** `yyyy-MM-dd` for a given instant, in Sydney. */
    fun key(instant: Instant): String =
        instant.atZone(zone).toLocalDate().format(isoDate)

    /** Today's `yyyy-MM-dd` in Sydney. */
    val todayKey: String
        get() = LocalDate.now(zone).format(isoDate)

    fun key(date: LocalDate): String = date.format(isoDate)

    fun parseDay(key: String?): LocalDate? {
        if (key.isNullOrBlank()) return null
        return try {
            LocalDate.parse(key.trim(), isoDate)
        } catch (_: Exception) {
            null
        }
    }

    /** Adds whole days to a `yyyy-MM-dd` key. */
    fun keyOffset(key: String?, days: Int): String? =
        parseDay(key)?.plusDays(days.toLong())?.let { key(it) }

    /** 0 = Sunday … 6 = Saturday, matching JavaScript's `Date.getDay()`. */
    fun weekdayIndex(date: LocalDate): Int = date.dayOfWeek.value % 7

    /** Wall-clock minutes past midnight in Sydney — the unit the countdowns use. */
    fun minutesOfDay(instant: Instant): Int {
        val zoned = instant.atZone(zone)
        return zoned.hour * 60 + zoned.minute
    }

    /**
     * Parses the ISO-8601 instants the services return. Masjidbox sends offsets
     * such as `+11:00`; a bare `yyyy-MM-dd` is taken as Sydney midnight.
     */
    fun parse(iso: String?): Instant? {
        val raw = iso?.trim()
        if (raw.isNullOrEmpty()) return null
        return try {
            OffsetDateTime.parse(raw).toInstant()
        } catch (_: Exception) {
            try {
                LocalDate.parse(raw, isoDate).atStartOfDay(zone).toInstant()
            } catch (_: Exception) {
                null
            }
        }
    }

    // MARK: - Display names

    val weekdayNames: List<String> = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    val monthNames: List<String> = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    fun weekdayName(date: LocalDate): String = weekdayNames[weekdayIndex(date)]

    fun monthName(date: LocalDate): String = monthNames[date.monthValue - 1]

    /** The website renders these two Hijri months in their more common English form. */
    fun englishMonth(monthISO: String): String = when (monthISO) {
        "Jumada al-Akhira" -> "Jumada al-Thani"
        "Jumada al-Ula" -> "Jumada al-Awwal"
        else -> monthISO
    }

    /** 1 → `1st`, 21 → `21st`, 11 → `11th`, 23 → `23rd`. */
    fun ordinal(n: Int): String {
        val suffix = when {
            n % 100 in 11..13 -> "th"
            n % 10 == 1 -> "st"
            n % 10 == 2 -> "nd"
            n % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$n$suffix"
    }
}
