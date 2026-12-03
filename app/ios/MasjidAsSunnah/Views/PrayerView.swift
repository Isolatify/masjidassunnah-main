import SwiftUI

/// Prayer: the live countdown, then one day's timetable behind left / right
/// day arrows that show the Gregorian and Hijri dates.
///
/// Timetable data arrives in weekly batches, so approaching either edge of the
/// loaded range quietly fetches the next week — the arrows keep working
/// without ever showing a dead end.
struct PrayerView: View {
    @EnvironmentObject private var model: AppModel

    /// The day being browsed, as a `yyyy-MM-dd` key.
    @State private var selectedKey: String = Sydney.todayKey
    /// The "today" we last saw, so midnight rollover only moves people who
    /// were actually looking at today.
    @State private var anchorKey: String = Sydney.todayKey
    /// Which way the last navigation went, so the transition slides with it.
    @State private var direction: Int = 1

    // MARK: - Derived

    private var todayKey: String { Sydney.key(for: model.now) }

    private var selectedDay: DayEntry? {
        model.days.first { $0.dateKey == selectedKey }
    }

    private var isViewingToday: Bool { selectedKey == todayKey }

    private var canGoPrevious: Bool {
        guard let key = Sydney.key(selectedKey, offsetBy: -1) else { return false }
        return model.days.contains { $0.dateKey == key }
    }

    private var canGoNext: Bool {
        guard let key = Sydney.key(selectedKey, offsetBy: 1) else { return false }
        return model.days.contains { $0.dateKey == key }
    }

    // MARK: - Body

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Metrics.sectionGap) {
                NextPrayerCard(state: model.nextPrayer,
                               now: model.now,
                               isTomorrow: model.nextPrayer?.isNextDay ?? false)

                if let notice = model.prayerNotice {
                    NoticeBar(text: notice, systemImage: "wifi.slash")
                }

                if model.days.isEmpty && !model.isRefreshing {
                    EmptyStateView(
                        title: "Prayer times unavailable",
                        message: "We couldn't load the timetable. Check your connection and try again.",
                        systemImage: "wifi.exclamationmark",
                        actionTitle: "Try again"
                    ) {
                        Task { await model.refresh() }
                    }
                } else {
                    dayNavigator
                    timetable
                }
            }
            .padding(.horizontal, Metrics.screenPadding)
            .padding(.top, 22)
            .padding(.bottom, 40)
        }
        .background(Brand.surface.ignoresSafeArea())
        .refreshable { await model.refresh() }
        .safeAreaInset(edge: .top, spacing: 0) {
            ScreenHeader(title: Tab.prayer.title)
        }
        .onChange(of: todayKey) { newToday in
            handleRollover(to: newToday)
        }
        .onChange(of: selectedKey) { key in
            Task { await model.prefetchWeekIfNeeded(near: key) }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Prayer")
    }

    // MARK: - Day navigator

    private var dayNavigator: some View {
        Card(padding: 0) {
            HStack(spacing: 8) {
                arrow("Previous day", systemImage: "chevron.left",
                      enabled: canGoPrevious) { go(-1) }

                VStack(spacing: 6) {
                    Text(gregorianLine)
                        .font(.system(size: 16.5, weight: .semibold))
                        .foregroundStyle(Brand.ink)
                        .multilineTextAlignment(.center)
                        .minimumScaleFactor(0.85)
                        .lineLimit(2)

                    if let day = selectedDay {
                        Text(day.hijriLine)
                            .font(.system(size: 14))
                            .foregroundStyle(Brand.inkSoft)
                            .multilineTextAlignment(.center)
                            .minimumScaleFactor(0.85)
                            .lineLimit(1)
                    }

                    if isViewingToday {
                        Text("TODAY")
                            .font(.system(size: 9.5, weight: .bold))
                            .tracking(1.3)
                            .foregroundStyle(Color.white)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .background(Capsule().fill(Brand.green))
                    } else {
                        Button {
                            go(to: todayKey)
                        } label: {
                            Text("Back to today")
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundStyle(Brand.green)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 4)
                                .background(Capsule().strokeBorder(Brand.green.opacity(0.4), lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Back to today")
                    }
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 4)
                .id(selectedKey)
                .transition(dayTransition)

                arrow("Next day", systemImage: "chevron.right",
                      enabled: canGoNext) { go(1) }
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 14)
        }
    }

    private func arrow(_ label: String, systemImage: String,
                       enabled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: systemImage)
                .font(.system(size: 15, weight: .semibold))
                .foregroundStyle(enabled ? Brand.green : Brand.muted.opacity(0.45))
                .frame(width: 42, height: 42)
                .background(Circle().fill(enabled ? Brand.mist : Brand.slab))
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .accessibilityLabel(label)
        .accessibilityHint(enabled ? "" : "No more days loaded yet")
    }

    // MARK: - Timetable

    private var timetable: some View {
        TodayTimetable(
            day: selectedDay,
            highlightKey: isViewingToday ? model.nextPrayer?.highlightedKey : nil,
            title: isViewingToday ? "Today's timetable" : "Timetable"
        )
        .id(selectedKey)
        .transition(dayTransition)
    }

    // MARK: - Motion

    /// Slides in the direction of travel, collapses to a plain fade under
    /// reduce-motion.
    private var dayTransition: AnyTransition {
        let offset: CGFloat = Motion.reduce ? 0 : (direction >= 0 ? 26 : -26)
        return .asymmetric(
            insertion: .opacity.combined(with: .offset(x: offset)),
            removal: .opacity.combined(with: .offset(x: -offset))
        )
    }

    // MARK: - Navigation

    private func go(_ delta: Int) {
        guard let newKey = Sydney.key(selectedKey, offsetBy: delta) else { return }
        go(to: newKey, direction: delta)
    }

    private func go(to newKey: String, direction: Int? = nil) {
        guard newKey != selectedKey,
              model.days.contains(where: { $0.dateKey == newKey }) else { return }
        if let direction { self.direction = direction }
        else { self.direction = newKey > selectedKey ? 1 : -1 }

        withAnimation(Motion.easeOut(0.34)) {
            selectedKey = newKey
        }
        Task { await model.prefetchWeekIfNeeded(near: newKey) }
    }

    /// Midnight rollover: only people who were looking at today follow the
    /// change; anyone who picked another day keeps the day they chose.
    private func handleRollover(to newToday: String) {
        guard newToday != anchorKey else { return }
        let wasViewingToday = selectedKey == anchorKey
        anchorKey = newToday
        guard wasViewingToday, newToday > selectedKey else { return }
        direction = 1
        withAnimation(Motion.easeOut(0.34)) {
            selectedKey = newToday
        }
    }

    // MARK: - Dates

    private var gregorianLine: String {
        if let day = selectedDay { return day.gregorianLine }
        guard let date = Sydney.startOfDay(forKey: selectedKey) else { return "" }
        let c = Sydney.calendar.dateComponents([.weekday, .day, .month, .year], from: date)
        let weekday = DayEntry.weekdayNames[(c.weekday ?? 1) - 1]
        let month = DayEntry.monthNames[(c.month ?? 1) - 1]
        return "\(weekday), \(DayEntry.ordinal(c.day ?? 1)) \(month) \(c.year ?? 0)"
    }
}
