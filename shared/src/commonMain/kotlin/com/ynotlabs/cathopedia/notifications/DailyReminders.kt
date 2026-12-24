package com.ynotlabs.cathopedia.notifications

import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.liturgical.LiturgicalSeason
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.rosary.mysterySetForDate
import com.ynotlabs.cathopedia.widget.LaunchLink
import com.ynotlabs.cathopedia.widget.WidgetPublisher
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** As for the Bible plans: opening the app moves the reminders forward, see bibleReminders. */
private const val REMINDER_DAYS = 21

/** How far ahead the great days are looked for: there are only a dozen in a year. */
private const val GREAT_DAYS_AHEAD = 366

/** The reminders chosen in Settings → Notifications: readings, prayers of the day, Rosary and great days. */
suspend fun dailyReminders(
    repository: CathopediaRepository,
    language: String,
    today: LocalDate = LiturgicalCalendar.today(),
): List<UpcomingFeastNotification> {
    if (PrayerReminder.DAILY.none { it.hour(repository) != null }) return emptyList()
    val text = ScreenText(repository.resolveHubStringsWithPrefix("${ScreenText.PREFIX}reminders.", language))
    val days = (0 until REMINDER_DAYS).map { today.plus(DatePeriod(days = it)) }

    fun MutableList<UpcomingFeastNotification>.addReminder(
        reminder: PrayerReminder, date: LocalDate, title: String, body: String, link: String,
    ) {
        val hour = reminder.hour(repository) ?: return
        add(UpcomingFeastNotification("reminder-${reminder.name.lowercase()}", date, title, body, hour, link = link))
    }

    return buildList {
        if (PrayerReminder.READINGS.hour(repository) != null) {
            WidgetPublisher.build(repository, language, today, REMINDER_DAYS).days.forEach { day ->
                addReminder(
                    PrayerReminder.READINGS, LocalDate.parse(day.date), "📖 ${text["screen.reminders.readings.title"]}",
                    listOf(day.title, day.gospel).filter(String::isNotEmpty).joinToString(" · "), LaunchLink.MASS,
                )
            }
        }
        if (PrayerReminder.ROSARY.hour(repository) != null) {
            val sets = repository.resolveHubStringsWithPrefix("rosary.mysteries.set.", language)
            days.forEach { date ->
                val set = sets["rosary.mysteries.set.${mysterySetForDate(date).tag}"].orEmpty()
                addReminder(
                    PrayerReminder.ROSARY, date, "📿 ${text["screen.reminders.rosary.label"]}",
                    text["screen.reminders.rosary.body"].replace("{set}", set), LaunchLink.ROSARY,
                )
            }
        }
        days.forEach { date ->
            addReminder(
                PrayerReminder.MORNING, date, "🌅 ${text["screen.reminders.morning.label"]}",
                text["screen.reminders.morning.body"], LaunchLink.prayer("morning-offering"),
            )
            // The Regina Caeli takes the place of the Angelus from Easter Sunday to Pentecost.
            val easter = LiturgicalCalendar.liturgicalDayFor(date).season == LiturgicalSeason.EASTER
            addReminder(
                PrayerReminder.ANGELUS, date, "🔔 ${if (easter) "Regina Caeli" else text["screen.reminders.angelus.label"]}",
                text["screen.reminders.angelus.body"], LaunchLink.prayer(if (easter) "regina-caeli" else "angelus"),
            )
            addReminder(
                PrayerReminder.EVENING, date, "🌙 ${text["screen.reminders.evening.label"]}",
                text["screen.reminders.evening.body"], LaunchLink.prayer("evening-prayer"),
            )
        }
        greatDaysFrom(today).forEach { (date, day) ->
            addReminder(
                PrayerReminder.GREAT_DAYS, date, "${day.emoji} ${text["screen.reminders.day.${day.key}.title"]}",
                text["screen.reminders.day.${day.key}.body"], day.link,
            )
        }
    }
}

/** A day that has its own invitation to pray, and the page it opens. */
internal enum class GreatDay(val key: String, val emoji: String, val link: String) {
    ADVENT("advent", "🕯️", LaunchLink.prayer("angelus")),
    CHRISTMAS_EVE("christmas", "🙏", LaunchLink.prayer("st-andrew-christmas-novena")),
    NEW_YEAR("new_year", "🕊️", LaunchLink.prayer("for-peace")),
    ASH_WEDNESDAY("ash_wednesday", "✝️", LaunchLink.prayer("act-of-contrition")),
    HOLY_THURSDAY("holy_thursday", "🍞", LaunchLink.prayer("adoro-te-devote")),
    GOOD_FRIDAY("good_friday", "✝️", LaunchLink.STATIONS),
    EASTER("easter", "🌅", LaunchLink.prayer("regina-caeli")),
    DIVINE_MERCY("divine_mercy", "🙏", LaunchLink.prayer("divine-mercy-chaplet")),
    PENTECOST("pentecost", "🔥", LaunchLink.prayer("veni-sancte-spiritus")),
    ALL_SOULS("all_souls", "🕯️", LaunchLink.prayer("eternal-rest"));

    fun dateIn(year: Int): LocalDate {
        val easter = LiturgicalCalendar.easter(year)
        return when (this) {
            ADVENT -> LiturgicalCalendar.adventFirstSunday(year)
            CHRISTMAS_EVE -> LocalDate(year, 12, 24)
            NEW_YEAR -> LocalDate(year, 1, 1)
            ASH_WEDNESDAY -> LiturgicalCalendar.ashWednesday(year)
            HOLY_THURSDAY -> easter.plus(DatePeriod(days = -3))
            GOOD_FRIDAY -> easter.plus(DatePeriod(days = -2))
            EASTER -> easter
            DIVINE_MERCY -> easter.plus(DatePeriod(days = 7))
            PENTECOST -> easter.plus(DatePeriod(days = 49))
            ALL_SOULS -> LocalDate(year, 11, 2)
        }
    }
}

/** Every great day of the coming year, soonest first. */
internal fun greatDaysFrom(today: LocalDate): List<Pair<LocalDate, GreatDay>> {
    val end = today.plus(DatePeriod(days = GREAT_DAYS_AHEAD))
    return (today.year..end.year).flatMap { year -> GreatDay.entries.map { it.dateIn(year) to it } }
        .filter { (date, _) -> date >= today && date < end }
        .sortedBy { it.first }
}
