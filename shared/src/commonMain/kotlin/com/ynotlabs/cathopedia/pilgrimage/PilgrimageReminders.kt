package com.ynotlabs.cathopedia.pilgrimage

import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.notifications.UpcomingFeastNotification
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.widget.LaunchLink
import kotlinx.datetime.LocalDate

/** iOS keeps 64 pending notifications for the whole app, so a very long pilgrimage does not take them all. */
private const val MAX_REMINDERS = 30

/** One for the day before each pilgrimage, and one for each of its days with what is planned. */
suspend fun pilgrimageReminders(
    repository: CathopediaRepository,
    language: String,
    today: LocalDate = LiturgicalCalendar.today(),
): List<UpcomingFeastNotification> {
    val hour = PrayerReminder.PILGRIMAGE.hour(repository) ?: return emptyList()
    val plans = repository.listPilgrimages().filterNot { it.isOver(today) }
    if (plans.isEmpty()) return emptyList()
    val text = ScreenText(repository.resolveHubStringsWithPrefix(ScreenText.PREFIX, language))
    return plans.flatMap { plan ->
        (maxOf(0, plan.dayOn(today))..plan.days).map { day ->
            val planned = if (day == 0) emptyList() else plan.programme(day).map { it.title }
            UpcomingFeastNotification(
                feastId = "pilgrimage-${plan.id}",
                date = plan.dateOf(day),
                title = "⛪ ${plan.name}",
                body = if (day == 0) text["screen.pilgrimage.notification_tomorrow"]
                else (listOf(text["screen.plans.day_of"].replace("{n}", day.toString()).replace("{total}", plan.days.toString())) + planned)
                    .joinToString(" · "),
                hour = hour,
                link = LaunchLink.pilgrimage(plan.id),
            )
        }
    }.sortedBy { it.date }.take(MAX_REMINDERS)
}
