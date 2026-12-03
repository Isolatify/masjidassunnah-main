import SwiftUI

// MARK: - Girih texture

/// A quiet Islamic geometric motif — an eight-point star lattice — used only as
/// background texture. Deliberately low contrast so it never competes with content.
struct GirihPattern: View {
    var tint: Color = Brand.green
    var opacity: Double = 0.05
    var spacing: CGFloat = 52
    var lineWidth: CGFloat = 1

    var body: some View {
        Canvas { context, size in
            let color = tint.opacity(opacity)
            let outer = spacing * 0.42
            let inner = outer * 0.52

            var x = -spacing
            while x < size.width + spacing {
                var y = -spacing
                while y < size.height + spacing {
                    let center = CGPoint(x: x, y: y)
                    let star = Self.star(center: center, outer: outer, inner: inner)
                    context.stroke(star, with: .color(color),
                                   lineWidth: lineWidth)
                    y += spacing
                }
                x += spacing
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }

    /// Two overlapping squares' worth of vertices — the classic girih star.
    static func star(center: CGPoint, outer: CGFloat, inner: CGFloat,
                     points: Int = 8) -> Path {
        var path = Path()
        let total = points * 2
        for index in 0..<total {
            let angle = Double(index) * .pi / Double(points) - .pi / 2
            let radius = index.isMultiple(of: 2) ? outer : inner
            let point = CGPoint(x: center.x + CGFloat(cos(angle)) * radius,
                                y: center.y + CGFloat(sin(angle)) * radius)
            if index == 0 {
                path.move(to: point)
            } else {
                path.addLine(to: point)
            }
        }
        path.closeSubpath()
        return path
    }
}

// MARK: - Section label

/// The small, quiet, letter-spaced label that opens a section.
struct SectionLabel: View {
    let text: String
    var color: Color = Brand.muted

    var body: some View {
        Text(text.uppercased())
            .font(.system(size: 11, weight: .semibold))
            .tracking(1.6)
            .foregroundStyle(color)
            .accessibilityAddTraits(.isHeader)
    }
}

/// The website's `.eyebrow` — an uppercase label flanked by two hairline gold
/// rules. Used above section headings; on dark green panels the label itself
/// turns gold so it stays legible.
struct EyebrowLabel: View {
    let text: String
    var color: Color = Brand.green
    var ruleColor: Color = Brand.gold
    /// Letter-spacing in points. The site uses `0.14em` (≈1.54pt at 11pt).
    var tracking: CGFloat = 1.54
    var showRules: Bool = true

    var body: some View {
        HStack(spacing: 10) {
            if showRules {
                rule
            }
            Text(text.uppercased())
                .font(.system(size: 11, weight: .regular))
                .tracking(tracking)
                .foregroundStyle(color)
            if showRules {
                rule
            }
        }
        .accessibilityAddTraits(.isHeader)
    }

    private var rule: some View {
        Rectangle()
            .fill(ruleColor)
            .frame(width: 26, height: 1)
    }
}

// MARK: - Card

/// The one card surface used across the app: white, `20pt` radius, hairline, soft shadow.
struct Card<Content: View>: View {
    var padding: CGFloat = Metrics.lg
    var background: Color = Brand.surface
    var radius: CGFloat = Metrics.cardRadius
    /// Overridden only where the card itself is coloured (the green countdown card).
    var border: Color = Brand.line
    @ViewBuilder var content: Content

    var body: some View {
        content
            .padding(padding)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .fill(background)
            )
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .strokeBorder(border, lineWidth: 1)
            )
            .softShadow()
    }
}

// MARK: - Buttons

struct PrimaryButtonStyle: ButtonStyle {
    var compact = false

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 14, weight: .semibold))
            .foregroundStyle(Color.white)
            .padding(.horizontal, compact ? 16 : 20)
            .padding(.vertical, compact ? 10 : 13)
            .frame(minWidth: compact ? 0 : 120)
            .background(
                Capsule(style: .continuous)
                    .fill(configuration.isPressed ? Brand.greenDeep : Brand.green)
            )
            .scaleEffect(configuration.isPressed && !Motion.reduce ? 0.97 : 1)
            .animation(Motion.easeOut(0.16), value: configuration.isPressed)
    }
}

struct SecondaryButtonStyle: ButtonStyle {
    var compact = false

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 14, weight: .semibold))
            .foregroundStyle(configuration.isPressed ? Color.white : Brand.green)
            .padding(.horizontal, compact ? 16 : 20)
            .padding(.vertical, compact ? 10 : 13)
            .frame(minWidth: compact ? 0 : 120)
            .background(
                Capsule(style: .continuous)
                    .fill(configuration.isPressed ? Brand.green : Color.clear)
            )
            .overlay(
                Capsule(style: .continuous)
                    .strokeBorder(Brand.green.opacity(0.5), lineWidth: 1)
            )
            .animation(Motion.easeOut(0.16), value: configuration.isPressed)
    }
}

// MARK: - Skeleton

/// A shimmering placeholder block. Shimmer collapses to a static block under
/// reduce-motion so nothing moves for users who asked it not to.
struct SkeletonBlock: View {
    var width: CGFloat? = nil
    var height: CGFloat = 16
    var radius: CGFloat = 8

    @State private var shimmer = false

    var body: some View {
        RoundedRectangle(cornerRadius: radius, style: .continuous)
            .fill(Brand.slab)
            .frame(width: width, height: height)
            .overlay(
                GeometryReader { geo in
                    if !Motion.reduce {
                        LinearGradient(
                            colors: [.clear, Color.white.opacity(0.65), .clear],
                            startPoint: .leading, endPoint: .trailing
                        )
                        .frame(width: geo.size.width * 0.6)
                        .offset(x: shimmer ? geo.size.width : -geo.size.width * 0.6)
                    }
                }
            )
            .clipped()
            .onAppear {
                guard !Motion.reduce else { return }
                withAnimation(.easeInOut(duration: 1.25).repeatForever(autoreverses: false)) {
                    shimmer = true
                }
            }
            .accessibilityLabel("Loading")
    }
}

// MARK: - Notice

/// Friendly inline notice for offline / error states. Never a full-screen error
/// when there is cached data to show behind it.
struct NoticeBar: View {
    let text: String
    var systemImage = "wifi.slash"

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Image(systemName: systemImage)
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(Brand.gold)
                .padding(.top, 1)
            Text(text)
                .font(.system(size: 13.5))
                .foregroundStyle(Brand.inkSoft)
                .fixedSize(horizontal: false, vertical: true)
            Spacer(minLength: 0)
        }
        .padding(14)
        .background(
            RoundedRectangle(cornerRadius: Metrics.tileRadius, style: .continuous)
                .fill(Brand.gold.opacity(0.10))
        )
        .overlay(
            RoundedRectangle(cornerRadius: Metrics.tileRadius, style: .continuous)
                .strokeBorder(Brand.gold.opacity(0.28), lineWidth: 1)
        )
        .accessibilityElement(children: .combine)
    }
}

// MARK: - Empty state

struct EmptyStateView: View {
    let title: String
    let message: String
    var systemImage: String = "calendar"
    var actionTitle: String? = nil
    var action: (() -> Void)? = nil

    var body: some View {
        VStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(Brand.mist)
                    .frame(width: 68, height: 68)
                Image(systemName: systemImage)
                    .font(.system(size: 28, weight: .light))
                    .foregroundStyle(Brand.green)
            }
            Text(title)
                .font(.system(size: 19, weight: .semibold))
                .foregroundStyle(Brand.ink)
            Text(message)
                .font(.system(size: 15))
                .foregroundStyle(Brand.inkSoft)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
            if let actionTitle, let action {
                Button(actionTitle, action: action)
                    .buttonStyle(SecondaryButtonStyle(compact: true))
                    .padding(.top, 4)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 34)
        .padding(.horizontal, 24)
        .background(
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .fillBorderless(Brand.surface)
        )
        .overlay(
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .strokeBorder(Brand.line, style: StrokeStyle(lineWidth: 1, dash: [6, 5]))
        )
        .accessibilityElement(children: .combine)
    }
}

private extension Shape {
    func fillBorderless(_ color: Color) -> some View { self.fill(color) }
}
