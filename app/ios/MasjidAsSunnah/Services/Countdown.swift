import Foundation

/// The countdown engine behind the Next Prayer card.
///
/// Ported from `getNextPrayer()` in `web/src/lib/prayerTimes.js`:
/// counts down to the athan, switches to a clearly labelled iqamah countdown once
/// the athan has passed, then rolls to the next prayer — the following day's Fajr
/// when the day is done.
enum Countdown {

    enum Phase: Equatable {
        case athan
        case iqamah

        /// "Iqamah in" / "Fajr in" — the label that makes the switch explicit.
        func label(for prayerName: String) -> String {
            switch self {
            case .athan: return "\(prayerName) in"
            case .iqamah: return "Iqamah in"
            }
        }
    }

    struct State: Equatable {
        let prayer: Prayer
        let phase: Phase
        /// The instant being counted down to.
        let target: Date
        /// True when the countdown has rolled past midnight into tomorrow's Fajr.
        let isNextDay: Bool

        var label: String { phase.label(for: prayer.name) }

        /// The row the timetable should highlight.
        var highlightedKey: String { prayer.key }

        static func == (lhs: State, rhs: State) -> Bool {
            lhs.prayer == rhs.prayer && lhs.phase == rhs.phase
                && lhs.target == rhs.target && lhs.isNextDay == rhs.isNextDay
        }
    }

    // MARK: - Resolution

    /// - Parameters:
    ///   - now: the current instant.
    ///   - today: today's timetable in Sydney.
    ///   - tomorrow: tomorrow's, used to roll over after Isha.
    static func next(now: Date, today: DayEntry?, tomorrow: DayEntry?) -> State? {
        guard let today else { return nil }

        let nowMinutes = Sydney.minutesOfDay(now)

        // Sunrise is a marker, not a prayed row, so it never enters the rotation.
        let ordered = today.prayers.filter { !$0.isMarker && $0.hasIqamah }

        for prayer in ordered {
            guard let iqamah = prayer.iqamah else { continue }
            let iqamahMinutes = Sydney.minutesOfDay(iqamah)
            guard nowMinutes < iqamahMinutes else { continue }

            if let athan = prayer.athan, nowMinutes < Sydney.minutesOfDay(athan) {
                return State(prayer: prayer, phase: .athan,
                             target: athan, isNextDay: false)
            }
            return State(prayer: prayer, phase: .iqamah,
                         target: iqamah, isNextDay: false)
        }

        // The day is finished — roll to tomorrow's Fajr.
        if let tomorrowFajr = tomorrow?.prayer("fajr"), let athan = tomorrowFajr.athan {
            return State(prayer: tomorrowFajr, phase: .athan,
                         target: athan, isNextDay: true)
        }
        return nil
    }

    /// Looks up one day's timetable by `yyyy-MM-dd`.
    static func day(forKey key: String, in days: [DayEntry]) -> DayEntry? {
        days.first { $0.dateKey == key }
    }

    /// Today and tomorrow in one call — the pair the Home card needs.
    static func pair(in days: [DayEntry], now: Date = Date()) -> (today: DayEntry?, tomorrow: DayEntry?) {
        let todayKey = Sydney.key(for: now)
        let tomorrowKey = Sydney.key(todayKey, offsetBy: 1)
        return (day(forKey: todayKey, in: days),
                tomorrowKey.flatMap { day(forKey: $0, in: days) })
    }

    // MARK: - Display

    struct Parts: Equatable {
        let hours: Int
        let minutes: Int
        let seconds: Int
        let isNegative: Bool
    }

    static func parts(to target: Date, now: Date = Date()) -> Parts {
        let delta = Int(target.timeIntervalSince(now))
        let clamped = max(0, delta)
        return Parts(
            hours: clamped / 3600,
            minutes: (clamped % 3600) / 60,
            seconds: clamped % 60,
            isNegative: delta < 0
        )
    }

    static func pad(_ n: Int) -> String {
        String(format: "%02d", max(0, n))
    }

    /// `02:14:30` — the same spoken-aloud rhythm as the masjid's own display board.
    static func clockString(to target: Date, now: Date = Date()) -> String {
        let p = parts(to: target, now: now)
        return "\(pad(p.hours)):\(pad(p.minutes)):\(pad(p.seconds))"
    }

    /// `2h 14m 30s` — used where a spelled-out form reads better than a clock.
    static func durationString(to target: Date, now: Date = Date()) -> String {
        let p = parts(to: target, now: now)
        if p.hours > 0 { return "\(p.hours)h \(pad(p.minutes))m \(pad(p.seconds))s" }
        if p.minutes > 0 { return "\(p.minutes)m \(pad(p.seconds))s" }
        return "\(p.seconds)s"
    }
}

// MARK: - Time formatting

enum TimeFormat {
    private static let formatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.timeZone = Sydney.timeZone
        f.dateFormat = "h:mm a"
        return f
    }()

    /// `4:13 AM` — matches the website's `fmtTime()` output.
    static func string(_ date: Date?) -> String {
        guard let date else { return "--" }
        return formatter.string(from: date).uppercased()
    }

    static func string(_ iso: String?) -> String {
        string(Sydney.parse(iso))
    }
}
