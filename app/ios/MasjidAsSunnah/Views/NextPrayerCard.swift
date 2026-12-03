import SwiftUI

/// The hero of the Home screen: the live countdown to the next prayer.
///
/// Counts down to the athan, switches to a clearly labelled *Iqamah in* countdown
/// once the athan has passed, then rolls to the next prayer — tomorrow's Fajr
/// when the day is done.
struct NextPrayerCard: View {
    let state: Countdown.State?
    let now: Date
    /// Shown when the countdown has rolled past midnight.
    var isTomorrow = false

    @State private var entered = false

    var body: some View {
        // `Card` paints its own surface, so the green belongs *in* it — layering
        // green behind a white card would hide every piece of white text.
        Card(padding: 0,
             background: Brand.green,
             border: Color.white.opacity(0.10)) {
            ZStack(alignment: .topTrailing) {
                GirihPattern(tint: .white, opacity: 0.07, spacing: 62)
                    .padding(.top, -40)
                    .padding(.trailing, -60)

                VStack(alignment: .leading, spacing: 0) {
                    header
                    Spacer(minLength: 18)
                    bodyContent
                    Spacer(minLength: 18)
                    footer
                }
                .padding(22)
            }
        }
        // Keeps the girih texture that runs past the edges inside the card.
        .clipShape(RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous))
        .softShadow()
        .opacity(entered ? 1 : 0)
        .offset(y: entered ? 0 : 10)
        .onAppear {
            withAnimation(Motion.spring()) { entered = true }
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(accessibilitySummary)
    }

    // MARK: - Pieces

    private var header: some View {
        HStack(alignment: .center) {
            SectionLabel(text: "Next prayer", color: Brand.onGreenDim)
            Spacer(minLength: 12)
            if isTomorrow {
                Text("TOMORROW")
                    .font(.system(size: 10, weight: .bold))
                    .tracking(1.2)
                    .foregroundStyle(Brand.onGreen)
                    .padding(.horizontal, 9)
                    .padding(.vertical, 5)
                    .background(Capsule().fill(Color.white.opacity(0.18)))
            }
        }
    }

    @ViewBuilder
    private var bodyContent: some View {
        if let state {
            VStack(alignment: .leading, spacing: 10) {
                Text(state.prayer.name)
                    .font(.system(size: 34, weight: .bold))
                    .tracking(-0.6)
                    .foregroundStyle(Brand.onGreen)
                    .contentTransition(.opacity)
                    .id(state.prayer.key)

                Text(state.label)
                    .font(.system(size: 15, weight: .medium))
                    .foregroundStyle(Brand.onGreenDim)
                    .contentTransition(.opacity)
                    .id(state.label)

                // The countdown itself — the one thing that ticks every second.
                Text(Countdown.clockString(to: state.target, now: now))
                    .font(.system(size: 46, weight: .semibold, design: .monospaced))
                    .monospacedDigit()
                    .tracking(1)
                    .foregroundStyle(Brand.onGreen)
                    .lineLimit(1)
                    .minimumScaleFactor(0.6)
                    .contentTransition(.opacity)
                    .id(state.target.timeIntervalSince1970)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        } else {
            VStack(alignment: .leading, spacing: 8) {
                Text("Timetable unavailable")
                    .font(.system(size: 22, weight: .semibold))
                    .foregroundStyle(Brand.onGreen)
                Text("We'll show the next prayer as soon as the times load.")
                    .font(.system(size: 14.5))
                    .foregroundStyle(Brand.onGreenDim)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    @ViewBuilder
    private var footer: some View {
        if let state {
            HStack(spacing: 0) {
                timeColumn(label: "Athan", value: TimeFormat.string(state.prayer.athan))
                Divider()
                    .overlay(Color.white.opacity(0.22))
                    .frame(height: 34)
                timeColumn(label: "Iqamah", value: TimeFormat.string(state.prayer.iqamah))
            }
        }
    }

    private func timeColumn(label: String, value: String) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label.uppercased())
                .font(.system(size: 10, weight: .semibold))
                .tracking(1.4)
                .foregroundStyle(Brand.onGreenDim)
            Text(value)
                .font(.system(size: 17, weight: .semibold, design: .monospaced))
                .monospacedDigit()
                .foregroundStyle(Brand.onGreen)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(label) \(value)")
    }

    private var accessibilitySummary: String {
        guard let state else { return "Next prayer unavailable" }
        let countdown = Countdown.durationString(to: state.target, now: now)
        return "\(state.prayer.name), \(state.label), \(countdown) remaining. "
            + "Athan \(TimeFormat.string(state.prayer.athan)), "
            + "iqamah \(TimeFormat.string(state.prayer.iqamah))."
    }
}
