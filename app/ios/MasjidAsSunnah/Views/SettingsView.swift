import SwiftUI

/// Settings — deliberately a **"Coming soon"** placeholder, but built as a real,
/// extensible list rather than a dead end: the sections below are the ones the
/// app will grow into, each already laid out and labelled with a "Soon" chip.
struct SettingsView: View {
    @EnvironmentObject private var model: AppModel

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Metrics.sectionGap) {
                intro

                soonCard

                profileSection

                upcomingSection

                aboutSection
            }
            .padding(.horizontal, Metrics.screenPadding)
            .padding(.top, 22)
            .padding(.bottom, 40)
        }
        .background(Brand.surface.ignoresSafeArea())
        .refreshable { await model.refresh() }
        .safeAreaInset(edge: .top, spacing: 0) {
            ScreenHeader(title: Tab.settings.title,
                         subtitle: "Personalise the app and manage what it shows you.")
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Settings")
    }

    // MARK: - Intro

    private var intro: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Coming soon")
                .font(.system(size: 27, weight: .bold))
                .tracking(-0.5)
                .foregroundStyle(Brand.ink)
                .accessibilityAddTraits(.isHeader)

            Text("We're putting the finishing touches on this screen.")
                .font(.system(size: 15))
                .foregroundStyle(Brand.inkSoft)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Placeholder

    private var soonCard: some View {
        ZStack {
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .fill(Brand.mist.opacity(0.7))
            GirihPattern(tint: Brand.green, opacity: 0.07, spacing: 54)

            VStack(spacing: 14) {
                ZStack {
                    Circle()
                        .fill(Color.white)
                        .frame(width: 66, height: 66)
                        .shadow(color: Brand.green.opacity(0.14), radius: 14, y: 5)
                    Image(systemName: "slider.horizontal.3")
                        .font(.system(size: 26, weight: .light))
                        .foregroundStyle(Brand.green)
                }

                Text("Settings are on their way")
                    .font(.system(size: 19, weight: .semibold))
                    .foregroundStyle(Brand.ink)
                    .multilineTextAlignment(.center)

                Text("Prayer reminders, appearance and more will land here. Until then, your greeting name and app details are just below.")
                    .font(.system(size: 15))
                    .foregroundStyle(Brand.inkSoft)
                    .multilineTextAlignment(.center)
                    .lineSpacing(4)
                    .fixedSize(horizontal: false, vertical: true)

                soonChip
                    .padding(.top, 2)
            }
            .padding(.horizontal, 24)
            .padding(.vertical, 32)
        }
        .frame(maxWidth: .infinity)
        .clipShape(RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous))
        .accessibilityElement(children: .combine)
    }

    private var soonChip: some View {
        Text("COMING SOON")
            .font(.system(size: 10.5, weight: .bold))
            .tracking(1.5)
            .foregroundStyle(Color.white)
            .padding(.horizontal, 14)
            .padding(.vertical, 6)
            .background(Capsule().fill(Brand.green))
    }

    // MARK: - Profile (live, read-only)

    private var profileSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            SectionLabel(text: "Profile")

            Card(padding: 0) {
                VStack(spacing: 0) {
                    row(icon: "hand.wave",
                        title: "Greeting name",
                        subtitle: "Shown as “\(model.greeting)” on Home",
                        trailing: AnyView(
                            Text(model.firstName)
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(Brand.ink)
                        ))

                    Divider().overlay(Brand.line)

                    row(icon: "person.crop.circle",
                        title: "Edit name",
                        subtitle: "Coming soon — your name is read from your device for now",
                        trailing: AnyView(soonTag))
                }
            }
        }
    }

    // MARK: - Upcoming settings

    private var upcomingSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            SectionLabel(text: "More settings")

            Card(padding: 0) {
                VStack(spacing: 0) {
                    row(icon: "bell.badge",
                        title: "Prayer reminders",
                        subtitle: "A gentle nudge before Athan and Iqama",
                        trailing: AnyView(soonTag))

                    Divider().overlay(Brand.line)

                    row(icon: "moon.stars",
                        title: "Appearance",
                        subtitle: "Light and dark themes",
                        trailing: AnyView(soonTag))

                    Divider().overlay(Brand.line)

                    row(icon: "textformat.size",
                        title: "Text size",
                        subtitle: "Larger, easier-to-read prayer times",
                        trailing: AnyView(soonTag))

                    Divider().overlay(Brand.line)

                    row(icon: "wifi.slash",
                        title: "Offline & data",
                        subtitle: "Manage cached prayer times and events",
                        trailing: AnyView(soonTag))
                }
            }
        }
    }

    // MARK: - About

    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            SectionLabel(text: "About")

            Card(padding: 0) {
                VStack(spacing: 0) {
                    row(icon: "building.columns",
                        title: "Masjid As-Sunnah",
                        subtitle: "Lakemba NSW 2195, Australia",
                        trailing: AnyView(Color.clear.frame(width: 1, height: 1)))

                    Divider().overlay(Brand.line)

                    row(icon: "info.circle",
                        title: "Version",
                        subtitle: "Prayer times by Masjidbox · Events by the masjid",
                        trailing: AnyView(
                            Text(appVersion)
                                .font(.system(size: 14, weight: .medium))
                                .foregroundStyle(Brand.muted)
                        ))
                }
            }
        }
    }

    // MARK: - Pieces

    private func row(icon: String, title: String, subtitle: String,
                     trailing: AnyView) -> some View {
        HStack(alignment: .center, spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .fill(Brand.mist)
                    .frame(width: 40, height: 40)
                Image(systemName: icon)
                    .font(.system(size: 16, weight: .medium))
                    .foregroundStyle(Brand.green)
            }

            VStack(alignment: .leading, spacing: 3) {
                Text(title)
                    .font(.system(size: 15.5, weight: .semibold))
                    .foregroundStyle(Brand.ink)
                Text(subtitle)
                    .font(.system(size: 13))
                    .foregroundStyle(Brand.muted)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .fixedSize(horizontal: false, vertical: true)

            Spacer(minLength: 8)

            trailing
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 15)
        .contentShape(Rectangle())
        .accessibilityElement(children: .combine)
        .accessibilityLabel("\(title). \(subtitle)")
    }

    private var soonTag: some View {
        Text("SOON")
            .font(.system(size: 9.5, weight: .bold))
            .tracking(1.2)
            .foregroundStyle(Brand.green)
            .padding(.horizontal, 10)
            .padding(.vertical, 5)
            .background(Capsule().fill(Brand.mist))
            .overlay(Capsule().strokeBorder(Brand.green.opacity(0.25), lineWidth: 1))
    }

    private var appVersion: String {
        let info = Bundle.main.infoDictionary
        let short = info?["CFBundleShortVersionString"] as? String ?? "1.0"
        let build = info?["CFBundleVersion"] as? String ?? "1"
        return "\(short) (\(build))"
    }
}
