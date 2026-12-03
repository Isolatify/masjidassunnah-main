import SwiftUI

/// The native detail screen behind **View Details** / **View recap**.
///
/// The website sends people to an event page; the app renders the same
/// information natively so that nothing but a **Register** tap ever leaves the
/// app. Register is the single outbound affordance, opened in the in-app
/// browser.
struct EventDetailView: View {
    let display: EventDisplay

    @Environment(\.dismiss) private var dismiss
    /// The register button is the app's single outbound affordance, so the
    /// in-app browser is presented from here — the detail screen itself never
    /// leaves the app.
    @State private var safari: SafariItem?

    private let heroHeight: CGFloat = 232

    var body: some View {
        VStack(spacing: 0) {
            topBar
            ScrollView {
                VStack(alignment: .leading, spacing: 22) {
                    hero
                    VStack(alignment: .leading, spacing: 18) {
                        titleBlock
                        descriptionBlock
                        detailsCard
                    }
                    .padding(.horizontal, 20)
                }
                .padding(.bottom, 28)
            }
            if let url = registerURL {
                registerBar(url)
            }
        }
        .background(Brand.surface.ignoresSafeArea())
        .safariSheet($safari)
    }

    // MARK: - Top bar

    private var topBar: some View {
        HStack(spacing: 12) {
            Button {
                dismiss()
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(Brand.ink)
                    .frame(width: 36, height: 36)
                    .background(Circle().fill(Brand.slab))
                    .contentShape(Circle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Close")

            Spacer()

            Text("Event")
                .font(.system(size: 15, weight: .semibold))
                .foregroundStyle(Brand.ink)

            Spacer()

            // Balances the close button so the title sits optically centred.
            Color.clear.frame(width: 36, height: 36)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 12)
        .background(
            Brand.surface
                .overlay(alignment: .bottom) {
                    Rectangle().fill(Brand.line).frame(height: 1)
                }
        )
    }

    // MARK: - Hero

    private var hero: some View {
        ZStack(alignment: .topLeading) {
            Group {
                if let urlString = display.imageUrl, let url = URL(string: urlString) {
                    AsyncImage(url: url) { phase in
                        switch phase {
                        case .success(let image):
                            image.resizable().scaledToFill()
                        case .empty:
                            SkeletonBlock(width: nil, height: heroHeight, radius: 0)
                        default:
                            placeholder
                        }
                    }
                } else {
                    placeholder
                }
            }
            .frame(maxWidth: .infinity)
            .frame(height: heroHeight)
            .clipped()

            badge
                .padding(.leading, 20)
                .padding(.top, 20)

            if display.isPast {
                Text("ENDED")
                    .font(.system(size: 10, weight: .semibold))
                    .tracking(1.6)
                    .foregroundStyle(Brand.greenDeep)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 6)
                    .background(Capsule().fill(Brand.gold))
                    .frame(maxWidth: .infinity, alignment: .trailing)
                    .padding(.trailing, 20)
                    .padding(.top, 20)
            }
        }
        .frame(height: heroHeight)
        .clipped()
        .accessibilityHidden(true)
    }

    private var placeholder: some View {
        ZStack {
            Brand.slab
            GirihPattern(tint: Brand.green, opacity: 0.07, spacing: 56)
            Image(systemName: "photo")
                .font(.system(size: 34, weight: .light))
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
    }

    // MARK: - Text

    private var titleBlock: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(display.title)
                .font(.system(size: 27, weight: .bold))
                .tracking(-0.5)
                .foregroundStyle(Brand.ink)
                .fixedSize(horizontal: false, vertical: true)

            if let recurring = recurringLabel {
                Label(recurring, systemImage: "arrow.triangle.2.circlepath")
                    .font(.system(size: 13.5, weight: .medium))
                    .foregroundStyle(Brand.green)
            }
        }
    }

    private var recurringLabel: String? {
        let first = display.event.datesJson?.first
        return EventTime.recurringLabel(for: display.event, first: first)
    }

    private var descriptionBlock: some View {
        Group {
            if let description = display.description, !description.isEmpty {
                Text(description)
                    .font(.system(size: 16))
                    .foregroundStyle(Brand.inkSoft)
                    .lineSpacing(6)
                    .fixedSize(horizontal: false, vertical: true)
            } else {
                Text("Details for this event will be published closer to the date. Follow the masjid's social media for updates.")
                    .font(.system(size: 16))
                    .foregroundStyle(Brand.muted)
                    .lineSpacing(6)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
    }

    // MARK: - Details

    private var detailsCard: some View {
        Card(padding: 18) {
            VStack(alignment: .leading, spacing: 16) {
                SectionLabel(text: "Details")

                row(icon: "calendar", label: "When", value: display.displayDate)

                if let location = display.location, !location.isEmpty {
                    row(icon: "mappin.and.ellipse", label: "Where", value: location)
                }

                row(icon: "person.2", label: "Who", value: display.badge.label)

                row(icon: "dollarsign.circle", label: "Cost",
                    value: display.isFree ? "Free" : (display.event.cost ?? "Free"))
            }
        }
    }

    private func row(icon: String, label: String, value: String) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 15, weight: .regular))
                .foregroundStyle(Brand.green)
                .frame(width: 20, height: 20)

            VStack(alignment: .leading, spacing: 3) {
                Text(label.uppercased())
                    .font(.system(size: 10, weight: .semibold))
                    .tracking(1.3)
                    .foregroundStyle(Brand.muted)
                Text(value)
                    .font(.system(size: 15))
                    .foregroundStyle(Brand.ink)
                    .fixedSize(horizontal: false, vertical: true)
            }
            Spacer(minLength: 0)
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(label): \(value)")
    }

    // MARK: - Register

    /// The only reason the app ever opens a browser.
    private var registerURL: URL? {
        guard !display.isPast, display.hasRegisterOption else { return nil }
        return display.registrationURL
    }

    private func registerBar(_ url: URL) -> some View {
        VStack(spacing: 0) {
            Rectangle().fill(Brand.line).frame(height: 1)
            Button {
                safari = SafariItem(url: url)
            } label: {
                HStack(spacing: 8) {
                    Text("Register")
                    Image(systemName: "arrow.up.right")
                        .font(.system(size: 12, weight: .bold))
                }
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(PrimaryButtonStyle())
            .padding(.horizontal, 20)
            .padding(.vertical, 14)
            .accessibilityLabel("Register for \(display.title)")
        }
        .background(Brand.surface)
    }
}
