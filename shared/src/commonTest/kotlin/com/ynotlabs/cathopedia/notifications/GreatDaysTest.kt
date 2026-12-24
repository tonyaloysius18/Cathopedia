package com.ynotlabs.cathopedia.notifications

import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.widget.LaunchLink
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GreatDaysTest {
    @Test
    fun followsTheMovableFeasts() {
        // Easter 2027 is 28 March.
        val expected = mapOf(
            GreatDay.ADVENT to LocalDate(2027, 11, 28),
            GreatDay.CHRISTMAS_EVE to LocalDate(2027, 12, 24),
            GreatDay.ASH_WEDNESDAY to LocalDate(2027, 2, 10),
            GreatDay.HOLY_THURSDAY to LocalDate(2027, 3, 25),
            GreatDay.GOOD_FRIDAY to LocalDate(2027, 3, 26),
            GreatDay.EASTER to LocalDate(2027, 3, 28),
            GreatDay.DIVINE_MERCY to LocalDate(2027, 4, 4),
            GreatDay.PENTECOST to LocalDate(2027, 5, 16),
        )
        expected.forEach { (day, date) -> assertEquals(date, day.dateIn(2027), day.name) }
    }

    @Test
    fun aYearAheadHoldsEachDayOnceInOrder() {
        val days = greatDaysFrom(LocalDate(2026, 12, 24))
        assertEquals(LocalDate(2026, 12, 24) to GreatDay.CHRISTMAS_EVE, days.first())
        assertEquals(days.map { it.first }.sorted(), days.map { it.first })
        assertTrue(days.map { it.second }.containsAll(GreatDay.entries))
    }

    @Test
    fun everyDefaultHourIsOneOfTheChoices() {
        PrayerReminder.entries.forEach { assertTrue(it.defaultHour in it.hours, it.name) }
    }

    @Test
    fun remindersOnTheSameDayDoNotReplaceEachOther() {
        val date = LocalDate(2026, 12, 25)
        val ids = PrayerReminder.DAILY.map { UpcomingFeastNotification("reminder-${it.name.lowercase()}", date, "", "").requestId }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun linksKeepTheirPage() {
        assertEquals("christmas", LaunchLink.feastId(LaunchLink.feast("christmas")))
        assertEquals("angelus", LaunchLink.prayerSlug(LaunchLink.prayer("angelus")))
    }
}
