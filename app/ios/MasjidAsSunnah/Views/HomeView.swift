import SwiftUI

/// Home: greeting → next prayer → today's timetable → three nearest events →
/// donate → hadith of the day.
struct HomeView: View {
    @EnvironmentObject private var model: AppModel
    @State private var safari: SafariItem?
    @State private var detail: EventDisplay?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Metrics.sectionGap) {
                greeting

                if let notice = model.prayerNotice {
                    NoticeBar(text: notice, systemImage: "wifi.slash")
                }

                NextPrayerCard(state: model.nextPrayer,
                               now: model.now,
                               isTomorrow: model.nextPrayer?.isNextDay ?? false)

                TodayTimetable(day: model.today,
                               highlightKey: model.nextPrayer?.highlightedKey)

                eventsSection

                DonateCard { open($0) }

                HadithCard(hadith: model.hadith)
            }
            .padding(.horizontal, Metrics.screenPadding)
            .padding(.top, 22)
            .padding(.bottom, 40)
        }
        .background(Brand.surface.ignoresSafeArea())
        .scrollDismissesKeyboard(.immediately)
        .refreshable { await model.refresh() }
        .safeAreaInset(edge: .top, spacing: 0) {
            ScreenHeader(title: "", showsLogo: true, textured: true)
        }
        .sheet(item: $detail) { display in
            EventDetailView(display: display)
        }
        .safariSheet($safari)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Home")
    }

    // MARK: - Greeting

    private var greeting: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(model.greeting)
                .font(.system(size: 27, weight: .bold))
                .tracking(-0.5)
                .foregroundStyle(Brand.ink)
                .contentTransition(.opacity)
                .id(model.firstName)

            Text(blessing)
                .font(.system(size: 15))
                .foregroundStyle(Brand.inkSoft)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isHeader)
    }

    private var blessing: String {
        let hour = Sydney.calendar.component(.hour, from: model.now)
        switch hour {
        case 0..<12: return "A peaceful morning to you."
        case 12..<17: return "A blessed afternoon to you."
        case 17..<21: return "A blessed evening to you."
        default:     return "A restful night to you."
        }
    }

    // MARK: - Events

    private var eventsSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(alignment: .firstTextBaseline) {
                SectionLabel(text: "Upcoming events")
                Spacer(minLength: 12)
            }

            if let notice = model.eventsNotice {
                NoticeBar(text: notice, systemImage: "wifi.slash")
            }

            if model.events.isEmpty && !model.isRefreshing {
                EmptyStateView(
                    title: "No upcoming events",
                    message: "New programmes will be announced soon. Follow our social media for the latest updates.",
                    systemImage: "calendar"
                )
            } else if model.upcomingEvents.isEmpty {
                // Loaded, but everything on the books has already passed.
                EmptyStateView(
                    title: "Nothing scheduled just now",
                    message: "Check back soon — the community calendar is updated regularly.",
                    systemImage: "calendar.badge.clock"
                )
            } else {
                VStack(spacing: 16) {
                    ForEach(Array(model.upcomingEvents.enumerated()), id: \.element.id) { index, display in
                        EventCard(display: display,
                                  entranceDelay: Double(index) * 0.09,
                                  onOpenDetail: { detail = $0 },
                                  onRegister: { open($0) })
                    }
                }
            }
        }
    }

    private func open(_ url: URL) {
        safari = SafariItem(url: url)
    }
}
