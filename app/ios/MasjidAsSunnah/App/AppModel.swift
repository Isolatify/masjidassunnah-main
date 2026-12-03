import Foundation
import SwiftUI

/// Global app state: owns the data, the clock, and the loading → home transition.
@MainActor
final class AppModel: ObservableObject {

    enum Phase: Equatable {
        case loading
        case ready
    }

    @Published private(set) var phase: Phase = .loading

    /// The selected tab. Kept here so any screen can hand off to another one
    /// (the Events CTA jumps to Prayer) without reaching into the tab view.
    @Published var tab: Tab = .home

    // Data -----------------------------------------------------------------
    @Published private(set) var days: [DayEntry] = []
    @Published private(set) var events: [EventDisplay] = []
    @Published private(set) var hadith: Hadith?

    // Status ----------------------------------------------------------------
    @Published private(set) var prayerNotice: String?
    @Published private(set) var eventsNotice: String?
    @Published private(set) var isRefreshing = false
    /// True once the first events response — success *or* failure — has come
    /// back, so the Events page knows the difference between "still loading"
    /// and "genuinely empty".
    @Published private(set) var eventsLoaded = false

    /// Drives every countdown. Advanced once a second while the app is visible.
    @Published private(set) var now = Date()

    /// Set by Settings; falls back to "User".
    @Published var displayName: String? {
        didSet {
            if let displayName, !displayName.isEmpty {
                UserDefaults.standard.set(displayName, forKey: Self.nameKey)
            } else {
                UserDefaults.standard.removeObject(forKey: Self.nameKey)
            }
        }
    }

    private static let nameKey = "profile.displayName"
    private var ticker: Task<Void, Never>?
    private var bootstrapped = false
    private var isPrefetching = false

    // MARK: - Lifecycle

    /// Called once from the root view.
    func bootstrap() async {
        guard !bootstrapped else { return }
        bootstrapped = true

        displayName = UserDefaults.standard.string(forKey: Self.nameKey)

        // 1. Paint immediately from disk — no spinner over data we already have.
        if let cached = PrayerService.shared.cachedDays(), !cached.isEmpty {
            days = cached
        }
        if let cached = EventsService.shared.cachedEvents(), !cached.isEmpty {
            events = cached
        }
        if let cached = HadithService.shared.cachedHadiths().first {
            hadith = cached
        }

        // 2. Reveal. With a cached payload on screen the app opens straight
        //    away and refreshes behind it, so a slow or dead network never
        //    holds the splash screen hostage. Without one we wait for the
        //    first response so the splash hands over to real content — never
        //    to a blank page.
        if !days.isEmpty || !events.isEmpty {
            try? await Task.sleep(nanoseconds: 320_000_000)
            withAnimation(Motion.easeOut(0.5)) { phase = .ready }
            startTicker()
            await refresh()
        } else {
            await refresh()
            try? await Task.sleep(nanoseconds: 600_000_000)
            withAnimation(Motion.easeOut(0.5)) { phase = .ready }
            startTicker()
        }
    }

    /// Pull-to-refresh and silent background refreshes.
    func refresh() async {
        guard !isRefreshing else { return }
        isRefreshing = true
        defer { isRefreshing = false }

        async let prayerLoad = PrayerService.shared.load()
        async let eventsLoad = EventsService.shared.load()
        async let hadithLoad = HadithService.shared.todaysHadith()

        let (prayer, eventResult, dailyHadith) = await (prayerLoad, eventsLoad, hadithLoad)

        if let loaded = prayer.value, !loaded.isEmpty {
            days = loaded
        }
        prayerNotice = prayer.error

        if let loaded = eventResult.value {
            events = Self.sortedEvents(loaded)
        }
        eventsNotice = eventResult.error
        eventsLoaded = true

        if let dailyHadith {
            hadith = dailyHadith
        }
    }

    // MARK: - Week prefetch

    /// Keeps at least two days of runway around `key`, fetching one extra week
    /// past whichever edge the user is approaching. This is what lets the
    /// Prayer page's day arrows keep going indefinitely while the data still
    /// arrives in weekly batches. Best-effort: a failure is silent, the arrows
    /// simply stay disabled until a later attempt succeeds.
    func prefetchWeekIfNeeded(near key: String) async {
        guard !isPrefetching, !days.isEmpty else { return }
        guard let first = days.first?.dateKey, let last = days.last?.dateKey else { return }

        let runway = 2
        let lowerEdge = Sydney.key(key, offsetBy: -runway)
        let upperEdge = Sydney.key(key, offsetBy: runway)

        // Nearing the oldest day → fetch the week before it. Nearing the
        // newest → fetch the week after it. The overlap day keeps the two
        // batches stitched together.
        var begin: String?
        if let lowerEdge, lowerEdge <= first {
            begin = Sydney.key(first, offsetBy: -7)
        } else if let upperEdge, upperEdge >= last {
            begin = last
        }
        guard let begin else { return }

        isPrefetching = true
        defer { isPrefetching = false }

        let fetched = await PrayerService.shared.fetchExtraWeek(begin: begin)
        guard !fetched.isEmpty else { return }

        var merged = Dictionary(uniqueKeysWithValues: days.map { ($0.dateKey, $0) })
        var added = false
        for day in fetched where merged[day.dateKey] == nil {
            merged[day.dateKey] = day
            added = true
        }
        guard added else { return }
        days = merged.values.sorted { $0.dateKey < $1.dateKey }
    }

    private static func sortedEvents(_ list: [EventDisplay]) -> [EventDisplay] {
        list.sorted { a, b in
            // "Soonest first", exactly like the website's upcoming tab.
            if a.isPast != b.isPast { return !a.isPast }
            return a.sortKey < b.sortKey
        }
    }

    // MARK: - Clock

    private func startTicker() {
        ticker?.cancel()
        ticker = Task { [weak self] in
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                guard let self, !Task.isCancelled else { return }
                self.now = Date()
            }
        }
    }

    deinit {
        ticker?.cancel()
    }

    // MARK: - Derived state

    var today: DayEntry? {
        let key = Sydney.key(for: now)
        return days.first { $0.dateKey == key } ?? days.first
    }

    var tomorrow: DayEntry? {
        guard let today else { return nil }
        let key = Sydney.key(today.dateKey, offsetBy: 1)
        return key.flatMap { k in days.first { $0.dateKey == k } }
    }

    var nextPrayer: Countdown.State? {
        Countdown.next(now: now, today: today, tomorrow: tomorrow)
    }

    /// The three nearest upcoming events for the Home screen.
    var upcomingEvents: [EventDisplay] {
        events.filter { !$0.isPast }.prefix(3).map { $0 }
    }

    /// `Salaam, ABDUL` — first name if we have one, otherwise "User".
    var greeting: String {
        "Salaam, \(firstName)"
    }

    /// The name stored in Settings, or "User". Deliberately never reads the
    /// address book: both platforms must greet identically, and the app asks
    /// for no permission it does not need.
    var firstName: String {
        if let name = displayName?.trimmingCharacters(in: .whitespaces), !name.isEmpty {
            return name
        }
        return "User"
    }
}
