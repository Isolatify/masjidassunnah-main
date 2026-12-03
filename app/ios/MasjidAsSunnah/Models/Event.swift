import Foundation

// MARK: - Wire format

/// One entry of an event's `dates_json` array (or a synthesised single entry
/// built from the event's top-level date columns).
struct DateSpec: Codable, Equatable {
    let date_start: String?
    let date_end: String?
    let date_type: String?
    let recurring_pattern: String?
    let weekdays: [String]?
    let display: String?
}

struct Event: Codable, Identifiable, Equatable {
    let id: String
    let title: String?
    let slug: String?
    let description: String?
    let status: String?
    let audience: [String]?
    let location: String?
    let cost: String?
    let imageUrl: String?
    let coverImage: String?
    let fullImage: String?
    let dateStart: String?
    let dateEnd: String?
    let dateType: String?
    let recurringPattern: String?
    let datesJson: [DateSpec]?
    let formId: String?
    let registerUrl: String?
    let createdAt: String?

    private enum CodingKeys: String, CodingKey {
        case id, title, slug, description, status, audience, location, cost
        case imageUrl = "image_url"
        case coverImage = "cover_image"
        case fullImage = "full_image"
        case dateStart = "date_start"
        case dateEnd = "date_end"
        case dateType = "date_type"
        case recurringPattern = "recurring_pattern"
        case datesJson = "dates_json"
        case formId = "form_id"
        case registerUrl = "register_url"
        case createdAt = "created_at"
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        // Supabase ids are UUIDs; some fixtures use plain strings. Accept both,
        // and never fail the whole list because one row is odd.
        if let s = try? c.decode(String.self, forKey: .id) {
            id = s
        } else if let n = try? c.decode(Int.self, forKey: .id) {
            id = String(n)
        } else {
            id = ""
        }
        title = try? c.decodeIfPresent(String.self, forKey: .title)
        slug = try? c.decodeIfPresent(String.self, forKey: .slug)
        description = try? c.decodeIfPresent(String.self, forKey: .description)
        status = try? c.decodeIfPresent(String.self, forKey: .status)
        audience = (try? c.decodeIfPresent([String].self, forKey: .audience)) ?? nil
        location = try? c.decodeIfPresent(String.self, forKey: .location)
        cost = try? c.decodeIfPresent(String.self, forKey: .cost)
        imageUrl = try? c.decodeIfPresent(String.self, forKey: .imageUrl)
        coverImage = try? c.decodeIfPresent(String.self, forKey: .coverImage)
        fullImage = try? c.decodeIfPresent(String.self, forKey: .fullImage)
        dateStart = try? c.decodeIfPresent(String.self, forKey: .dateStart)
        dateEnd = try? c.decodeIfPresent(String.self, forKey: .dateEnd)
        dateType = try? c.decodeIfPresent(String.self, forKey: .dateType)
        recurringPattern = try? c.decodeIfPresent(String.self, forKey: .recurringPattern)
        datesJson = (try? c.decodeIfPresent([DateSpec].self, forKey: .datesJson)) ?? nil
        formId = try? c.decodeIfPresent(String.self, forKey: .formId)
        registerUrl = try? c.decodeIfPresent(String.self, forKey: .registerUrl)
        createdAt = try? c.decodeIfPresent(String.self, forKey: .createdAt)
    }

    func encode(to encoder: Encoder) throws {
        var c = encoder.container(keyedBy: CodingKeys.self)
        try c.encode(id, forKey: .id)
        try c.encodeIfPresent(title, forKey: .title)
        try c.encodeIfPresent(slug, forKey: .slug)
        try c.encodeIfPresent(description, forKey: .description)
        try c.encodeIfPresent(status, forKey: .status)
        try c.encodeIfPresent(audience, forKey: .audience)
        try c.encodeIfPresent(location, forKey: .location)
        try c.encodeIfPresent(cost, forKey: .cost)
        try c.encodeIfPresent(imageUrl, forKey: .imageUrl)
        try c.encodeIfPresent(coverImage, forKey: .coverImage)
        try c.encodeIfPresent(fullImage, forKey: .fullImage)
        try c.encodeIfPresent(dateStart, forKey: .dateStart)
        try c.encodeIfPresent(dateEnd, forKey: .dateEnd)
        try c.encodeIfPresent(dateType, forKey: .dateType)
        try c.encodeIfPresent(recurringPattern, forKey: .recurringPattern)
        try c.encodeIfPresent(datesJson, forKey: .datesJson)
        try c.encodeIfPresent(formId, forKey: .formId)
        try c.encodeIfPresent(registerUrl, forKey: .registerUrl)
        try c.encodeIfPresent(createdAt, forKey: .createdAt)
    }

    init(id: String, title: String?, slug: String?, description: String?,
         status: String?, audience: [String]?, location: String?, cost: String?,
         imageUrl: String?, coverImage: String?, fullImage: String?,
         dateStart: String?, dateEnd: String?, dateType: String?,
         recurringPattern: String?, datesJson: [DateSpec]?,
         formId: String?, registerUrl: String?, createdAt: String?) {
        self.id = id
        self.title = title
        self.slug = slug
        self.description = description
        self.status = status
        self.audience = audience
        self.location = location
        self.cost = cost
        self.imageUrl = imageUrl
        self.coverImage = coverImage
        self.fullImage = fullImage
        self.dateStart = dateStart
        self.dateEnd = dateEnd
        self.dateType = dateType
        self.recurringPattern = recurringPattern
        self.datesJson = datesJson
        self.formId = formId
        self.registerUrl = registerUrl
        self.createdAt = createdAt
    }
}

// MARK: - Occurrence expansion

/// Ported from `web/src/lib/eventTime.js` — expands date ranges and recurring
/// patterns into the concrete days an event is active.
enum EventTime {
    private static let weekdayToIndex: [String: Int] = [
        "Sun": 0, "Mon": 1, "Tue": 2, "Wed": 3, "Thu": 4, "Fri": 5, "Sat": 6
    ]

    private static let recurBackDays = 366
    private static let recurFwdDays = 366
    private static let maxRangeDays = 62
    private static let maxRecurringDays = 400

    private static let dayFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_AU")
        f.timeZone = Sydney.timeZone
        f.dateFormat = "yyyy-MM-dd"
        return f
    }()

    private static let weekdayFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_AU")
        f.timeZone = Sydney.timeZone
        f.dateFormat = "EEEE"
        return f
    }()

    /// `2026-11-21` → Sydney noon on that day.
    static func parseDay(_ str: String?) -> Date? {
        guard let str, !str.isEmpty else { return nil }
        return dayFormatter.date(from: str)
    }

    static func ymd(_ date: Date) -> String {
        dayFormatter.string(from: date)
    }

    static func isRecurring(_ ev: Event) -> Bool {
        ev.dateType == "recurring" || (ev.recurringPattern?.isEmpty == false)
    }

    /// Human label for a recurrence: `Every Saturday`, `Daily`, `Monthly`, …
    static func recurringLabel(pattern: String?, dateType: String?,
                              dateStart: String?, weekdays: [String]?) -> String? {
        let p: String? = recurringPattern(pattern, dateType: dateType, weekdays: weekdays)
        guard let p else { return nil }
        switch p {
        case "daily":   return "Daily"
        case "monthly": return "Monthly"
        case "yearly":  return "Yearly"
        case "weekly":
            if let start = parseDay(dateStart) {
                return "Every \(weekdayFormatter.string(from: start))"
            }
            return "Weekly"
        case "custom":
            if let weekdays, !weekdays.isEmpty {
                return "Every \(weekdays.joined(separator: ", "))"
            }
            return "Weekly"
        default:
            return p
        }
    }

    private static func recurringPattern(_ pattern: String?, dateType: String?,
                                         weekdays: [String]?) -> String? {
        if let pattern, !pattern.isEmpty { return pattern }
        guard dateType == "recurring" else { return nil }
        return (weekdays?.isEmpty == false) ? "custom" : "weekly"
    }

    static func recurringLabel(for ev: Event, first: DateSpec? = nil) -> String? {
        recurringLabel(pattern: ev.recurringPattern,
                       dateType: ev.dateType,
                       dateStart: first?.date_start ?? ev.dateStart,
                       weekdays: first?.weekdays)
    }

    /// `dates_json`, or the event's top-level columns as a single entry.
    static func effectiveEntries(_ ev: Event) -> [DateSpec] {
        if let list = ev.datesJson?.filter({ $0.date_start != nil }), !list.isEmpty {
            return list
        }
        if ev.dateStart != nil {
            return [DateSpec(date_start: ev.dateStart,
                             date_end: ev.dateEnd,
                             date_type: ev.dateType,
                             recurring_pattern: ev.recurringPattern,
                             weekdays: nil,
                             display: nil)]
        }
        return []
    }

    private static func addDays(_ date: Date, _ n: Int) -> Date {
        Sydney.calendar.date(byAdding: .day, value: n, to: date) ?? date
    }

    /// Every day a simple start–end span covers.
    private static func expandSpan(_ spec: DateSpec) -> [Date] {
        guard let start = parseDay(spec.date_start) else { return [] }
        var end = start
        if let e = spec.date_end, e != spec.date_start,
           let parsed = parseDay(e) {
            end = parsed
        }
        var out: [Date] = []
        var cursor = start
        var guardCount = 0
        while cursor <= end && guardCount < maxRangeDays {
            out.append(cursor)
            cursor = addDays(cursor, 1)
            guardCount += 1
        }
        return out
    }

    private static func expandRecurring(_ spec: DateSpec, today: Date) -> [Date] {
        guard let start = parseDay(spec.date_start) else { return [] }
        var pattern = recurringPattern(spec.recurring_pattern,
                                      dateType: spec.date_type,
                                      weekdays: spec.weekdays)
        guard let pattern else { return [] }
        if pattern == "custom" && (spec.weekdays?.isEmpty ?? true) { pattern = "weekly" }

        let t0 = Sydney.calendar.date(
            from: Sydney.calendar.dateComponents([.year, .month, .day], from: today)
        ) ?? today

        let windowStart = addDays(t0, -recurBackDays)
        var windowEnd = addDays(t0, recurFwdDays)

        var from = start > windowStart ? start : windowStart
        var to = windowEnd
        if let entryEnd = parseDay(spec.date_end), entryEnd < to { to = entryEnd }
        guard from <= to else { return [] }

        var out: [Date] = []
        func push(_ d: Date) {
            guard out.count < maxRecurringDays, d >= from, d <= to else { return }
            out.append(d)
        }

        switch pattern {
        case "custom":
            guard let weekdays = spec.weekdays, !weekdays.isEmpty else { return [] }
            let wanted = Set(weekdays.compactMap { weekdayToIndex[$0] })
            var cursor = from
            var guardCount = 0
            let limit = recurBackDays + recurFwdDays + 2
            while cursor <= to, guardCount < limit, out.count < maxRecurringDays {
                if wanted.contains(Sydney.weekdayIndex(cursor)) { push(cursor) }
                cursor = addDays(cursor, 1)
                guardCount += 1
            }
            return out

        case "daily":
            var cursor = from
            while cursor <= to, out.count < maxRecurringDays {
                push(cursor)
                cursor = addDays(cursor, 1)
            }
            return out

        case "weekly":
            // Weekly cadence stays aligned to the original start date.
            let diffDays = Int(from.timeIntervalSince(start) / 86400)
            let k = max(0, Int(ceil(Double(diffDays) / 7.0)))
            var cursor = addDays(start, 7 * k)
            while cursor <= to, out.count < maxRecurringDays {
                push(cursor)
                cursor = addDays(cursor, 7)
            }
            return out

        case "monthly":
            let dom = Sydney.calendar.component(.day, from: start)
            var cursor = start
            var guardCount = 0
            while cursor <= to, guardCount < 800 {
                if out.count < maxRecurringDays { push(cursor) }
                let comps = Sydney.calendar.dateComponents([.year, .month], from: cursor)
                let y = comps.year ?? 0
                let m = comps.month ?? 1
                let dim = daysInMonth(year: y, month: m)
                var next = DateComponents()
                next.year = y; next.month = m; next.day = min(dom, dim)
                next.hour = 12
                guard let n = Sydney.calendar.date(from: next) else { break }
                cursor = n
                guardCount += 1
            }
            return out

        case "yearly":
            var cursor = start
            var guardCount = 0
            while cursor <= to, guardCount < 200 {
                if out.count < maxRecurringDays { push(cursor) }
                let comps = Sydney.calendar.dateComponents([.year, .month], from: cursor)
                let y = (comps.year ?? 0) + 1
                let m = Sydney.calendar.component(.month, from: start)
                let dim = daysInMonth(year: y, month: m)
                var next = DateComponents()
                next.year = y; next.month = m
                next.day = min(Sydney.calendar.component(.day, from: start), dim)
                next.hour = 12
                guard let n = Sydney.calendar.date(from: next) else { break }
                cursor = n
                guardCount += 1
            }
            return out

        default:
            return []
        }
    }

    private static func daysInMonth(year: Int, month: Int) -> Int {
        var comps = DateComponents()
        comps.year = year; comps.month = month; comps.day = 1
        guard let first = Sydney.calendar.date(from: comps),
              let range = Sydney.calendar.range(of: .day, in: .month, for: first)
        else { return 30 }
        return range.count
    }

    static func occurrences(_ ev: Event, today: Date = Date()) -> [Date] {
        var out: [Date] = []
        for spec in effectiveEntries(ev) {
            let days = isRecurring(ev)
                ? expandRecurring(spec, today: today)
                : expandSpan(spec)
            out.append(contentsOf: days)
        }
        return out
    }
}
