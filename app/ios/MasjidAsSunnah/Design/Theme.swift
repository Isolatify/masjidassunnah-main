import SwiftUI

// MARK: - Brand

/// The single source of truth for colour, spacing, radius and shadow.
/// Values mirror `app/README.md` and the website's design tokens.
enum Brand {
    /// `#026839` — the masjid green. Used for headers, selection and accents.
    static let green = Color(hex: 0x0F4A36)
    /// `#01512D` — pressed / deep variant.
    static let greenDeep = Color(hex: 0x06140F)
    /// `#E8F3EE` — the quiet green wash behind selected or tinted surfaces.
    static let mist = Color(hex: 0xE4EFE9)

    static let surface = Color.white
    static let slab = Color(hex: 0xF7F9F6)

    static let ink = Color(hex: 0x0A0A0A)
    static let inkSoft = Color(hex: 0x3A3F3C)
    static let muted = Color(hex: 0x6B7D72)

    static let line = Color(hex: 0xE5E7EB)
    static let gold = Color(hex: 0xC7A84B)
    static let goldBright = Color(hex: 0xC7A84B) // alias of gold — single accent
    static let goldSoft = Color(hex: 0xEEF1EE)

    // MIA-inspired surface palette.
    static let deep = Color(hex: 0x06140F)
    static let deepSoft = Color(hex: 0x0F4A36)
    static let cream = Color(hex: 0xF7F9F6)

    /// Text laid over `green`. Guaranteed 7.6:1 contrast.
    static let onGreen = Color.white
    static let onGreenDim = Color.white.opacity(0.72)
}

// MARK: - Metrics

enum Metrics {
    static let screenPadding: CGFloat = 20
    static let sectionGap: CGFloat = 32

    static let cardRadius: CGFloat = 16
    static let tileRadius: CGFloat = 16
    static let pillRadius: CGFloat = 999

    static let xs: CGFloat = 4
    static let sm: CGFloat = 8
    static let md: CGFloat = 12
    static let lg: CGFloat = 16
    static let xl: CGFloat = 20
    static let xxl: CGFloat = 32
}

// MARK: - Shadow

extension View {
    /// The one soft card shadow used everywhere. Never a hard drop shadow.
    func softShadow() -> some View {
        shadow(color: Color(hex: 0x06140F).opacity(0.14), radius: 14, x: 0, y: 6)
    }

    /// A lighter lift, used when a card is hovered/pressed.
    func liftShadow() -> some View {
        shadow(color: Color.black.opacity(0.12), radius: 26, x: 0, y: 12)
    }
}

// MARK: - Colour hex helper

extension Color {
    init(hex: UInt32) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255.0,
            green: Double((hex >> 8) & 0xFF) / 255.0,
            blue: Double(hex & 0xFF) / 255.0,
            opacity: 1.0
        )
    }
}

// MARK: - Reduce motion

/// Every animation in the app funnels through here so that the system
/// "Reduce Motion" setting is honoured everywhere without repeating the check.
enum Motion {
    static var reduce: Bool {
        UIAccessibility.isReduceMotionEnabled
    }

    /// Returns `nil` when reduce-motion is on, so the caller can skip the animation.
    static func spring(_ response: Double = 0.42,
                       damping: Double = 0.86) -> Animation? {
        reduce ? nil : .spring(response: response, dampingFraction: damping)
    }

    static func easeOut(_ duration: Double = 0.28) -> Animation? {
        reduce ? nil : .easeOut(duration: duration)
    }

    static func easeInOut(_ duration: Double = 0.34) -> Animation? {
        reduce ? nil : .easeInOut(duration: duration)
    }
}

extension View {
    /// Wraps a change-driven transition so it collapses to nothing under reduce-motion.
    @ViewBuilder
    func animateIfAllowed(_ animation: Animation?, when condition: Bool) -> some View {
        if condition, let animation {
            self.animation(animation, value: condition)
        } else {
            self
        }
    }
}

// MARK: - Website fonts

/**
 * The website's type system: Outfit leads headings and body copy, Inter
 * handles labels, eyebrows and tabular numbers. The faces are bundled and
 * registered via `UIAppFonts` in the generated Info.plist.
 */
enum SiteFont {
    static func outfit(_ size: CGFloat, _ weight: Font.Weight = .regular) -> Font {
        custom(weightName(weight, family: "Outfit"), size: size)
    }

    static func inter(_ size: CGFloat, _ weight: Font.Weight = .regular) -> Font {
        custom(weightName(weight, family: "Inter"), size: size)
    }

    private static func weightName(_ weight: Font.Weight, family: String) -> String {
        switch (family, weight) {
        case ("Outfit", .light): return "Outfit-Light"
        case ("Outfit", .medium): return "Outfit-Medium"
        case ("Outfit", .semibold): return "Outfit-SemiBold"
        case ("Outfit", .bold): return "Outfit-Bold"
        case ("Outfit", _): return "Outfit-Regular"
        case (_, .medium): return "Inter-Medium"
        case (_, .semibold): return "Inter-SemiBold"
        case (_, .bold): return "Inter-Bold"
        default: return "Inter-Regular"
        }
    }
}
