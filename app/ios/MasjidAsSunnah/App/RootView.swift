import SwiftUI

/// Shows the branded splash until the first paint, then cross-fades into the tabs.
struct RootView: View {
    @EnvironmentObject private var model: AppModel

    var body: some View {
        ZStack {
            if model.phase == .ready {
                MainTabs()
                    .transition(.opacity)
            }

            if model.phase == .loading {
                LoadingView()
                    .transition(.opacity)
                    .zIndex(1)
            }
        }
        .animation(Motion.easeOut(0.55), value: model.phase)
        .task {
            await model.bootstrap()
        }
    }
}

enum Tab: String, CaseIterable, Identifiable {
    case home, prayer, events, settings
    var id: String { rawValue }

    var title: String {
        switch self {
        case .home: return "Home"
        case .prayer: return "Prayer"
        case .events: return "Events"
        case .settings: return "Settings"
        }
    }

    var systemImage: String {
        switch self {
        case .home: return "house.fill"
        case .prayer: return "clock"
        case .events: return "calendar"
        case .settings: return "gearshape"
        }
    }
}

/// The platform-default iOS tab bar, selection `#026839`.
/// The selection lives on the model so any screen can switch tabs — the
/// Events page's closing CTA jumps to Prayer.
struct MainTabs: View {
    @EnvironmentObject private var model: AppModel

    var body: some View {
        TabView(selection: $model.tab) {
            HomeView()
                .tag(Tab.home)
                .tabItem { Label(Tab.home.title, systemImage: Tab.home.systemImage) }

            PrayerView()
                .tag(Tab.prayer)
                .tabItem { Label(Tab.prayer.title, systemImage: Tab.prayer.systemImage) }

            EventsView()
                .tag(Tab.events)
                .tabItem { Label(Tab.events.title, systemImage: Tab.events.systemImage) }

            SettingsView()
                .tag(Tab.settings)
                .tabItem { Label(Tab.settings.title, systemImage: Tab.settings.systemImage) }
        }
        .tint(Brand.green)
    }
}
