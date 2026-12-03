package com.masjidassunnah.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// MARK: - Prayers

/**
 * One prayer row: athan and iqamah as the raw ISO instants the service sent.
 * They are parsed on demand, which keeps the model trivially cacheable.
 */
@Serializable
data class Prayer(
    val key: String,
    val name: String,
    val arabic: String,
    val athan: String? = null,
    val iqamah: String? = null,
) {
    /** True for the sunrise row, which is a marker rather than a prayed row. */
    val isMarker: Boolean get() = key == "sunrise"
    val hasIqamah: Boolean get() = !iqamah.isNullOrBlank()

    val athanInstant get() = Sydney.parse(athan)
    val iqamahInstant get() = Sydney.parse(iqamah)
}

/** One day of the timetable. */
@Serializable
data class DayEntry(
    val dateKey: String = "",
    val weekday: Int = 0,
    val prayers: List<Prayer> = emptyList(),
    val hijriDay: Int = 0,
    val hijriMonthISO: String = "",
    val hijriYear: Int = 0,
) {
    val id: String get() = dateKey
    val isFriday: Boolean get() = weekday == 5

    val date get() = Sydney.parseDay(dateKey)

    fun prayer(key: String): Prayer? = prayers.firstOrNull { it.key == key }

    /**
     * `hijri.day` and `hijri.month` arrive in Arabic, so English is composed
     * from the Gregorian weekday plus the numeric Hijri parts.
     * Example: `Saturday 11 Jumada al-Thani 1448 AH`.
     */
    val hijriLine: String
        get() {
            val d = date ?: return ""
            return "${Sydney.weekdayName(d)} $hijriDay " +
                "${Sydney.englishMonth(hijriMonthISO)} $hijriYear AH"
        }

    /** `Saturday, 21st November 2026` */
    val gregorianLine: String
        get() {
            val d = date ?: return ""
            return "${Sydney.weekdayName(d)}, ${Sydney.ordinal(d.dayOfMonth)} " +
                "${Sydney.monthName(d)} ${d.year}"
        }
}

// MARK: - Wire format

@Serializable
data class MasjidboxResponse(
    val name: String? = null,
    val settings: MasjidboxSettings? = null,
    val timetable: List<RawDay> = emptyList(),
)

@Serializable
data class MasjidboxSettings(
    val timezone: String? = null,
    val ampm: Boolean? = null,
    @SerialName("showIqamah") val showIqamah: Boolean? = null,
)

@Serializable
data class RawDay(
    val date: String? = null,
    val fajr: String? = null,
    val sunrise: String? = null,
    val dhuhr: String? = null,
    val asr: String? = null,
    val maghrib: String? = null,
    val isha: String? = null,
    /** Only present when the requested window contains this day's Friday. */
    val jumuah: List<String>? = null,
    val hijri: RawHijri? = null,
    val iqamah: RawIqamah? = null,
)

@Serializable
data class RawHijri(
    val gregorian: String? = null,
    val day: String? = null,
    @SerialName("dayOfMonth") val dayOfMonth: Int? = null,
    val month: String? = null,
    @SerialName("monthISO") val monthISO: String? = null,
    @SerialName("monthOfYear") val monthOfYear: Int? = null,
    val year: Int? = null,
)

@Serializable
data class RawIqamah(
    val fajr: String? = null,
    val dhuhr: String? = null,
    val asr: String? = null,
    val maghrib: String? = null,
    val isha: String? = null,
    val jumuah: List<String>? = null,
)

// MARK: - Building a day

object DayBuilder {

    /**
     * Mirrors `buildEntry()` in `web/src/lib/prayerTimes.js`, including the
     * Friday Dhuhr → Jumuah substitution.
     */
    fun build(raw: RawDay): DayEntry? {
        val iso = raw.date ?: return null
        val dayDate = Sydney.parse(iso)?.atZone(Sydney.zone)?.toLocalDate() ?: return null

        val dateKey = iso.take(10)
        val weekday = Sydney.weekdayIndex(dayDate)
        val isFriday = weekday == 5

        // Jumu'ah is only offered when the window actually contained a Friday.
        val jumuahAthan = if (isFriday) Sydney.parse(raw.jumuah?.firstOrNull()) else null
        val jumuahIqamah = if (isFriday) {
            Sydney.parse(raw.iqamah?.jumuah?.firstOrNull()) ?: jumuahAthan
        } else {
            null
        }

        val iq = raw.iqamah

        fun row(key: String, name: String, arabic: String, athan: String?, iqamah: String?) =
            Prayer(key = key, name = name, arabic = arabic, athan = athan, iqamah = iqamah)

        val prayers = buildList {
            add(row("fajr", "Fajr", "الفجر", raw.fajr, iq?.fajr))
            add(row("sunrise", "Shuruq", "الشروق", raw.sunrise, null))
            if (isFriday && jumuahAthan != null) {
                add(
                    Prayer(
                        key = "jumuah",
                        name = "Jumuah",
                        arabic = "الجمعة",
                        athan = raw.jumuah?.firstOrNull(),
                        iqamah = iq?.jumuah?.firstOrNull() ?: raw.jumuah?.firstOrNull(),
                    )
                )
            } else {
                add(row("dhuhr", "Dhuhr", "الظهر", raw.dhuhr, iq?.dhuhr))
            }
            add(row("asr", "Asr", "العصر", raw.asr, iq?.asr))
            add(row("maghrib", "Maghrib", "المغرب", raw.maghrib, iq?.maghrib))
            add(row("isha", "Isha", "العشاء", raw.isha, iq?.isha))
        }
            // Defensive: drop any row with neither time, so the list stays tidy
            // if the API ever omits an iqamah for a prayer it does publish an athan for.
            .filter { !it.athan.isNullOrBlank() || !it.iqamah.isNullOrBlank() }

        return DayEntry(
            dateKey = dateKey,
            weekday = weekday,
            prayers = prayers,
            hijriDay = raw.hijri?.dayOfMonth ?: 0,
            hijriMonthISO = raw.hijri?.monthISO ?: "",
            hijriYear = raw.hijri?.year ?: 0,
        )
    }

    fun buildAll(raws: List<RawDay>): List<DayEntry> =
        raws.mapNotNull { build(it) }.sortedBy { it.dateKey }
}
