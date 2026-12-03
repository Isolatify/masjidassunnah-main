import Foundation

/// An event decorated with everything the UI needs: its expanded occurrence
/// dates, whether it has already passed, and the derived labels.
///
/// Mirrors `decorate()` in `web/src/pages/EventsPage.jsx`.
struct EventDisplay: Identifiable, Equatable {
    let event: Event
    /// Every concrete day the event is active, ascending.
    let occurrences: [Date]
    /// The nearest occurrence from today onwards (nil when everything has passed).
    let nextDate: Date?
    /// The most recent occurrence before today.
    let lastDate: Date?
    let isPast: Bool
    let createdKey: String

    var id: String { event.id }
    var title: String { event.title ?? "Untitled event" }
    var slug: String? { event.slug }
    var location: String? { event.location }
    var description: String? { event.description }

    var imageUrl: String? {
        event.fullImage ?? event.coverImage ?? event.imageUrl
    }

    /// Events page sorts "soonest first" on this; nil sorts last.
    var sortKey: Date { nextDate ?? .distantFuture }

    // MARK: - Labels

    /// `21 Nov 2026`, a range, or a recurrence phrase — exactly as the website shows it.
    var displayDate: String {
        let first = event.datesJson?.first

        if let display = first?.display {
            if let label = EventTime.recurringLabel(for: event, first: first) {
                return "\(display) · \(label)"
            }
            return display
        }

        if EventTime.isRecurring(event),
           let label = EventTime.recurringLabel(for: event, first: first) {
            return label
        }

        if let end = event.dateEnd, end != event.dateStart, let start = event.dateStart {
            return "\(Self.shortDate(start)) – \(Self.shortDate(end))"
        }
        return Self.shortDate(event.dateStart)
    }

    /// The pill that sits over the card image.
    var badge: Badge {
        let audience = event.audience ?? []
        if audience.isEmpty || audience.contains("All") {
            return Badge(label: "Open to all", tone: .neutral)
        }
        if audience.count == 1 {
            return Badge(label: "\(audience[0]) only", tone: Badge.tone(for: audience[0]))
        }
        return Badge(label: audience.joined(separator: " & "), tone: .neutral)
    }

    /// Only a registration button ever leaves the app.
    var hasRegisterOption: Bool {
        !(event.formId?.isEmpty ?? true) || !(event.registerUrl?.isEmpty ?? true)
    }

    var isFree: Bool {
        guard let cost = event.cost?.trimmingCharacters(in: .whitespaces),
              !cost.isEmpty else { return true }
        return cost.lowercased() == "free"
    }

    /// Where the Register button goes: the website's own registration flow,
    /// opened in an in-app browser.
    var registrationURL: URL? {
        if !(event.formId?.isEmpty ?? true), let slug = event.slug, !slug.isEmpty {
            return URL(string: "https://masjidassunnah.vercel.app/events/\(slug)/register")
        }
        if let raw = event.registerUrl, let url = URL(string: raw), !raw.isEmpty {
            return url
        }
        return nil
    }

    /// The detail page, also opened in the browser — the app has no webview.
    var detailURL: URL? {
        guard let slug = event.slug, !slug.isEmpty else { return nil }
        return URL(string: "https://masjidassunnah.vercel.app/events/\(slug)")
    }

    // MARK: - Badge

    struct Badge: Equatable {
        enum Tone: Equatable {
            case neutral, brothers, sisters, youth, children
        }

        let label: String
        let tone: Tone

        static func tone(for audience: String) -> Tone {
            switch audience {
            case "Brothers":  return .brothers
            case "Sisters":   return .sisters
            case "Youth":     return .youth
            case "Children":  return .children
            default:          return .neutral
            }
        }
    }

    // MARK: - Construction

    /// Mirrors `decorate()`: expands occurrences and derives past/upcoming state.
    static func decorate(_ event: Event, now: Date = Date()) -> EventDisplay {
        let calendar = Sydney.calendar
        let todayStart = calendar.date(
            from: calendar.dateComponents([.year, .month, .day], from: now)
        ) ?? now

        let days = EventTime.occurrences(event, today: now).sorted()
        let upcoming = days.filter { $0 >= todayStart }
        let past = days.filter { $0 < todayStart }

        return EventDisplay(
            event: event,
            occurrences: days,
            nextDate: upcoming.min(),
            lastDate: past.max(),
            isPast: !days.isEmpty && upcoming.isEmpty,
            createdKey: event.createdAt ?? event.dateStart ?? ""
        )
    }

    // MARK: - Formatters

    private static let shortDateFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_AU")
        f.timeZone = Sydney.timeZone
        f.dateFormat = "d MMM yyyy"
        return f
    }()

    private static func shortDate(_ iso: String?) -> String {
        guard let iso, let d = EventTime.parseDay(iso) else { return "" }
        return shortDateFormatter.string(from: d)
    }
}
