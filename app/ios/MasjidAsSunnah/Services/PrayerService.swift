import Foundation

/// The result of a load: `cached` is what the UI should already be showing,
/// `fresh` is whether a network refresh succeeded, `error` explains a failure
/// that still has cached data behind it.
struct LoadOutcome<Value> {
    let value: Value?
    let refreshed: Bool
    let error: String?

    static func cached(_ value: Value?) -> LoadOutcome {
        LoadOutcome(value: value, refreshed: false, error: nil)
    }
}

/// Fetches, parses and caches the Masjidbox timetable.
///
/// Two 7-day windows are requested — the past week and the coming week — because a
/// 7-day span always contains a Friday, and Masjidbox only emits the `jumuah` field
/// when the requested window includes one.
final class PrayerService {
    static let shared = PrayerService()

    static let apiURL = "https://api.masjidbox.com/1.0/masjidbox/landing/athany/masjidassunnah"
    static let apiKey = "JejYcMS7hsOsZTPDk2ZhKOAlW9IyQ6Px"

    private static let cacheName = "prayer-days"
    private let session: URLSession

    private init() {
        let config = URLSessionConfiguration.ephemeral
        config.timeoutIntervalForRequest = 20
        config.timeoutIntervalForResource = 40
        config.requestCachePolicy = .reloadRevalidatingCacheData
        session = URLSession(configuration: config)
    }

    /// The cached timetable, if one has ever been written.
    func cachedDays() -> [DayEntry]? {
        DiskCache.read([DayEntry].self, from: Self.cacheName)
    }

    /// One extra week on demand, for the Prayer page's edge prefetching.
    /// Best-effort: returns `[]` rather than throwing, because prefetching
    /// must never surface an error to the user.
    func fetchExtraWeek(begin: String) async -> [DayEntry] {
        (try? await request(begin: begin, days: 7)) ?? []
    }

    /// Serves cached data immediately, then refreshes from the network.
    func load() async -> LoadOutcome<[DayEntry]> {
        let cached = cachedDays()

        do {
            let fresh = try await fetchWindow()
            let pruned = Self.prune(fresh)
            DiskCache.write(pruned, to: Self.cacheName)
            return LoadOutcome(value: pruned, refreshed: true, error: nil)
        } catch {
            return LoadOutcome(value: cached, refreshed: false,
                               error: Self.message(for: error))
        }
    }

    // MARK: - Networking

    private struct Window: Decodable {
        let timetable: [RawDay]?
    }

    private func fetchWindow() async throws -> [DayEntry] {
        let todayKey = Sydney.todayKey
        guard let pastKey = Sydney.key(todayKey, offsetBy: -6) else {
            throw URLError(.badURL)
        }

        async let past = self.request(begin: pastKey, days: 7)
        async let future = self.request(begin: nil, days: 7)

        var merged: [String: DayEntry] = [:]
        for entry in try await past { merged[entry.dateKey] = entry }
        for entry in try await future where merged[entry.dateKey] == nil {
            merged[entry.dateKey] = entry
        }

        let sorted = merged.values.sorted { $0.dateKey < $1.dateKey }
        guard !sorted.isEmpty else { throw URLError(.cannotDecodeContentData) }
        return sorted
    }

    private func request(begin: String?, days: Int) async throws -> [DayEntry] {
        var components = URLComponents(string: Self.apiURL)!
        var items = [
            URLQueryItem(name: "get", value: "at"),
            URLQueryItem(name: "days", value: String(days)),
        ]
        if let begin { items.append(URLQueryItem(name: "begin", value: begin)) }
        components.queryItems = items

        guard let url = components.url else { throw URLError(.badURL) }

        var request = URLRequest(url: url)
        request.setValue(Self.apiKey, forHTTPHeaderField: "apikey")
        request.setValue("application/json", forHTTPHeaderField: "Accept")

        let (data, response) = try await session.data(for: request)
        guard let http = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        guard (200..<300).contains(http.statusCode) else {
            throw URLError(.init(code: .badServerResponse,
                                 userInfo: [NSLocalizedDescriptionKey:
                                    "Timetable service returned \(http.statusCode)."]))
        }

        let decoded = try JSONDecoder().decode(Window.self, from: data)
        return DayBuilder.buildAll(decoded.timetable ?? [])
    }

    // MARK: - Cache hygiene

    /// Keeps a two-week window centred on today so the cache cannot grow forever
    /// while still covering navigation in both directions.
    private static func prune(_ days: [DayEntry]) -> [DayEntry] {
        guard let first = days.first?.dateKey,
              let last = days.last?.dateKey else { return days }

        let lowerBound = Sydney.key(Sydney.todayKey, offsetBy: -7) ?? first
        let upperBound = Sydney.key(Sydney.todayKey, offsetBy: 14) ?? last
        return days.filter { $0.dateKey >= lowerBound && $0.dateKey <= upperBound }
    }

    private static func message(for error: Error) -> String {
        if let urlError = error as? URLError {
            switch urlError.code {
            case .notConnectedToInternet, .networkConnectionLost, .timedOut:
                return "You're offline. Showing the last saved prayer times."
            case .badServerResponse:
                return urlError.localizedDescription
            default:
                return "Couldn't reach the prayer time service."
            }
        }
        return "Couldn't read the prayer times."
    }
}
