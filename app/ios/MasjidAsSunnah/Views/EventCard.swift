import SwiftUI

/// A pixel-faithful native port of the website's event card: same image height,
/// same badge treatment, same two-line clamp, same meta rows, same button pair.
///
/// Behaviour differs from the site in exactly one deliberate way: **View
/// Details** opens a native in-app detail screen rather than the website, so
/// that the only thing ever to leave the app is a **Register** tap.
struct EventCard: View {
    let display: EventDisplay
    /// Staggered entrance delay, matching the website's `(i % 3) * 90ms` rhythm.
    var entranceDelay: Double = 0
    var onOpenDetail: (EventDisplay) -> Void
    var onRegister: (URL) -> Void

    @State private var entered = false

    private let imageHeight: CGFloat = 208

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            imageSection
            contentSection
        }
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(Brand.surface)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .strokeBorder(Brand.line, lineWidth: 1)
        )
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .softShadow()
        .opacity(entered ? 1 : 0)
        .offset(y: entered ? 0 : 14)
        .onAppear {
            withAnimation(Motion.spring(response: 0.45, damping: 0.85)?.delay(entranceDelay)) {
                entered = true
            }
        }
    }

    // MARK: - Image + badge

    private var imageSection: some View {
        ZStack(alignment: .topLeading) {
            Group {
                if let urlString = display.imageUrl, let url = URL(string: urlString) {
                    AsyncImage(url: url) { phase in
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .scaledToFill()
                        case .failure:
                            placeholder
                        case .empty:
                            SkeletonBlock(width: nil, height: imageHeight, radius: 0)
                        @unknown default:
                            placeholder
                        }
                    }
                } else {
                    placeholder
                }
            }
            .frame(maxWidth: .infinity)
            .frame(height: imageHeight)
            .clipped()

            badge
                .padding(.leading, 16)
                .padding(.top, 16)

            if display.isPast {
                endedBadge
                    .frame(maxWidth: .infinity, alignment: .trailing)
                    .padding(.trailing, 16)
                    .padding(.top, 16)
            }
        }
        .frame(height: imageHeight)
        .clipped()
        .contentShape(Rectangle())
        .onTapGesture { onOpenDetail(display) }
        .accessibilityHidden(true)
    }

    private var placeholder: some View {
        ZStack {
            Brand.slab
            Image(systemName: "photo")
                .font(.system(size: 30, weight: .light))
                .foregroundStyle(Brand.muted)
        }
    }

    private var badge: some View {
        Text(display.badge.label.uppercased())
            .font(.system(size: 10, weight: .semibold))
            .tracking(1.6)
            .foregroundStyle(display.badge.tone.foreground)
            .padding(.horizontal, 14)
            .padding(.vertical, 6)
            .background(Capsule().fill(display.badge.tone.background))
            .accessibilityLabel("Audience: \(display.badge.label)")
    }

    private var endedBadge: some View {
        Text("ENDED")
            .font(.system(size: 10, weight: .semibold))
            .tracking(1.6)
            .foregroundStyle(Brand.greenDeep)
            .padding(.horizontal, 14)
            .padding(.vertical, 6)
            .background(Capsule().fill(Brand.gold))
    }

    // MARK: - Content

    private var contentSection: some View {
        VStack(alignment: .leading, spacing: 0) {
            // The text half of the card taps through to the detail screen,
            // exactly like the website's whole-card link.
            VStack(alignment: .leading, spacing: 0) {
                Text(display.title)
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(Brand.ink)
                    .lineLimit(2)
                    .fixedSize(horizontal: false, vertical: true)
                    .multilineTextAlignment(.leading)

                if let description = display.description, !description.isEmpty {
                    Text(description)
                        .font(.system(size: 14.5))
                        .foregroundStyle(Brand.muted)
                        .lineLimit(2)
                        .truncationMode(.tail)
                        .padding(.top, 10)
                        .fixedSize(horizontal: false, vertical: true)
                }

                meta
                    .padding(.top, 16)
            }
            .contentShape(Rectangle())
            .onTapGesture { onOpenDetail(display) }

            buttons
                .padding(.top, 24)
        }
        .padding(24)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var meta: some View {
        VStack(alignment: .leading, spacing: 6) {
            metaRow(systemImage: "calendar", text: display.displayDate)
            if let location = display.location, !location.isEmpty {
                metaRow(systemImage: "mappin.and.ellipse", text: location)
            }
            if !display.isFree, let cost = display.event.cost, !cost.isEmpty {
                metaRow(systemImage: "dollarsign.circle", text: cost)
            }
        }
        .font(.system(size: 13.5))
        .foregroundStyle(Brand.inkSoft)
    }

    private func metaRow(systemImage: String, text: String) -> some View {
        HStack(alignment: .center, spacing: 8) {
            Image(systemName: systemImage)
                .font(.system(size: 13, weight: .regular))
                .foregroundStyle(Brand.green)
                .frame(width: 15, height: 15)
            Text(text)
                .lineLimit(1)
                .truncationMode(.tail)
            Spacer(minLength: 0)
        }
        .fixedSize(horizontal: false, vertical: true)
        .accessibilityElement(children: .combine)
    }

    // MARK: - Buttons

    private var buttons: some View {
        HStack(spacing: 10) {
            Button {
                onOpenDetail(display)
            } label: {
                HStack(spacing: 6) {
                    Text(display.isPast ? "View recap" : "View Details")
                    Image(systemName: "arrow.right")
                        .font(.system(size: 11, weight: .bold))
                }
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(Color.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
                .background(Capsule().fill(display.isPast ? Brand.green : Brand.greenDeep))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("\(display.isPast ? "View recap" : "View details") for \(display.title)")

            if !display.isPast, display.hasRegisterOption,
               let registerURL = display.registrationURL {
                Button {
                    onRegister(registerURL)
                } label: {
                    Text("Register")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(Brand.green)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(
                            Capsule().strokeBorder(Brand.green.opacity(0.5), lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Register for \(display.title)")
            }
        }
    }
}

// MARK: - Badge tones

private extension EventDisplay.Badge.Tone {
    var background: Color {
        switch self {
        case .neutral:  return Brand.greenDeep.opacity(0.85)
        case .brothers: return Brand.green
        case .sisters:  return Color(hex: 0xEC4899)
        case .youth:    return Color(hex: 0x3B82F6)
        case .children: return Color(hex: 0xA855F7)
        }
    }

    var foreground: Color {
        switch self {
        case .neutral, .brothers, .sisters, .youth, .children:
            return .white
        }
    }
}
