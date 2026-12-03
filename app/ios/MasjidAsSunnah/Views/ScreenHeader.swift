import SwiftUI

/// The green band every tab opens with. It runs edge-to-edge and behind the
/// status bar, so the light status-bar content always sits on brand green.
struct ScreenHeader: View {
    let title: String
    var subtitle: String?
    /// Small gold label above the title — the page hero's eyebrow.
    var eyebrow: String?
    /// `true` only on Home, where logo **B** replaces the title.
    var showsLogo = false
    /// Drawn behind the header as a quiet texture.
    var textured = false

    var body: some View {
        VStack(alignment: .leading, spacing: 5) {
            if showsLogo {
                // Logo B — the white lockup, used nowhere else.
                Image("LogoLockup")
                    .resizable()
                    .interpolation(.high)
                    .scaledToFit()
                    .frame(height: 30, alignment: .leading)
                    .accessibilityLabel("Masjid As-Sunnah")
            } else {
                if let eyebrow {
                    Text(eyebrow.uppercased())
                        .font(.system(size: 10.5, weight: .semibold))
                        .tracking(2)
                        .foregroundStyle(Brand.gold)
                        .accessibilityAddTraits(.isHeader)
                }
                Text(title)
                    .font(.system(size: eyebrow == nil ? 27 : 25,
                                  weight: .bold, design: .default))
                    .tracking(-0.4)
                    .foregroundStyle(Brand.onGreen)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityAddTraits(.isHeader)
            }

            if let subtitle {
                Text(subtitle)
                    .font(.system(size: 14))
                    .foregroundStyle(Brand.onGreenDim)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, Metrics.screenPadding)
        .padding(.top, 6)
        .padding(.bottom, 18)
        .frame(minHeight: 44, alignment: .leading)
        .background(alignment: .topLeading) {
            ZStack {
                Brand.green
                if textured {
                    GirihPattern(tint: .white, opacity: 0.07, spacing: 58)
                }
            }
            .ignoresSafeArea(edges: .top)
        }
        .accessibilityElement(children: .combine)
    }
}
