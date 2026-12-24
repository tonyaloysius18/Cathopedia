package com.ynotlabs.cathopedia.notifications

import com.ynotlabs.cathopedia.bible.bibleReminders
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.pilgrimage.pilgrimageReminders
import com.ynotlabs.cathopedia.prayer.prayerReminders
import com.ynotlabs.cathopedia.profile.profileGreetingNotifications
import com.ynotlabs.cathopedia.widget.LaunchLink

/**
 * Everything the app wants to notify about, soonest first: feasts and the reader's own days when
 * [feasts] is on, and the Bible, prayer, novena, intention and pilgrimage reminders that are turned on. Soonest first
 * matters on iOS, which keeps only 64 pending notifications.
 */
suspend fun scheduledNotifications(
    repository: CathopediaRepository,
    language: String,
    feasts: Boolean,
): List<UpcomingFeastNotification> {
    val days = if (!feasts) {
        emptyList()
    } else {
        repository.upcomingFeasts(language).map { (date, summary) ->
            UpcomingFeastNotification(
                feastId = summary.id, date = date, title = "✨ ${summary.name}", body = summary.summary,
                link = LaunchLink.feast(summary.id))
        } + profileGreetingNotifications(repository, language)
    }
    return (days + bibleReminders(repository, language) + prayerReminders(repository, language) +
        pilgrimageReminders(repository, language) + dailyReminders(repository, language)).sortedWith(compareBy({ it.date }, { it.hour }))
}
