package com.ynotlabs.cathopedia.prayer

import com.ynotlabs.cathopedia.bible.BiblePlanStore
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.notifications.UpcomingFeastNotification
import com.ynotlabs.cathopedia.widget.LaunchLink
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** As for the Bible plans: opening the app moves the reminders forward, see bibleReminders. */
private const val REMINDER_DAYS = 21

/** A daily reminder the reader can turn on, with the hour they chose. */
enum class PrayerReminder(private val key: String, val defaultHour: Int, val hours: List<Int> = listOf(7, 12, 19, 21)) {
    NOVENA("novena_reminder", 19),
    INTENTIONS("intentions_reminder", 19),
    PILGRIMAGE("pilgrimage_reminder", 7),
    READINGS("readings_reminder", 7, listOf(6, 7, 8, 12, 19)),
    MORNING("morning_reminder", 7, listOf(5, 6, 7, 8, 9)),
    ANGELUS("angelus_reminder", 12, listOf(6, 12, 18)),
    ROSARY("rosary_reminder", 18, listOf(7, 12, 18, 19, 20)),
    EVENING("evening_reminder", 21, listOf(19, 20, 21, 22)),
    GREAT_DAYS("great_days_reminder", 12, listOf(7, 9, 12, 19));

    /** The hour it comes at, or null while it is off. */
    fun hour(repository: CathopediaRepository): Int? = repository.getPreference(key)?.toIntOrNull()

    /** Never turned on or off yet. */
    fun isUndecided(repository: CathopediaRepository): Boolean = repository.getPreference(key) == null

    fun set(repository: CathopediaRepository, hour: Int?) = repository.setPreference(key, hour?.toString() ?: "off")

    companion object {
        /** The ones chosen in Settings → Notifications, in the order of the day. */
        val DAILY = listOf(READINGS, MORNING, ANGELUS, ROSARY, EVENING, GREAT_DAYS)
    }
}

/** True when a reminder other than the feasts is on, so notifications must be kept scheduled. */
fun anyReminderOn(repository: CathopediaRepository): Boolean =
    BiblePlanStore(repository).reminder || PrayerReminder.entries.any { it.hour(repository) != null }

/** The novena and intention reminders to schedule; empty when they are off or there is nothing to pray for. */
suspend fun prayerReminders(
    repository: CathopediaRepository,
    language: String,
    today: LocalDate = LiturgicalCalendar.today(),
): List<UpcomingFeastNotification> = novenaReminders(repository, language, today) + intentionReminders(repository, language, today)

private suspend fun novenaReminders(
    repository: CathopediaRepository,
    language: String,
    today: LocalDate,
): List<UpcomingFeastNotification> {
    val hour = PrayerReminder.NOVENA.hour(repository) ?: return emptyList()
    val active = NovenaStore(repository).active()
    if (active.isEmpty()) return emptyList()
    val body = ScreenText(repository.resolveHubStringsWithPrefix("${ScreenText.PREFIX}novena.", language))["screen.novena.notification"]
    return active.flatMap { progress ->
        val title = repository.prayerDetail(progress.novena.id, language)?.title ?: return@flatMap emptyList()
        novenaReminderDays(progress, today).map { day ->
            UpcomingFeastNotification(
                feastId = "novena-${progress.novena.id}",
                date = progress.start.plus(DatePeriod(days = day - 1)),
                title = "🕯️ $title",
                body = body.replace("{n}", day.toString()).replace("{total}", progress.novena.days.toString()),
                hour = hour,
                link = LaunchLink.prayer(progress.novena.id),
            )
        }
    }
}

/** The days still to be reminded of: from today on, without the ones already prayed. */
internal fun novenaReminderDays(progress: NovenaProgress, today: LocalDate): List<Int> =
    (maxOf(1, progress.dayOn(today))..progress.novena.days).filter { it !in progress.prayed }

/** The text never says what the intentions are, because it can show on a locked phone. */
private suspend fun intentionReminders(
    repository: CathopediaRepository,
    language: String,
    today: LocalDate,
): List<UpcomingFeastNotification> {
    val hour = PrayerReminder.INTENTIONS.hour(repository) ?: return emptyList()
    val open = repository.listIntentions().filter { it.answeredAt == null }
    if (open.isEmpty()) return emptyList()
    val text = ScreenText(repository.resolveHubStringsWithPrefix("${ScreenText.PREFIX}intentions.", language))
    val first = if (open.all { it.lastPrayedOn == today }) 1 else 0
    return (first until REMINDER_DAYS).map { offset ->
        UpcomingFeastNotification(
            feastId = "intentions",
            date = today.plus(DatePeriod(days = offset)),
            title = "🙏 ${text["screen.intentions.title"]}",
            body = text["screen.intentions.notification"],
            hour = hour,
            link = LaunchLink.INTENTIONS,
        )
    }
}
