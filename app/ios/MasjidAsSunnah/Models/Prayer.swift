import Foundation

// MARK: - Sydney calendar

/// Every date computation in the app runs on the masjid's own time zone,
/// never the device's. Prayer days roll over at Sydney midnight.
enum Sydney {
    static let timeZone = TimeZone(identifier: "Australia/Sydney") ?? .current

    static var calendar: Calendar {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        calendar.locale = Locale(identifier: "en_AU")
        return calendar
    }

    /// `yyyy-MM-dd` for a given instant, in Sydney.
    static func key(for date: Date) -> String {
        let c = calendar.dateComponents([.year, .month, .day], from: date)
        return String(format: "%04d-%02d-%02d", c.year ?? 0, c.month ?? 0, c.day ?? 0)
    }

    /// Today's `yyyy-MM-dd` in Sydney.
    static var todayKey: String { key(for: Date()) }

    /// Wall-clock minutes past midnight in Sydney — the unit the countdown maths uses.
    static func minutesOfDay(_ date: Date) -> Int {
        let c = calendar.dateComponents([.hour, .minute], from: date)
        return (c.hour ?? 0) * 60 + (c.minute ?? 0)
    }

    /// 0 = Sunday … 6 = Saturday, matching JavaScript's `Date.getDay()`.
    static func weekdayIndex(_ date: Date) -> Int {
        calendar.component(.weekday, from: date) - 1
    }

    /// The instant of Sydney midnight for the day starting on `dateKey`.
    static func startOfDay(forKey key: String) -> Date? {
        let parts = key.split(separator: "-")
        guard parts.count == 3,
              let y = Int(parts[0]), let m = Int(parts[1]), let d = Int(parts[2])
        else { return nil }
        var c = DateComponents()
        c.year = y; c.month = m; c.day = d
        c.hour = 0; c.minute = 0; c.second = 0
        return calendar.date(from: c)
    }

    /// Adds whole days to a `yyyy-MM-dd` key.
    static func key(_ key: String, offsetBy days: Int) -> String? {
        guard let base = startOfDay(forKey: key) else { return nil }
        guard let next = calendar.date(byAdding: .day, value: days, to: base) else { return nil }
        return self.key(for: next)
    }

    /// Parses an ISO-8601 instant. Masjidbox returns offsets such as `+11:00`.
    static func parse(_ iso: String?) -> Date? {
        guard let iso, !iso.isEmpty else { return nil }
        return isoFormatter.date(from: iso) ?? fallbackFormatter.date(from: iso)
    }

    private static let isoFormatter: ISO8601DateFormatter = {
        let f = ISO8601DateFormatter()
        f.formatOptions = [.withInternetDateTime]
        return f
    }()

    private static let fallbackFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.timeZone = timeZone
        f.dateFormat = "yyyy-MM-dd'T'HH:mm:ssZ"
        return f
    }()
}

// MARK: - Prayers

/// One prayer row: athan and iqamah as absolute instants.
struct Prayer: Identifiable, Equatable {
    let key: String        // fajr | sunrise | dhuhr | jumuah | asr | maghrib | isha
    let name: String
    let arabic: String
    let athan: Date?
    let iqamah: Date?

    var id: String { key }

    /// True for the sunrise row, which is a marker rather than a prayed row.
    var isMarker: Bool { key == "sunrise" }

    var hasIqamah: Bool { iqamah != nil }
}

/// One day of the timetable.
struct DayEntry: Identifiable, Equatable {
    let dateKey: String          // "2026-11-21"
    let weekday: Int             // 0 = Sunday … 6 = Saturday
    let prayers: [Prayer]
    let hijriDay: Int
    let hijriMonthISO: String
    let hijriYear: Int

    var id: String { dateKey }

    var isFriday: Bool { weekday == 5 }

    var date: Date? { Sydney.startOfDay(forKey: dateKey) }

    func prayer(_ key: String) -> Prayer? { prayers.first { $0.key == key } }

    /// `hijri.day` and `hijri.month` arrive in Arabic, so English is composed
    /// from the Gregorian weekday plus the numeric Hijri parts.
    /// Example: `Saturday 11 Jumada al-Thani 1448 AH`.
    var hijriLine: String {
        guard let date else { return "" }
        let weekdayName = Self.weekdayNames[Sydney.weekdayIndex(date)]
        return "\(weekdayName) \(hijriDay) \(Self.englishMonth(hijriMonthISO)) \(hijriYear) AH"
    }

    /// `Saturday, 21st November 2026`
    var gregorianLine: String {
        guard let date else { return "" }
        let c = Sydney.calendar.dateComponents([.weekday, .day, .month, .year], from: date)
        let weekdayName = Self.weekdayNames[(c.weekday ?? 1) - 1]
        let monthName = Self.monthNames[(c.month ?? 1) - 1]
        return "\(weekdayName), \(Self.ordinal(c.day ?? 1)) \(monthName) \(c.year ?? 0)"
    }

    static let weekdayNames = [
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    ]

    static let monthNames = [
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    ]

    /// The website renders these two Hijri months in their more common English form.
    static func englishMonth(_ monthISO: String) -> String {
        switch monthISO {
        case "Jumada al-Akhira": return "Jumada al-Thani"
        case "Jumada al-Ula":    return "Jumada al-Awwal"
        default:                 return monthISO
        }
    }

    /// 1 → `1st`, 21 → `21st`, 11 → `11th`, 23 → `23rd`.
    static func ordinal(_ n: Int) -> String {
        let suffix: String
        switch (n % 100, n % 10) {
        case (11, _), (12, _), (13, _): suffix = "th"
        case (_, 1): suffix = "st"
        case (_, 2): suffix = "nd"
        case (_, 3): suffix = "rd"
        default:     suffix = "th"
        }
        return "\(n)\(suffix)"
    }
}

// MARK: - Wire format

struct MasjidboxResponse: Decodable {
    let name: String?
    let settings: MasjidboxSettings?
    let timetable: [RawDay]?
}

struct MasjidboxSettings: Decodable {
    let timezone: String?
    let ampm: Bool?
    let showIqamah: Bool?
}

struct RawDay: Decodable {
    let date: String?
    let fajr: String?
    let sunrise: String?
    let dhuhr: String?
    let asr: String?
    let maghrib: String?
    let isha: String?
    /// Only present when the requested window contains this day's Friday.
    let jumuah: [String]?
    let hijri: RawHijri?
    let iqamah: RawIqamah?
}

struct RawHijri: Decodable {
    let gregorian: String?
    let day: String?
    let dayOfMonth: Int?
    let month: String?
    let monthISO: String?
    let monthOfYear: Int?
    let year: Int?
}

struct RawIqamah: Decodable {
    let fajr: String?
    let dhuhr: String?
    let asr: String?
    let maghrib: String?
    let isha: String?
    let jumuah: [String]?
}

// MARK: - Building a day

enum DayBuilder {

    /// Mirrors `buildEntry()` in `web/src/lib/prayerTimes.js`, including the
    /// Friday Dhuhr → Jumuah substitution.
    static func build(_ raw: RawDay) -> DayEntry? {
        guard let iso = raw.date, let dayDate = Sydney.parse(iso) else { return nil }

        let dateKey = String(iso.prefix(10))
        let weekday = Sydney.weekdayIndex(dayDate)
        let isFriday = weekday == 5

        // Jumu'ah is only offered when the window actually contained a Friday.
        let jumuahAthan = isFriday ? Sydney.parse(raw.jumuah?.first) : nil
        let jumuahIqamah = isFriday
            ? (Sydney.parse(raw.iqamah?.jumuah?.first) ?? jumuahAthan)
            : nil

        let iq = raw.iqamah

        func row(_ key: String, _ name: String, _ arabic: String,
                 _ athan: String?, _ iqamah: String?) -> Prayer {
            Prayer(key: key, name: name, arabic: arabic,
                   athan: Sydney.parse(athan), iqamah: Sydney.parse(iqamah))
        }

        var prayers: [Prayer] = [
            row("fajr", "Fajr", "الفجر", raw.fajr, iq?.fajr),
            row("sunrise", "Shuruq", "الشروق", raw.sunrise, nil),
            isFriday && jumuahAthan != nil
                ? Prayer(key: "jumuah", name: "Jumuah", arabic: "الجمعة",
                         athan: jumuahAthan, iqamah: jumuahIqamah)
                : row("dhuhr", "Dhuhr", "الظهر", raw.dhuhr, iq?.dhuhr),
            row("asr", "Asr", "العصر", raw.asr, iq?.asr),
            row("maghrib", "Maghrib", "المغرب", raw.maghrib, iq?.maghrib),
            row("isha", "Isha", "العشاء", raw.isha, iq?.isha),
        ]

        // Defensive: drop any row with neither time (keeps the list tidy if the
        // API ever omits an iqamah for a prayer it does publish an athan for).
        prayers.removeAll { $0.athan == nil && $0.iqamah == nil }

        return DayEntry(
            dateKey: dateKey,
            weekday: weekday,
            prayers: prayers,
            hijriDay: raw.hijri?.dayOfMonth ?? 0,
            hijriMonthISO: raw.hijri?.monthISO ?? "",
            hijriYear: raw.hijri?.year ?? 0
        )
    }

    static func buildAll(_ raws: [RawDay]) -> [DayEntry] {
        raws.compactMap(build).sorted { $0.dateKey < $1.dateKey }
    }
}
