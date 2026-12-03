import SwiftUI

// MARK: - Donate

/// "Inspiring text + Pay button" — the Pay button opens the masjid's donation page.
struct DonateCard: View {
    let onOpen: (URL) -> Void

    private var donateURL: URL? {
        URL(string: "https://masjidassunnah.vercel.app/donate")
    }

    var body: some View {
        Card(padding: 0) {
            ZStack(alignment: .topTrailing) {
                GirihPattern(tint: Brand.gold, opacity: 0.16, spacing: 64)
                    .padding(.top, -46)
                    .padding(.trailing, -54)

                VStack(alignment: .leading, spacing: 14) {
                    SectionLabel(text: "Support the masjid", color: Brand.gold)

                    Text("Every contribution keeps our doors open and our classes running.")
                        .font(.system(size: 19, weight: .semibold))
                        .foregroundStyle(Brand.ink)
                        .fixedSize(horizontal: false, vertical: true)

                    Text("Masjid As-Sunnah is sustained entirely by the community. Your sadaqah funds the daily operations, educational programmes and welfare of everyone who walks through our doors.")
                        .font(.system(size: 14.5))
                        .foregroundStyle(Brand.inkSoft)
                        .lineLimit(4)
                        .fixedSize(horizontal: false, vertical: true)

                    if let donateURL {
                        Button {
                            onOpen(donateURL)
                        } label: {
                            HStack(spacing: 8) {
                                Text("Pay")
                                Image(systemName: "arrow.up.right")
                                    .font(.system(size: 12, weight: .bold))
                            }
                        }
                        .buttonStyle(PrimaryButtonStyle())
                        .padding(.top, 4)
                        .accessibilityLabel("Pay a donation to Masjid As-Sunnah")
                    }
                }
                .padding(22)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        // The gold girih bleeds past the edges on purpose — keep it inside the card.
        .clipShape(RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous))
        .softShadow()
    }
}

// MARK: - Hadith of the day

/// `<Messenger> said:` / `<text>` / `<citation>` — one hadith per Sydney day.
struct HadithCard: View {
    let hadith: Hadith?

    var body: some View {
        Card {
            VStack(alignment: .leading, spacing: 12) {
                HStack(spacing: 10) {
                    ZStack {
                        Circle().fill(Brand.mist).frame(width: 30, height: 30)
                        Image(systemName: "book.closed")
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(Brand.green)
                    }
                    SectionLabel(text: "Hadith of the day")
                    Spacer(minLength: 0)
                }

                if let hadith {
                    Text(hadith.attribution)
                        .font(.system(size: 15.5, weight: .semibold))
                        .foregroundStyle(Brand.ink)
                        .fixedSize(horizontal: false, vertical: true)
                        .contentTransition(.opacity)

                    Text(hadith.text)
                        .font(.system(size: 15.5, design: .default))
                        .foregroundStyle(Brand.inkSoft)
                        .lineSpacing(4)
                        .fixedSize(horizontal: false, vertical: true)
                        .contentTransition(.opacity)

                    HStack(spacing: 8) {
                        Capsule()
                            .fill(Brand.gold.opacity(0.35))
                            .frame(width: 22, height: 1)
                        Text(hadith.citation)
                            .font(.system(size: 13, weight: .medium))
                            .foregroundStyle(Brand.green)
                    }
                    .padding(.top, 2)
                    .accessibilityLabel("Source: \(hadith.citation)")
                } else {
                    VStack(alignment: .leading, spacing: 10) {
                        SkeletonBlock(width: 180, height: 15)
                        SkeletonBlock(width: nil, height: 14)
                        SkeletonBlock(width: nil, height: 14)
                        SkeletonBlock(width: 130, height: 13)
                    }
                    .padding(.vertical, 4)
                }
            }
        }
    }
}
