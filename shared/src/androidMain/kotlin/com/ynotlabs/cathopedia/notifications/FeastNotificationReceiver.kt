package com.ynotlabs.cathopedia.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ynotlabs.cathopedia.shared.R

/** Fired by the [android.app.AlarmManager] alarms [FeastAlarms] schedules ahead of time. */
class FeastNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(FeastAlarms.EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(FeastAlarms.EXTRA_BODY).orEmpty()
        val requestId = intent.getIntExtra(FeastAlarms.EXTRA_REQUEST_ID, 0)

        val canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!canPost) return

        // Opens the app, on the page the reminder is about if it has one.
        // An explicit intent, not the launcher's: that one would only bring a running app forward.
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
            ?.let { Intent().setComponent(it).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
            ?.putExtra(FeastAlarms.EXTRA_OPEN, intent.getStringExtra(FeastAlarms.EXTRA_OPEN))
            ?.let {
                PendingIntent.getActivity(context, requestId, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            }

        val notification = NotificationCompat.Builder(context, FeastAlarms.CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(requestId, notification)
    }
}
