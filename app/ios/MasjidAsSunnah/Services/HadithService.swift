import Foundation

/// One hadith, resolved for a specific Sydney day.
struct Hadith: Codable, Equatable {
    /// The Sydney `yyyy-MM-dd` this was chosen for.
    let dayKey: String
    /// `The Messenger of Allah (ﷺ) said:`
    let attribution: String
    /// The saying itself, with any leading narrator chain removed.
    let text: String
    /// `Sahih al-Bukhari 1234`
    let citation: String
    let collection: String
    let number: Int
}

/// Hadith of the Day.
///
/// Uses `fawazahmed0/hadith-api`, which serves a **single** hadith per request at
/// `/editions/<collection>/<number>.json` — a payload of a few hundred bytes rather
/// than a whole collection. The collection and number are derived deterministically
/// from the Sydney date, so the same hadith shows all day and only changes on
/// rollover, and the choice is reproducible without storing anything.
final class HadithService {
    static let shared = HadithService()

    private static let base = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions"
    private static let cacheName = "hadith"

    private let session: URLSession
    private let lock = NSLock()
    private var inFlight: [String: Hadith] = [:]

    private init() {
        let config = URLSessionConfiguration.ephemeral
        config.timeoutIntervalForRequest = 15
        config.timeoutIntervalForResource = 30
        session = URLSession(configuration: config)
    }

    // MARK: - Collections

    /// Bukhari carries thousands of entries, so daily rotation stays fresh for
    /// decades; Qudsi is the guaranteed non-empty fallback.
    private struct Collection {
        let slug: String
        let citationName: String
        let upperBound: Int

        func url(for number: Int) -> URL? {
            URL(string: "\(HadithService.base)/\(slug)/\(number).json")
        }
    }

    private static let primary = Collection(slug: "eng-bukhari",
                                            citationName: "Sahih al-Bukhari",
                                            upperBound: 7563)
    private static let fallback = Collection(slug: "eng-qudsi",
                                             citationName: "Forty Hadith Qudsi",
                                             upperBound: 40)

    // MARK: - Selection

    /// DJB2 over the date key: stable, well-distributed, and identical on both platforms.
    private static func hash(_ string: String) -> UInt64 {
        var h: UInt64 = 5381
        for scalar in string.unicodeScalars {
            h = (h &* 33) &+ UInt64(scalar.value)
        }
        return h
    }

    /// Today's hadith: from cache when the date matches, otherwise fetched.
    func todaysHadith() async -> Hadith? {
        let dayKey = Sydney.todayKey

        if let cached = cachedHadiths().first(where: { $0.dayKey == dayKey }) {
            return cached
        }

        let seed = Self.hash(dayKey)
        let primaryNumber = 1 + Int(seed % UInt64(Self.primary.upperBound))
        let fallbackNumber = 1 + Int((seed >> 16) % UInt64(Self.fallback.upperBound))

        if let hadith = await fetch(Self.primary, number: primaryNumber, dayKey: dayKey) {
            return store(hadith)
        }
        if let hadith = await fetch(Self.fallback, number: fallbackNumber, dayKey: dayKey) {
            return store(hadith)
        }
        return cachedHadiths().first
    }

    // MARK: - Networking

    private struct Payload: Decodable {
        struct Item: Decodable {
            let hadithnumber: Int?
            let text: String?
        }
        let hadiths: [Item]?
    }

    private func fetch(_ collection: Collection, number: Int,
                       dayKey: String) async -> Hadith? {
        guard let url = collection.url(for: number) else { return nil }

        var request = URLRequest(url: url)
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        request.cachePolicy = .returnCacheDataElseLoad

        guard let (data, _) = try? await session.data(for: request) else { return nil }
        guard let payload = try? JSONDecoder().decode(Payload.self, from: data) else { return nil }

        let raw = payload.hadiths?.first?.text?
            .trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        guard !raw.isEmpty else { return nil }

        return Hadith(
            dayKey: dayKey,
            attribution: "The Messenger of Allah (ﷺ) said:",
            text: Self.clean(raw),
            citation: "\(collection.citationName) \(number)",
            collection: collection.slug,
            number: number
        )
    }

    // MARK: - Text shaping

    /// The source texts open with a narrator chain. The card already states who is
    /// speaking, so the chain is lifted off the front — but only when an unambiguous
    /// pattern matches, so nothing is ever mangled.
    static func clean(_ input: String) -> String {
        var text = input.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return input }

        // "Narrated 'Umar bin Al-Khattab: …" → "…"
        if let r = text.range(of: "^Narrated\\s+[^:]+:\\s*",
                              options: [.regularExpression, .dotMatchesLineSeparators]) {
            text = String(text[r.upperBound...])
        }

        // "On the authority of … (ﷺ) said: …" → "…"
        if let r = text.range(of: "^On the authority of.*?\\(ﷺ\\)\\s*said:\\s*",
                              options: [.regularExpression, .dotMatchesLineSeparators]) {
            text = String(text[r.upperBound...])
        }

        // "… saying, \"…\"" → the quoted span, when it is clearly one quotation.
        if let marker = text.range(of: "\\bsaying,\\s*\"",
                                   options: [.regularExpression, .dotMatchesLineSeparators]) {
            let after = text[marker.upperBound...]
            if let closing = after.lastIndex(of: "\""), closing > after.startIndex {
                let quoted = String(after[..<closing])
                if !quoted.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    text = quoted
                }
            }
        }

        let trimmed = text.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? input : trimmed
    }

    // MARK: - Cache

    /// Keeps a rolling week so yesterday's hadith still resolves after a rollover.
    func cachedHadiths() -> [Hadith] {
        (DiskCache.read([Hadith].self, from: Self.cacheName) ?? [])
            .sorted { $0.dayKey > $1.dayKey }
    }

    private func store(_ hadith: Hadith) -> Hadith {
        lock.lock()
        var all = cachedHadiths()
        all.removeAll { $0.dayKey == hadith.dayKey }
        all.append(hadith)

        let cutoff = Sydney.key(Sydney.todayKey, offsetBy: -7) ?? hadith.dayKey
        all = all.filter { $0.dayKey >= cutoff }

        DiskCache.write(all, to: Self.cacheName)
        inFlight[hadith.dayKey] = hadith
        lock.unlock()
        return hadith
    }
}
