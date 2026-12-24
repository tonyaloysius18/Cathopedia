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
import androidx.core.graphics.drawable.toBitmap
import com.ynotlabs.cathopedia.shared.R
import java.time.Duration
import java.time.LocalDateTime

private const val GROUP = "reminders"
private const val SUMMARY_ID = -1
private const val GOLD = 0xFFC9A24A.toInt()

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

        val notification = NotificationCompat.Builder(context, FeastAlarms.CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setLargeIcon(context.packageManager.getApplicationIcon(context.packageName).toBitmap())
            .setColor(GOLD)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(open(context, requestId, intent.getStringExtra(FeastAlarms.EXTRA_OPEN)))
            .setAutoCancel(true)
            .setGroup(GROUP)
            // "Today's readings" and "Morning prayer" mean nothing tomorrow.
            .setTimeoutAfter(untilEndOfDay())
            .build()

        val manager = NotificationManagerCompat.from(context)
        manager.notify(requestId, notification)
        if (manager.activeNotifications.count { it.notification.group == GROUP && it.id != SUMMARY_ID } > 1) {
            manager.notify(SUMMARY_ID, summary(context))
        }
    }

    /**
     * Holds several waiting reminders together. Without one Android makes its own, and a tap on that
     * clears them all. A tap on this one opens the app and leaves them there; the arrow unfolds them.
     */
    private fun summary(context: Context) = NotificationCompat.Builder(context, FeastAlarms.CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setColor(GOLD)
        .setContentIntent(open(context, SUMMARY_ID, link = null))
        .setGroup(GROUP)
        .setGroupSummary(true)
        .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
        .setTimeoutAfter(untilEndOfDay())
        .build()

    /**
     * Opens the app, on the page the reminder is about if it has one.
     * An explicit intent, not the launcher's: that one would only bring a running app forward.
     */
    private fun open(context: Context, requestId: Int, link: String?): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
            ?.let { Intent().setComponent(it).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
            ?.putExtra(FeastAlarms.EXTRA_OPEN, link)
            ?.let {
                PendingIntent.getActivity(context, requestId, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            }

    /** At least three hours, for a prayer late in the evening. */
    private fun untilEndOfDay(): Long {
        val now = LocalDateTime.now()
        return maxOf(Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()), Duration.ofHours(3)).toMillis()
    }
}
