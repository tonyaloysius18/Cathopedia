import SwiftUI
import Shared
import UserNotifications

@main
struct iOSApp: App {
    private let notificationTaps = NotificationTaps()

    init() {
        UNUserNotificationCenter.current().delegate = notificationTaps
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

/// Opens the page a reminder is about when it is tapped (Kotlin: UpcomingFeastNotification.link).
private final class NotificationTaps: NSObject, UNUserNotificationCenterDelegate {
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        LaunchLink.shared.open(target: response.notification.request.content.userInfo["link"] as? String)
        completionHandler()
    }
}
