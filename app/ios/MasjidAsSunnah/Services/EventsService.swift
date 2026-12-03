import Foundation

/// Fetches the masjid's published events from the same Supabase table the
/// website reads, so the app and the site can never drift apart.
final class EventsService {
    static let shared = EventsService()

    static let supabaseURL = "https://thhsnrnecsybbrskocwf.supabase.co"
    static let anonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRoaHNucm5lY3N5YmJyc2tvY3dmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODkxNzA1OTIsImV4cCI6MjEwNDc0NjU5Mn0.pC1CjR3tqSQ2-_uvJeKMvAE1c8qLFpxmBPDT5TEEFn4"

    private static let cacheName = "events"
    private let session: URLSession

    private init() {
        let config = URLSessionConfiguration.ephemeral
        config.timeoutIntervalForRequest = 20
        config.timeoutIntervalForResource = 40
        session = URLSession(configuration: config)
    }

    func cachedEvents() -> [EventDisplay]? {
        let stored = DiskCache.read([Event].self, from: Self.cacheName)
        guard let stored else { return nil }
        return stored.map { EventDisplay.decorate($0) }
    }

    /// Serves the cached list immediately, then refreshes from Supabase.
    func load() async -> LoadOutcome<[EventDisplay]> {
        let cached = cachedEvents()

        do {
            let events = try await fetch()
            DiskCache.write(events, to: Self.cacheName)
            return LoadOutcome(value: events.map { EventDisplay.decorate($0) },
                               refreshed: true, error: nil)
        } catch {
            return LoadOutcome(value: cached, refreshed: false,
                               error: Self.message(for: error))
        }
    }

    private struct Rows: Decodable {
        let events: [Event]?
    }

    private func fetch() async throws -> [Event] {
        var components = URLComponents(string: "\(Self.supabaseURL)/rest/v1/events")!
        components.queryItems = [
            URLQueryItem(name: "select", value: "*"),
            URLQueryItem(name: "status", value: "eq.published"),
            URLQueryItem(name: "order", value: "date_start.desc"),
        ]
        guard let url = components.url else { throw URLError(.badURL) }

        var request = URLRequest(url: url)
        request.setValue(Self.anonKey, forHTTPHeaderField: "apikey")
        request.setValue("Bearer \(Self.anonKey)", forHTTPHeaderField: "Authorization")
        request.setValue("application/json", forHTTPHeaderField: "Accept")

        let (data, response) = try await session.data(for: request)
        guard let http = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        guard (200..<300).contains(http.statusCode) else {
            throw URLError(.init(code: .badServerResponse,
                                 userInfo: [NSLocalizedDescriptionKey:
                                    "Events service returned \(http.statusCode)."]))
        }

        // PostgREST returns a bare JSON array.
        let decoder = JSONDecoder()
        if let rows = try? decoder.decode([Event].self, from: data) {
            return rows
        }
        if let wrapped = try? decoder.decode(Rows.self, from: data), let rows = wrapped.events {
            return rows
        }
        throw URLError(.cannotDecodeContentData)
    }

    private static func message(for error: Error) -> String {
        if let urlError = error as? URLError {
            switch urlError.code {
            case .notConnectedToInternet, .networkConnectionLost, .timedOut:
                return "You're offline. Showing the last saved events."
            case .badServerResponse:
                return urlError.localizedDescription
            default:
                return "Couldn't reach the events service."
            }
        }
        return "Couldn't read the events."
    }
}
