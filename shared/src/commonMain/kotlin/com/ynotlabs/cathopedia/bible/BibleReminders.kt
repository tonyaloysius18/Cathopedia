package com.ynotlabs.cathopedia.bible

import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.notifications.UpcomingFeastNotification
import com.ynotlabs.cathopedia.widget.LaunchLink
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * Evenings scheduled ahead. Opening the app moves them forward, so someone who has stopped
 * reading is reminded for three weeks and then left in peace. It also leaves room for feasts
 * under iOS's limit of 64 pending notifications.
 */
private const val REMINDER_DAYS = 21
const val BIBLE_REMINDER_HOUR = 19

/** The reading-plan reminders to schedule; empty when the reminder is off or no plan is under way. */
suspend fun bibleReminders(
    repository: CathopediaRepository,
    language: String,
    today: LocalDate = LiturgicalCalendar.today(),
): List<UpcomingFeastNotification> {
    val store = BiblePlanStore(repository)
    if (!store.reminder) return emptyList()
    val plans = store.active()
    if (plans.isEmpty()) return emptyList()
    val text = ScreenText(repository.resolveHubStringsWithPrefix("${ScreenText.PREFIX}plans.", language))
    // A Lent plan started early stays quiet until Ash Wednesday.
    val first = if (plans == listOf(BiblePlan.LENT)) maxOf(today, BiblePlans.lentStart(today)) else today
    if (first > today.plus(DatePeriod(days = REMINDER_DAYS))) return emptyList()
    return (0 until REMINDER_DAYS).map { offset ->
        UpcomingFeastNotification(
            feastId = "bible_plan",
            date = first.plus(DatePeriod(days = offset)),
            title = "📖 ${text["screen.plans.${plans.first().id}.title"]}",
            body = text["screen.plans.notification_body"],
            hour = BIBLE_REMINDER_HOUR,
            link = LaunchLink.BIBLE_PLANS,
        )
    }
}
