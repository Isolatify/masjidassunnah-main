import SwiftUI
import SafariServices

/// An in-app browser. The app has no webview of its own — this is only ever used
/// to open the masjid's donation and registration pages.
struct SafariView: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> SFSafariViewController {
        let controller = SFSafariViewController(url: url)
        controller.preferredControlTint = Brand.green
        controller.dismissButtonStyle = .close
        return controller
    }

    func updateUIViewController(_ controller: SFSafariViewController, context: Context) {}
}

/// Wrapper so the sheet can be driven by `.sheet(item:)`.
struct SafariItem: Identifiable {
    let id = UUID()
    let url: URL
}

extension View {
    /// Presents the in-app browser for whichever link was tapped.
    func safariSheet(_ item: Binding<SafariItem?>) -> some View {
        sheet(item: item) { item in
            SafariView(url: item.url)
                .ignoresSafeArea()
        }
    }
}
