package com.ynotlabs.cathopedia.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.ynotlabs.cathopedia.MainActivity
import com.ynotlabs.cathopedia.R
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.ZoneId

/**
 * The "Today" home screen widget: the day's celebration in its liturgical colour, the saints and
 * the Gospel reference. It draws only from the feed the app last stored (see WidgetPublisher), so
 * it needs no network and no database.
 */
class TodayWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_NEW_DAY, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> redrawAll(context)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val today = today(context)
        ids.forEach { manager.updateAppWidget(it, draw(context, today, manager.getAppWidgetOptions(it))) }
        armMidnight(context)
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        manager.updateAppWidget(id, draw(context, today(context), options))
    }

    override fun onDisabled(context: Context) {
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(newDayIntent(context))
    }

    companion object {
        const val EXTRA_OPEN = "open"
        private const val ACTION_NEW_DAY = "com.ynotlabs.cathopedia.widget.NEW_DAY"

        private fun feedFile(context: Context) = File(context.filesDir, "widget_feed.json")

        /** Saves the app's feed and redraws every widget on the home screen. */
        fun store(context: Context, json: String) {
            // Written beside and renamed, so a widget drawing now never reads half a file.
            val file = feedFile(context)
            val next = File(context.filesDir, "widget_feed.tmp")
            next.writeText(json)
            next.renameTo(file)
            redrawAll(context)
        }

        private fun redrawAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, TodayWidget::class.java))
            if (ids.isEmpty()) return
            val today = today(context)
            ids.forEach { manager.updateAppWidget(it, draw(context, today, manager.getAppWidgetOptions(it))) }
            armMidnight(context)
        }

        private class Today(val day: JSONObject?, val refresh: String)

        private fun today(context: Context): Today {
            val feed = runCatching { JSONObject(feedFile(context).readText()) }.getOrNull()
            val date = LocalDate.now().toString()
            val days = feed?.optJSONArray("days") ?: JSONArray()
            val day = (0 until days.length()).map { days.getJSONObject(it) }.firstOrNull { it.optString("date") == date }
            val refresh = feed?.optString("refresh").orEmpty().ifEmpty { context.getString(R.string.widget_open_app) }
            return Today(day, refresh)
        }

        private fun draw(context: Context, today: Today, options: Bundle): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_today)
            val day = today.day
            val light = day?.optString("color") == "WHITE"
            val background = when (day?.optString("color")) {
                "VIOLET" -> R.drawable.widget_bg_violet
                "RED" -> R.drawable.widget_bg_red
                "ROSE" -> R.drawable.widget_bg_rose
                "WHITE" -> R.drawable.widget_bg_white
                "GOLD" -> R.drawable.widget_bg_gold
                else -> R.drawable.widget_bg_green
            }
            views.setInt(R.id.widget_root, "setBackgroundResource", background)

            val text = context.getColor(if (light) R.color.widget_ink else R.color.widget_cream)
            val accent = context.getColor(if (light) R.color.widget_ink_gold else R.color.widget_gold)
            views.setInt(R.id.widget_cross, "setColorFilter", accent)
            views.setTextColor(R.id.widget_date, accent)
            views.setTextColor(R.id.widget_title, text)
            views.setTextColor(R.id.widget_saints, text)
            views.setTextColor(R.id.widget_gospel, accent)
            views.setTextColor(R.id.widget_verse, text)
            views.setInt(R.id.widget_watermark, "setColorFilter", accent)
            views.setInt(R.id.widget_rule, "setBackgroundColor", accent)

            views.setTextViewText(R.id.widget_date, day?.optString("label") ?: context.getString(R.string.app_name))
            views.setTextViewText(R.id.widget_title, day?.optString("title") ?: today.refresh)

            // Saints and the Gospel line appear once the widget is tall enough to hold them.
            val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
            val saints = day?.optString("saints").orEmpty()
            val gospel = day?.optString("gospel").orEmpty()
            val verse = day?.optString("verse").orEmpty()
            val showVerse = verse.isNotEmpty() && height >= 140
            views.setTextViewText(R.id.widget_saints, saints)
            views.setTextViewText(R.id.widget_gospel, gospel)
            views.setTextViewText(R.id.widget_verse, verse)
            views.setViewVisibility(R.id.widget_saints, if (saints.isNotEmpty() && height >= 150) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_verse, if (showVerse) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_rule, if (showVerse || (gospel.isNotEmpty() && height >= 110)) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_gospel, if (gospel.isNotEmpty() && height >= 110) View.VISIBLE else View.GONE)

            val open = Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_OPEN, LaunchLink.MASS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(context, 1, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
            )
            return views
        }

        private fun newDayIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, TodayWidget::class.java).setAction(ACTION_NEW_DAY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        /** Redraws just after midnight. Inexact and non-waking: a sleeping phone updates when next used. */
        private fun armMidnight(context: Context) {
            val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
                .set(AlarmManager.RTC, midnight + 5_000, newDayIntent(context))
        }
    }
}
