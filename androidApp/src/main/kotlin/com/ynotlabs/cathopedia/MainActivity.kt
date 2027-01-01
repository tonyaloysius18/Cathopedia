package com.ynotlabs.cathopedia

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ynotlabs.cathopedia.data.DatabaseDriverFactory
import com.ynotlabs.cathopedia.data.RemoteCache
import com.ynotlabs.cathopedia.data.RemotePictures
import com.ynotlabs.cathopedia.di.AppContainer
import com.ynotlabs.cathopedia.groups.JoinLinks
import com.ynotlabs.cathopedia.notifications.FeastNotificationScheduler
import com.ynotlabs.cathopedia.widget.LaunchLink
import com.ynotlabs.cathopedia.widget.TodayWidget
import com.ynotlabs.cathopedia.widget.WidgetPublisher

class MainActivity : ComponentActivity() {
    // Constructed before setContent — it registers an ActivityResultLauncher,
    // which must happen before the activity reaches STARTED.
    private val notificationScheduler = FeastNotificationScheduler(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = AppContainer(DatabaseDriverFactory(applicationContext))
        RemoteCache.directory = java.io.File(filesDir, "remote").path
        RemotePictures.directory = java.io.File(cacheDir, "pictures").path

        WidgetPublisher.publish = { json -> TodayWidget.store(applicationContext, json) }
        // A rotation redelivers the launching intent; only a fresh start should follow its link.
        if (savedInstanceState == null) LaunchLink.open(linkOf(intent))

        setContent {
            App(container, notificationScheduler)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        LaunchLink.open(linkOf(intent))
    }

    /** A widget or reminder tap, or a pilgrimage group invite link. */
    private fun linkOf(intent: Intent): String? =
        intent.getStringExtra(TodayWidget.EXTRA_OPEN)
            ?: intent.dataString?.let(JoinLinks::codeOf)?.let(LaunchLink::join)
}
