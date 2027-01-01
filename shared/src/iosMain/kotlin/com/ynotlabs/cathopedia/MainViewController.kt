package com.ynotlabs.cathopedia

import androidx.compose.ui.window.ComposeUIViewController
import com.ynotlabs.cathopedia.data.DatabaseDriverFactory
import com.ynotlabs.cathopedia.data.RemoteCache
import com.ynotlabs.cathopedia.data.RemotePictures
import com.ynotlabs.cathopedia.di.AppContainer
import com.ynotlabs.cathopedia.notifications.FeastNotificationScheduler
import com.ynotlabs.cathopedia.widget.WidgetPublisher
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

/** [onWidgetFeed] stores the home screen widget's feed in the App Group; WidgetKit is Swift-only. */
fun MainViewController(onWidgetFeed: (String) -> Unit): UIViewController {
    WidgetPublisher.publish = onWidgetFeed
    val container = AppContainer(DatabaseDriverFactory())
    RemoteCache.directory = ((NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true)
        .firstOrNull() as? String) ?: NSTemporaryDirectory()) + "/remote"
    RemotePictures.directory = ((NSSearchPathForDirectoriesInDomains(NSCachesDirectory, NSUserDomainMask, true)
        .firstOrNull() as? String) ?: NSTemporaryDirectory()) + "/pictures"
    val notificationScheduler = FeastNotificationScheduler()
    return ComposeUIViewController { App(container, notificationScheduler) }
}
