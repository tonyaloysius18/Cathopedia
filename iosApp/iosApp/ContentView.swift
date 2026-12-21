import UIKit
import SwiftUI
import Shared
import WidgetKit
import GoogleSignIn

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController(onWidgetFeed: saveWidgetFeed)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

/// Stores the days the widget shows (Kotlin: WidgetPublisher) where the extension can read them.
private func saveWidgetFeed(_ json: String) {
    guard let folder = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: "group.com.ynotlabs.cathopedia") else { return }
    let file = folder.appendingPathComponent("widget_feed.json")
    let data = Data(json.utf8)
    // iOS limits how often widgets may reload, so only a feed that changed asks for one.
    if let old = try? Data(contentsOf: file), old == data { return }
    try? data.write(to: file, options: .atomic)
    WidgetCenter.shared.reloadAllTimelines()
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
            // A widget tap arrives as cathopedia://mass, a group invite as cathopedia://join/<code>
            // or https://cathopedia-app.web.app/j/<code>. Anything else is Google sign-in coming back.
            .onOpenURL { url in
                if (url.scheme == "cathopedia" && url.host == "join") || url.host == "cathopedia-app.web.app" {
                    if let code = JoinLinks.shared.codeOf(text: url.absoluteString) {
                        LaunchLink.shared.open(target: LaunchLink.shared.join(code: code))
                    }
                } else if url.scheme == "cathopedia" {
                    LaunchLink.shared.open(target: url.host)
                } else {
                    GIDSignIn.sharedInstance.handle(url)
                }
            }
            // A tapped invite link opens the app through Universal Links.
            .onContinueUserActivity(NSUserActivityTypeBrowsingWeb) { activity in
                if let url = activity.webpageURL, let code = JoinLinks.shared.codeOf(text: url.absoluteString) {
                    LaunchLink.shared.open(target: LaunchLink.shared.join(code: code))
                }
            }
    }
}
