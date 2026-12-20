package com.ynotlabs.cathopedia.prayer

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NovenaTest {
    private fun novena(id: String) = Novena.byId(id)!!

    @Test
    fun eachNovenaEndsOnTheEveOfItsFeast() {
        // Easter 2027 is 28 March.
        val today = LocalDate(2027, 1, 1)
        val expected = mapOf(
            "novena-to-st-joseph" to LocalDate(2027, 3, 18),
            "divine-mercy-novena" to LocalDate(2027, 4, 3),
            "novena-to-the-holy-spirit" to LocalDate(2027, 5, 15),
            "novena-to-the-sacred-heart" to LocalDate(2027, 6, 3),
            "novena-to-st-anthony" to LocalDate(2027, 6, 12),
            "novena-to-st-rita" to LocalDate(2027, 5, 21),
            "novena-to-our-lady-of-perpetual-help" to LocalDate(2027, 6, 26),
            "novena-to-st-michael" to LocalDate(2027, 9, 28),
            "novena-to-st-therese" to LocalDate(2027, 9, 30),
            "novena-to-st-jude" to LocalDate(2027, 10, 27),
            "novena-to-our-lady-of-the-miraculous-medal" to LocalDate(2027, 11, 26),
            "novena-to-the-immaculate-conception" to LocalDate(2027, 12, 7),
            "novena-to-our-lady-of-guadalupe" to LocalDate(2027, 12, 11),
            "st-andrew-christmas-novena" to LocalDate(2027, 12, 24),
        )
        assertEquals(expected.keys, Novena.all.map { it.id }.toSet())
        expected.forEach { (id, eve) -> assertEquals(eve, novena(id).lastDay(novena(id).traditionalStart(today)), id) }
        assertEquals(DayOfWeek.FRIDAY, novena("divine-mercy-novena").traditionalStart(today).dayOfWeek)
        assertEquals(DayOfWeek.FRIDAY, novena("novena-to-the-holy-spirit").traditionalStart(today).dayOfWeek)
    }

    @Test
    fun theTraditionalDatesUnderWayComeBeforeNextYears() {
        val andrew = novena("st-andrew-christmas-novena")
        assertEquals(LocalDate(2026, 11, 30), andrew.traditionalStart(LocalDate(2026, 12, 20)))
        assertEquals(LocalDate(2027, 11, 30), andrew.traditionalStart(LocalDate(2026, 12, 25)))
    }

    @Test
    fun theDayFollowsTheDate() {
        val p = NovenaProgress(novena("novena-to-st-jude"), LocalDate(2026, 12, 28), setOf(1))
        assertEquals(0, p.dayOn(LocalDate(2026, 12, 27)))
        assertEquals(1, p.dayOn(LocalDate(2026, 12, 28)))
        assertEquals(9, p.dayOn(LocalDate(2027, 1, 5)))
        assertFalse(p.isOver(LocalDate(2027, 1, 5)))
        assertTrue(p.copy(prayed = setOf(9)).isOver(LocalDate(2027, 1, 5)))
        assertTrue(p.isOver(LocalDate(2027, 1, 6)))
    }

    @Test
    fun remindersCoverTheDaysLeftToPray() {
        val p = NovenaProgress(novena("novena-to-st-jude"), LocalDate(2026, 12, 20), setOf(1, 3))
        assertEquals((1..9).toList() - 1 - 3, novenaReminderDays(p, LocalDate(2026, 12, 18)))
        assertEquals(listOf(4, 5, 6, 7, 8, 9), novenaReminderDays(p, LocalDate(2026, 12, 22)))
        assertEquals(emptyList(), novenaReminderDays(p, LocalDate(2027, 1, 10)))
    }

    @Test
    fun restoringJoinsTheSameNovenaOnly() {
        assertEquals("2026-12-20|1,2,3", NovenaStore.merged("2026-12-20|1,3", "2026-12-20|2"))
        assertEquals("2026-12-20|1", NovenaStore.merged("2026-12-20|1", "2026-11-01|1,2"))
        assertEquals("2026-12-20|", NovenaStore.merged("2026-12-20|", "2026-12-20|"))
    }
}
