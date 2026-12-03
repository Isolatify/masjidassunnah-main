import Foundation

/// Tiny JSON-on-disk cache. Both platforms keep the last good payload so the app
/// can render instantly offline and survive a cold start without a network round trip.
enum DiskCache {
    private static let queue = DispatchQueue(label: "masjid.cache", qos: .utility)

    private static let directory: URL = {
        let base = FileManager.default.urls(for: .applicationSupportDirectory,
                                            in: .userDomainMask).first
            ?? FileManager.default.temporaryDirectory
        let dir = base.appendingPathComponent("MasjidAsSunnah", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir,
                                                 withIntermediateDirectories: true)
        return dir
    }()

    private static func url(for name: String) -> URL {
        directory.appendingPathComponent("\(name).json")
    }

    static func write<T: Encodable>(_ value: T, to name: String) {
        queue.async {
            let encoder = JSONEncoder()
            encoder.dateEncodingStrategy = .iso8601
            guard let data = try? encoder.encode(value) else { return }
            try? data.write(to: url(for: name), options: .atomic)
        }
    }

    static func read<T: Decodable>(_ type: T.Type, from name: String) -> T? {
        queue.sync {
            guard let data = try? Data(contentsOf: url(for: name)) else { return nil }
            let decoder = JSONDecoder()
            decoder.dateDecodingStrategy = .iso8601
            return try? decoder.decode(type, from: data)
        }
    }

    static func remove(_ name: String) {
        queue.async {
            try? FileManager.default.removeItem(at: url(for: name))
        }
    }
}
