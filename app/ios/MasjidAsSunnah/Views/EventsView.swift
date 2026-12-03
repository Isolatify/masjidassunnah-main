import SwiftUI

/// Events: a native, pixel-faithful port of the website's Events page — the
/// same hero, heading, tabs, toolbar, calendar, card grid, empty states and
/// closing CTA, rendered natively rather than in a webview.
///
/// One deliberate divergence: **View Details** opens the native
/// `EventDetailView` instead of the website, so the only control that ever
/// leaves the app is **Register**.
struct EventsView: View {
    @EnvironmentObject private var model: AppModel

    @State private var tab: EventsTab = .upcoming
    @State private var sort: EventsSort = .soonest
    @State private var search = ""
    @State private var audience = "All"
    @State private var calMonth: Date = EventsView.startOfMonth()
    @State private var selectedDay: String = Sydney.todayKey
    @State private var showAll = false
    @State private var detail: EventDisplay?
    /// Only ever set by a **Register** tap straight from a card — the detail
    /// screen presents its own browser.
    @State private var safari: SafariItem?

    /// The admin "home max": upcoming events are capped until expanded.
    private let homeMax = 7
    private let audienceFilters = ["All", "Brothers", "Sisters", "Youth", "Children"]

    // MARK: - Derived lists

    private var filtered: [EventDisplay] {
        model.events.filter(matches)
    }

    private var upcoming: [EventDisplay] { filtered.filter { !$0.isPast } }
    private var past: [EventDisplay] { filtered.filter { $0.isPast } }
    private var listFor: [EventDisplay] { tab == .past ? past : upcoming }

    private var allVisible: [EventDisplay] {
        sortList(tab == .past ? past : upcoming)
    }

    private var limit: Int {
        (tab == .upcoming && !showAll) ? homeMax : Int.max
    }

    private var visible: [EventDisplay] { Array(allVisible.prefix(limit)) }
    private var capped: Bool { visible.count < allVisible.count }

    private var isSearching: Bool {
        !search.trimmingCharacters(in: .whitespaces).isEmpty || audience != "All"
    }

    // MARK: - Body

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                hero

                VStack(alignment: .leading, spacing: Metrics.sectionGap) {
                    headingBlock
                    tabRow
                    toolbar
                    noticeIfNeeded

                    switch tab {
                    case .calendar:
                        calendarSection
                    case .upcoming, .past:
                        gridSection
                    }

                    if capped {
                        showAllRow
                    }

                    cta
                }
                .padding(.horizontal, Metrics.screenPadding)
                .padding(.top, 26)
                .padding(.bottom, 40)
            }
        }
        .background(Brand.surface.ignoresSafeArea())
        .scrollDismissesKeyboard(.immediately)
        .refreshable { await model.refresh() }
        .safeAreaInset(edge: .top, spacing: 0) {
            ScreenHeader(title: Tab.events.title)
        }
        .sheet(item: $detail) { display in
            EventDetailView(display: display)
        }
        .safariSheet($safari)
        .onChange(of: tab) { _ in showAll = false }
        .onChange(of: audience) { _ in showAll = false }
        .onChange(of: search) { _ in showAll = false }
        .onAppear { Task { await model.prefetchWeekIfNeeded(near: Sydney.todayKey) } }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Events")
    }

    // MARK: - Hero

    /// The scrolling page hero, sitting under the pinned green header so a tall
    /// masthead never eats the screen's pinned space. The copy lives *inside*
    /// the stack so the panel grows with it instead of clipping it.
    private var hero: some View {
        ZStack(alignment: .bottomLeading) {
            Brand.greenDeep
            GirihPattern(tint: .white, opacity: 0.06, spacing: 58)
            RadialGradient(
                colors: [Brand.green.opacity(0.55), .clear],
                startPoint: .bottom, endPoint: .top
            )
            heroText
        }
        .frame(maxWidth: .infinity, alignment: .bottomLeading)
        .frame(minHeight: 236, alignment: .bottomLeading)
        .clipped()
    }

    private var heroText: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("Events & Programmes")
                .font(.system(size: 11, weight: .medium))
                .tracking(3.5)
                .foregroundStyle(Brand.gold)
                .accessibilityAddTraits(.isHeader)

            Text("What's on at Masjid As Sunnah.")
                .font(.system(size: 34, weight: .bold))
                .tracking(-1)
                .foregroundStyle(.white)
                .lineSpacing(1.5)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 14)
                .accessibilityAddTraits(.isHeader)

            Text("From weekly classes and community gatherings to seasonal programmes — find what's happening, browse the calendar, and register your place.")
                .font(.system(size: 15.5))
                .foregroundStyle(Color.white.opacity(0.7))
                .lineSpacing(5)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 12)
        }
        .padding(.horizontal, Metrics.screenPadding)
        .padding(.top, 26)
        .padding(.bottom, 30)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Heading

    private var headingBlock: some View {
        VStack(alignment: .leading, spacing: 10) {
            EyebrowLabel(text: audience == "All" ? "All Programmes" : "\(audience)' Programmes")

            Text(heading)
                .font(.system(size: 33, weight: .semibold))
                .tracking(-0.8)
                .foregroundStyle(Brand.ink)
                .fixedSize(horizontal: false, vertical: true)
                .accessibilityAddTraits(.isHeader)

            Text(subtitle)
                .font(.system(size: 15.5))
                .foregroundStyle(Brand.inkSoft)
                .fixedSize(horizontal: false, vertical: true)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
    }

    private var heading: String {
        switch tab {
        case .calendar:  return "What's on this month."
        case .past:      return "Recently passed."
        case .upcoming:  return audience == "All"
            ? "Upcoming & ongoing."
            : "For the \(audience.lowercased())."
        }
    }

    private var subtitle: String {
        if !model.eventsLoaded { return "Loading programmes…" }
        switch tab {
        case .calendar:
            return "Tap a day to see what's on."
        case .past:
            return "\(past.count) programme\(past.count == 1 ? "" : "s") recently held."
        case .upcoming:
            if capped {
                return "Showing \(visible.count) of \(allVisible.count) programmes."
            }
            return "\(listFor.count) programme\(listFor.count == 1 ? "" : "s") listed."
        }
    }

    // MARK: - Tabs

    private var tabRow: some View {
        HStack(spacing: 0) {
            ForEach(EventsTab.allCases) { item in
                Button {
                    withAnimation(Motion.easeOut(0.24)) { tab = item }
                } label: {
                    VStack(spacing: 9) {
                        Text(item.label)
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(tab == item ? Brand.green : Brand.muted)
                            .padding(.horizontal, 16)
                            .padding(.top, 14)
                        Capsule()
                            .fill(tab == item ? Brand.green : .clear)
                            .frame(height: 2)
                    }
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(item.label)
                .accessibilityAddTraits(tab == item ? [.isSelected] : [])
            }
            Spacer(minLength: 0)
        }
        .overlay(alignment: .bottom) {
            Rectangle().fill(Brand.line).frame(height: 1)
        }
    }

    // MARK: - Toolbar

    private var toolbar: some View {
        VStack(alignment: .leading, spacing: 14) {
            searchField

            FlowLayout(spacing: 8) {
                ForEach(audienceFilters, id: \.self) { filter in
                    pill(filter, selected: audience == filter) {
                        withAnimation(Motion.easeOut(0.2)) { audience = filter }
                    }
                }
            }

            if tab != .calendar {
                sortMenu
            }
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .fill(Brand.surface)
        )
        .overlay(
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .strokeBorder(Brand.line, lineWidth: 1)
        )
    }

    private var searchField: some View {
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass")
                .font(.system(size: 15, weight: .bold))
                .foregroundStyle(Brand.muted)

            TextField("Search events…", text: $search)
                .font(.system(size: 14.5))
                .foregroundStyle(Brand.ink)
                .autocorrectionDisabled()
                .textInputAutocapitalization(.never)

            if !search.isEmpty {
                Button {
                    search = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .font(.system(size: 16))
                        .foregroundStyle(Brand.muted)
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Clear search")
            }
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 12)
        .background(Capsule().fill(Brand.slab))
    }

    private func pill(_ label: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(selected ? Color.white : Brand.inkSoft)
                .padding(.horizontal, 16)
                .padding(.vertical, 8)
                .background(Capsule().fill(selected ? Brand.green : Brand.surface))
                .overlay(
                    Capsule().strokeBorder(selected ? Brand.green : Brand.line, lineWidth: 1)
                )
                .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(label) audience filter")
        .accessibilityAddTraits(selected ? [.isSelected] : [])
    }

    private var sortMenu: some View {
        Menu {
            Picker("Sort programmes", selection: $sort) {
                ForEach(EventsSort.allCases) { option in
                    Text(option.label).tag(option)
                }
            }
        } label: {
            HStack(spacing: 8) {
                Image(systemName: "arrow.up.arrow.down")
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(Brand.muted)
                Text(sort.label)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(Brand.inkSoft)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 9)
            .background(Capsule().strokeBorder(Brand.line, lineWidth: 1))
        }
        .accessibilityLabel("Sort programmes")
    }

    @ViewBuilder
    private var noticeIfNeeded: some View {
        if let notice = model.eventsNotice {
            NoticeBar(text: notice, systemImage: "wifi.slash")
        }
    }

    // MARK: - Grid

    @ViewBuilder
    private var gridSection: some View {
        if !model.eventsLoaded {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 260), spacing: 16)],
                      spacing: 16) {
                ForEach(0..<3, id: \.self) { _ in skeletonCard }
            }
        } else if visible.isEmpty {
            // Two branches rather than a ternary on the closures — clearer and
            // unambiguous to the type checker.
            if isSearching {
                EmptyStateView(
                    title: tab == .past ? "No past events yet" : "No events found",
                    message: emptyMessage,
                    systemImage: tab == .past ? "calendar.badge.checkmark" : "calendar",
                    actionTitle: "Clear filters",
                    action: clearFilters
                )
            } else {
                EmptyStateView(
                    title: tab == .past ? "No past events yet" : "No events found",
                    message: emptyMessage,
                    systemImage: tab == .past ? "calendar.badge.checkmark" : "calendar"
                )
            }
        } else {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 260), spacing: 16)],
                      spacing: 16) {
                ForEach(Array(visible.enumerated()), id: \.element.id) { index, display in
                    EventCard(display: display,
                              entranceDelay: Double(index % 3) * 0.09,
                              onOpenDetail: { detail = $0 },
                              onRegister: { safari = SafariItem(url: $0) })
                }
            }
            .transition(.opacity)
        }
    }

    private func clearFilters() {
        withAnimation(Motion.easeOut(0.2)) {
            search = ""
            audience = "All"
        }
    }

    private var emptyMessage: String {
        if isSearching { return "Try adjusting your search or filters." }
        if tab == .past { return "Programmes you've attended will be listed here." }
        return "New events will be announced soon. Follow our social media for the latest updates."
    }

    private var skeletonCard: some View {
        VStack(alignment: .leading, spacing: 0) {
            SkeletonBlock(width: nil, height: 180, radius: 0)
            VStack(alignment: .leading, spacing: 12) {
                SkeletonBlock(width: 180, height: 17)
                SkeletonBlock(width: nil, height: 13)
                SkeletonBlock(width: 140, height: 13)
                SkeletonBlock(width: 120, height: 36, radius: 18)
            }
            .padding(22)
        }
        .background(Brand.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .strokeBorder(Brand.line, lineWidth: 1)
        )
        .accessibilityLabel("Loading event")
    }

    private var showAllRow: some View {
        HStack {
            Spacer()
            Button {
                withAnimation(Motion.easeOut(0.3)) { showAll = true }
            } label: {
                Text("Show all \(allVisible.count) events")
            }
            .buttonStyle(SecondaryButtonStyle())
            .accessibilityLabel("Show all \(allVisible.count) events")
            Spacer()
        }
        .padding(.top, 6)
    }

    // MARK: - Calendar

    private var calendarSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            calendarCard
            selectedDayCard
        }
        .transition(.opacity)
    }

    private var calendarCard: some View {
        VStack(spacing: 0) {
            monthHeader
            weekdayHeader
            grid
        }
        .background(
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .fill(Brand.surface)
        )
        .overlay(
            RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous)
                .strokeBorder(Brand.line, lineWidth: 1)
        )
        .clipShape(RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous))
        .softShadow()
    }

    private var monthHeader: some View {
        HStack(spacing: 10) {
            monthArrow("Previous month", systemImage: "chevron.left") {
                shiftMonth(-1)
            }

            Text(monthLabel)
                .font(.system(size: 15.5, weight: .semibold))
                .foregroundStyle(Brand.ink)
                .frame(maxWidth: .infinity)

            Button {
                let today = Date()
                withAnimation(Motion.easeOut(0.24)) {
                    calMonth = Self.startOfMonth(from: today)
                    selectedDay = Sydney.key(for: today)
                }
            } label: {
                Text("TODAY")
                    .font(.system(size: 11, weight: .semibold))
                    .tracking(1.3)
                    .foregroundStyle(Color.white)
                    .padding(.horizontal, 13)
                    .padding(.vertical, 7)
                    .background(Capsule().fill(Brand.green))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Jump to this month")

            monthArrow("Next month", systemImage: "chevron.right") {
                shiftMonth(1)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .overlay(alignment: .bottom) { Rectangle().fill(Brand.line).frame(height: 1) }
    }

    private func monthArrow(_ label: String, systemImage: String,
                            action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: systemImage)
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(Brand.inkSoft)
                .frame(width: 34, height: 34)
                .background(Circle().fill(Brand.slab))
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }

    private var weekdayHeader: some View {
        HStack(spacing: 0) {
            ForEach(["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"], id: \.self) { day in
                Text(day.uppercased())
                    .font(.system(size: 10.5, weight: .semibold))
                    .tracking(1.4)
                    .foregroundStyle(Brand.muted)
                    .frame(maxWidth: .infinity)
            }
        }
        .padding(.vertical, 11)
        .background(Brand.slab.opacity(0.5))
        .overlay(alignment: .bottom) { Rectangle().fill(Brand.line).frame(height: 1) }
    }

    private var grid: some View {
        let cells = calendarCells
        return LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 0), count: 7),
                         spacing: 0) {
            ForEach(Array(cells.enumerated()), id: \.offset) { index, cell in
                dayCell(cell, index: index)
            }
        }
    }

    @ViewBuilder
    private func dayCell(_ cell: CalendarDay?, index: Int) -> some View {
        let isRowEnd = index % 7 == 6

        if let cell {
            Button {
                withAnimation(Motion.easeOut(0.22)) { selectedDay = cell.key }
            } label: {
                VStack(alignment: .leading, spacing: 6) {
                    Text("\(cell.day)")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(cell.key == Sydney.todayKey ? .white : Brand.inkSoft)
                        .frame(width: 28, height: 28)
                        .background(
                            Circle().fill(cell.key == Sydney.todayKey ? Brand.green : .clear)
                        )

                    HStack(spacing: 4) {
                        ForEach(cell.events.prefix(3), id: \.id) { event in
                            Circle()
                                .fill(dotColor(for: event))
                                .frame(width: 6, height: 6)
                        }
                        if cell.events.count > 3 {
                            Text("+\(cell.events.count - 3)")
                                .font(.system(size: 10))
                                .foregroundStyle(Brand.muted)
                        }
                    }
                    Spacer(minLength: 0)
                }
                .padding(8)
                .frame(maxWidth: .infinity, minHeight: 88, alignment: .topLeading)
                .background(cell.key == selectedDay ? Brand.mist.opacity(0.55) : Color.clear)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .overlay(alignment: .bottom) { Rectangle().fill(Brand.line).frame(height: 1) }
            .overlay(alignment: .trailing) {
                if !isRowEnd { Rectangle().fill(Brand.line).frame(width: 1) }
            }
            .accessibilityLabel("\(cell.day) — \(cell.events.count) programme(s)")
        } else {
            Color.clear
                .frame(minHeight: 88)
                .background(Brand.slab.opacity(0.4))
                .overlay(alignment: .bottom) { Rectangle().fill(Brand.line).frame(height: 1) }
                .overlay(alignment: .trailing) {
                    if !isRowEnd { Rectangle().fill(Brand.line).frame(width: 1) }
                }
                .accessibilityHidden(true)
        }
    }

    private var selectedDayCard: some View {
        Card(padding: 20) {
            VStack(alignment: .leading, spacing: 0) {
                EyebrowLabel(text: "Selected day", showRules: false)

                Text(selectedDayTitle)
                    .font(.system(size: 25, weight: .bold))
                    .tracking(-0.5)
                    .foregroundStyle(Brand.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 8)
                    .accessibilityAddTraits(.isHeader)

                if selectedEvents.isEmpty {
                    Text("Nothing scheduled on this day. Tap another day with a dot to see its programmes.")
                        .font(.system(size: 14.5))
                        .foregroundStyle(Brand.muted)
                        .lineSpacing(4)
                        .fixedSize(horizontal: false, vertical: true)
                        .padding(.top, 18)
                } else {
                    VStack(spacing: 10) {
                        ForEach(selectedEvents) { display in
                            Button {
                                detail = display
                            } label: {
                                selectedRow(display)
                            }
                            .buttonStyle(.plain)
                            .accessibilityLabel("View \(display.title)")
                        }
                    }
                    .padding(.top, 18)
                }
            }
        }
    }

    private func selectedRow(_ display: EventDisplay) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Circle()
                .fill(dotColor(for: display))
                .frame(width: 8, height: 8)
                .padding(.top, 6)

            VStack(alignment: .leading, spacing: 3) {
                Text(display.title)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(Brand.ink)
                    .lineLimit(2)
                    .fixedSize(horizontal: false, vertical: true)

                Text(subtitleFor(display))
                    .font(.system(size: 13))
                    .foregroundStyle(Brand.muted)
                    .lineLimit(2)
                    .fixedSize(horizontal: false, vertical: true)
            }
            Spacer(minLength: 0)
        }
        .padding(14)
        .background(
            RoundedRectangle(cornerRadius: Metrics.tileRadius, style: .continuous)
                .fill(Brand.slab)
        )
        .overlay(
            RoundedRectangle(cornerRadius: Metrics.tileRadius, style: .continuous)
                .strokeBorder(Brand.line, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    private func subtitleFor(_ display: EventDisplay) -> String {
        var parts = [display.displayDate]
        if let location = display.location, !location.isEmpty { parts.append(location) }
        return parts.joined(separator: " · ")
    }

    // MARK: - CTA

    /// The closing CTA. The copy sits inside the panel so it always contributes
    /// to its height — an overlay would be clipped instead of growing it.
    private var cta: some View {
        ZStack {
            Brand.greenDeep
            GirihPattern(tint: .white, opacity: 0.06, spacing: 58)
            RadialGradient(
                colors: [Brand.green.opacity(0.5), .clear],
                startPoint: .bottom, endPoint: .center
            )

            VStack(spacing: 0) {
                EyebrowLabel(text: "Stay in the loop",
                             color: Brand.gold,
                             ruleColor: Brand.gold.opacity(0.7),
                             tracking: 3.5)

                Text("Never miss a gathering.")
                    .font(.system(size: 32, weight: .bold))
                    .tracking(-0.9)
                    .foregroundStyle(.white)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 16)
                    .accessibilityAddTraits(.isHeader)

                Text("Upcoming programmes, events and reflections — no clutter, just the community's calendar.")
                    .font(.system(size: 15.5))
                    .foregroundStyle(Color.white.opacity(0.65))
                    .multilineTextAlignment(.center)
                    .lineSpacing(5)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 14)

                Button {
                    withAnimation(Motion.easeOut(0.3)) { model.tab = .prayer }
                } label: {
                    Text("Prayer times")
                }
                .buttonStyle(GhostOnGreenButtonStyle())
                .padding(.top, 26)
                .accessibilityLabel("Open prayer times")
            }
            .padding(.horizontal, 26)
            .padding(.top, 34)
            .padding(.bottom, 34)
        }
        .frame(maxWidth: .infinity)
        .frame(minHeight: 300)
        .clipShape(RoundedRectangle(cornerRadius: Metrics.cardRadius, style: .continuous))
        .padding(.top, 6)
    }

    // MARK: - Filtering & sorting

    private func matches(_ display: EventDisplay) -> Bool {
        let query = search.trimmingCharacters(in: .whitespaces).lowercased()
        if !query.isEmpty {
            let haystack = [
                display.title,
                display.description ?? "",
                display.location ?? ""
            ].joined(separator: " ").lowercased()
            if !haystack.contains(query) { return false }
        }

        if audience != "All" {
            let list = display.event.audience ?? []
            if !list.contains("All") && !list.contains(audience) { return false }
        }
        return true
    }

    private func sortList(_ list: [EventDisplay]) -> [EventDisplay] {
        var arr = list
        switch sort {
        case .az:
            arr.sort { $0.title.localizedCaseInsensitiveCompare($1.title) == .orderedAscending }
        case .recent:
            arr.sort { $0.createdKey > $1.createdKey }
        case .soonest:
            if tab == .past {
                arr.sort { ($0.lastDate ?? .distantPast) > ($1.lastDate ?? .distantPast) }
            } else {
                arr.sort { $0.sortKey < $1.sortKey }
            }
        }
        return arr
    }

    // MARK: - Calendar data

    private var calendarCells: [CalendarDay?] {
        let calendar = Sydney.calendar
        guard let first = calendar.date(
            from: calendar.dateComponents([.year, .month], from: calMonth)
        ),
        let range = calendar.range(of: .day, in: .month, for: first)
        else { return [] }

        let startShift = (calendar.component(.weekday, from: first) + 6) % 7
        var cells: [CalendarDay?] = Array(repeating: nil, count: startShift)

        // Precompute each event's day keys once — the grid asks repeatedly.
        // `uniquingKeysWith` guards against a duplicate id in the feed: a crash
        // here would take the whole calendar down.
        let keysByEvent: [String: Set<String>] = Dictionary(
            filtered.map { display in
                (display.id, Set(display.occurrences.map { Sydney.key(for: $0) }))
            },
            uniquingKeysWith: { first, _ in first }
        )

        for day in range {
            guard let date = calendar.date(byAdding: .day, value: day - 1, to: first) else { continue }
            let key = Sydney.key(for: date)
            let eventsOnDay = filtered.filter { keysByEvent[$0.id]?.contains(key) ?? false }
            cells.append(CalendarDay(key: key, day: day, events: eventsOnDay))
        }

        while cells.count % 7 != 0 { cells.append(nil) }
        return cells
    }

    private var selectedEvents: [EventDisplay] {
        filtered.filter { display in
            display.occurrences.contains { Sydney.key(for: $0) == selectedDay }
        }
        .sorted { $0.title < $1.title }
    }

    private var selectedDayTitle: String {
        guard let date = Sydney.startOfDay(forKey: selectedDay) else { return "" }
        let format = DateFormatter()
        format.locale = Locale(identifier: "en_AU")
        format.timeZone = Sydney.timeZone
        format.dateFormat = "EEEE, d MMMM"
        return format.string(from: date)
    }

    private var monthLabel: String {
        let format = DateFormatter()
        format.locale = Locale(identifier: "en_AU")
        format.timeZone = Sydney.timeZone
        format.dateFormat = "LLLL yyyy"
        return format.string(from: calMonth)
    }

    private func shiftMonth(_ delta: Int) {
        let calendar = Sydney.calendar
        guard let next = calendar.date(byAdding: .month, value: delta, to: calMonth) else { return }
        withAnimation(Motion.easeOut(0.24)) { calMonth = next }
    }

    private func dotColor(for display: EventDisplay) -> Color {
        let audience = display.event.audience ?? []
        if audience.contains("Brothers")  { return Brand.green }
        if audience.contains("Sisters")   { return Color(hex: 0xEC4899) }
        if audience.contains("Youth")     { return Color(hex: 0x3B82F6) }
        if audience.contains("Children")  { return Color(hex: 0xA855F7) }
        return Color(hex: 0x10B981)
    }

    // MARK: - Helpers

    static func startOfMonth(from date: Date = Date()) -> Date {
        let calendar = Sydney.calendar
        return calendar.date(
            from: calendar.dateComponents([.year, .month], from: date)
        ) ?? date
    }
}

// MARK: - Tab / sort options

private enum EventsTab: String, CaseIterable, Identifiable {
    case upcoming, calendar, past
    var id: String { rawValue }

    var label: String {
        switch self {
        case .upcoming: return "Upcoming"
        case .calendar: return "Calendar"
        case .past:     return "Recently passed"
        }
    }
}

private enum EventsSort: String, CaseIterable, Identifiable {
    case soonest, recent, az
    var id: String { rawValue }

    var label: String {
        switch self {
        case .soonest: return "Soonest first"
        case .recent:  return "Recently added"
        case .az:      return "Title A–Z"
        }
    }
}

/// One day of the calendar grid.
private struct CalendarDay {
    let key: String
    let day: Int
    let events: [EventDisplay]
}

// MARK: - Flow layout

/// Wraps the audience filter pills onto new lines as space runs out — the
/// native equivalent of the site's `flex-wrap`.
struct FlowLayout: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        place(proposal: proposal, subviews: subviews).size
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize,
                       subviews: Subviews, cache: inout ()) {
        let result = place(proposal: proposal, subviews: subviews)
        for (index, position) in result.positions {
            subviews[index].place(
                at: CGPoint(x: bounds.minX + position.x, y: bounds.minY + position.y),
                proposal: .unspecified
            )
        }
    }

    private func place(proposal: ProposedViewSize, subviews: Subviews)
        -> (size: CGSize, positions: [(index: Int, point: CGPoint)]) {
        let maxWidth = proposal.width ?? .infinity
        var positions: [(index: Int, point: CGPoint)] = []
        var x: CGFloat = 0
        var y: CGFloat = 0
        var rowHeight: CGFloat = 0
        var widestRow: CGFloat = 0

        for (index, subview) in subviews.enumerated() {
            let size = subview.sizeThatFits(.unspecified)

            if x > 0, x + size.width > maxWidth {
                x = 0
                y += rowHeight + spacing
                rowHeight = 0
            }

            positions.append((index, CGPoint(x: x, y: y)))
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
            widestRow = max(widestRow, x - spacing)
        }

        return (CGSize(width: widestRow, height: y + rowHeight), positions)
    }
}

// MARK: - Button on green

/// The outline button used on the dark green CTA panel.
struct GhostOnGreenButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 14, weight: .semibold))
            .foregroundStyle(configuration.isPressed ? Brand.gold : .white)
            .padding(.horizontal, 26)
            .padding(.vertical, 13)
            .background(Capsule().fill(configuration.isPressed ? Color.white.opacity(0.12) : .clear))
            .overlay(
                Capsule().strokeBorder(
                    configuration.isPressed ? Brand.gold : Color.white.opacity(0.3),
                    lineWidth: 1
                )
            )
            .scaleEffect(configuration.isPressed && !Motion.reduce ? 0.97 : 1)
            .animation(Motion.easeOut(0.16), value: configuration.isPressed)
    }
}
