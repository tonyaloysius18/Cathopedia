import SwiftUI
import Shared
import UserNotifications
import FirebaseCore
import GoogleSignIn

@main
struct iOSApp: App {
    private let notificationTaps = NotificationTaps()

    init() {
        UNUserNotificationCenter.current().delegate = notificationTaps
        // Pilgrimage groups (Firebase project cathopedia-app). The rest of the app never talks to Firebase.
        FirebaseApp.configure()
        SignInSheets.install()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

/// Opens the page a reminder is about when it is tapped (Kotlin: UpcomingFeastNotification.link).
private final class NotificationTaps: NSObject, UNUserNotificationCenterDelegate {
    /// Without this, iOS keeps silent about a reminder that comes while the app is open.
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound])
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        LaunchLink.shared.open(target: response.notification.request.content.userInfo["link"] as? String)
        completionHandler()
    }
}
