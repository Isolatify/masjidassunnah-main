import SwiftUI

/// Splash: brand green under the masjid's calligraphy texture, the white
/// square-Kufic monogram rising into place, and a slim gold hairline at the
/// bottom. No body copy — the mark and the colour are the whole message.
struct LoadingView: View {
    @State private var appeared = false

    var body: some View {
        ZStack {
            Brand.green.ignoresSafeArea()

            // The calligraphy wash — black strokes tinted white and softened.
            Image("Calligraphy")
                .resizable()
                .renderingMode(.template)
                .foregroundStyle(.white.opacity(0.10))
                .aspectRatio(contentMode: .fill)
                .ignoresSafeArea()

            VStack(spacing: 0) {
                Spacer(minLength: 0)

                Image("LogoMark")
                    .resizable()
                    .interpolation(.high)
                    .scaledToFit()
                    .frame(width: 118, height: 118)
                    .scaleEffect(appeared ? 1 : 0.94)
                    .opacity(appeared ? 1 : 0)
                    .offset(y: appeared ? 0 : 14)
                    .accessibilityLabel("Masjid As-Sunnah")

                Text("MASJID AS-SUNNAH")
                    .font(.system(size: 12, weight: .medium))
                    .tracking(4.2)
                    .foregroundStyle(.white.opacity(0.92))
                    .padding(.top, 26)
                    .opacity(appeared ? 1 : 0)

                Spacer(minLength: 0)

                // Static gold progress hairline, per the loading spec.
                ZStack(alignment: .leading) {
                    Rectangle()
                        .fill(.white.opacity(0.25))
                        .frame(height: 2)
                    Rectangle()
                        .fill(Brand.goldBright)
                        .frame(width: 96, height: 2)
                }
                .frame(maxWidth: .infinity)
                .padding(.horizontal, 32)
                .padding(.vertical, 40)
                .opacity(appeared ? 1 : 0)
            }
        }
        .onAppear {
            withAnimation(Motion.easeOut(0.7)) { appeared = true }
        }
        .accessibilityLabel("Masjid As-Sunnah")
        .accessibilityAddTraits(.updatesFrequently)
    }
}
