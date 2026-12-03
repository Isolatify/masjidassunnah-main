import SwiftUI

/// Today's timetable: Gregorian and Hijri dates, then each prayer's athan and
/// iqamah, with the current or next row highlighted. On Fridays the Dhuhr row
/// arrives already relabelled *Jumuah*.
struct TodayTimetable: View {
    let day: DayEntry?
    let highlightKey: String?
    /// `Today's timetable` on Home; `Timetable` when browsing another day.
    var title: String = "Today's timetable"

    var body: some View {
        Card(padding: 0) {
            VStack(spacing: 0) {
                dateBlock
                Divider().overlay(Brand.line)
                columnHeader

                if let day {
                    ForEach(Array(day.prayers.enumerated()), id: \.element.id) { index, prayer in
                        row(prayer, isHighlighted: prayer.key == highlightKey)
                        if index < day.prayers.count - 1 {
                            Divider()
                                .overlay(Brand.line)
                                .padding(.leading, 20)
                        }
                    }
                } else {
                    skeletonRows
                }
            }
        }
    }

    // MARK: - Dates

    private var dateBlock: some View {
        VStack(alignment: .leading, spacing: 5) {
            SectionLabel(text: title)

            if let day {
                Text(day.gregorianLine)
                    .font(.system(size: 16.5, weight: .semibold))
                    .foregroundStyle(Brand.ink)
                    .contentTransition(.opacity)

                Text(day.hijriLine)
                    .font(.system(size: 14.5))
                    .foregroundStyle(Brand.inkSoft)
                    .contentTransition(.opacity)
            } else {
                SkeletonBlock(width: 190, height: 16)
                SkeletonBlock(width: 150, height: 14)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(20)
    }

    // MARK: - Column header

    private var columnHeader: some View {
        HStack(spacing: 12) {
            Text("PRAYER")
                .frame(maxWidth: .infinity, alignment: .leading)
            Text("ATHAN")
                .frame(width: 74, alignment: .trailing)
            Text("IQAMAH")
                .frame(width: 74, alignment: .trailing)
        }
        .font(.system(size: 10.5, weight: .semibold))
        .tracking(1.2)
        .foregroundStyle(Brand.muted)
        .padding(.horizontal, 20)
        .padding(.vertical, 11)
        .background(Brand.slab.opacity(0.7))
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Prayer, athan and iqamah times")
    }

    // MARK: - Row

    private func row(_ prayer: Prayer, isHighlighted: Bool) -> some View {
        HStack(spacing: 12) {
            HStack(spacing: 9) {
                if isHighlighted {
                    Circle()
                        .fill(Brand.green)
                        .frame(width: 7, height: 7)
                }
                Text(prayer.name)
                    .font(.system(size: 16, weight: isHighlighted ? .semibold : .regular))
                    .foregroundStyle(isHighlighted ? Brand.green : Brand.ink)
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            Text(TimeFormat.string(prayer.athan))
                .font(.system(size: 14.5, weight: .medium, design: .monospaced))
                .monospacedDigit()
                .foregroundStyle(isHighlighted ? Brand.ink : Brand.inkSoft)
                .frame(width: 74, alignment: .trailing)

            Text(TimeFormat.string(prayer.iqamah))
                .font(.system(size: 14.5, weight: .medium, design: .monospaced))
                .monospacedDigit()
                .foregroundStyle(prayer.hasIqamah
                                 ? (isHighlighted ? Brand.ink : Brand.inkSoft)
                                 : Brand.muted)
                .frame(width: 74, alignment: .trailing)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 13)
        .background(isHighlighted ? Brand.mist : Color.clear)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
        .accessibilityLabel(accessibilityLabel(for: prayer, highlighted: isHighlighted))
    }

    private func accessibilityLabel(for prayer: Prayer, highlighted: Bool) -> String {
        var parts = [prayer.name]
        if prayer.athan != nil { parts.append("athan \(TimeFormat.string(prayer.athan))") }
        if prayer.hasIqamah {
            parts.append("iqamah \(TimeFormat.string(prayer.iqamah))")
        }
        if highlighted { parts.append("current or next") }
        return parts.joined(separator: ", ")
    }

    // MARK: - Loading

    private var skeletonRows: some View {
        VStack(spacing: 14) {
            ForEach(0..<5, id: \.self) { _ in
                HStack {
                    SkeletonBlock(width: 74, height: 15)
                    Spacer()
                    SkeletonBlock(width: 58, height: 13)
                    SkeletonBlock(width: 58, height: 13)
                }
            }
        }
        .padding(20)
    }
}
