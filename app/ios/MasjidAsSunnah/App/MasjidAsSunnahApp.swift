import SwiftUI

@main
struct MasjidAsSunnahApp: App {
    @StateObject private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(model)
                .tint(Brand.green)
        }
    }
}
