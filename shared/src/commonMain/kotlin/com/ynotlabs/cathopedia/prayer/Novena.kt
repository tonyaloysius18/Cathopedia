package com.ynotlabs.cathopedia.prayer

import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * A prayer said over a set number of days. [id] is the prayer's slug. [start] is the day it
 * traditionally begins in a given year, so that it ends on the eve of its feast.
 */
class Novena private constructor(val id: String, val days: Int, private val fixedDates: Boolean, private val start: (Int) -> LocalDate) {

    /** False for a novena that only makes sense on its own dates (Saint Andrew's, up to Christmas). */
    val canStartAnyDay: Boolean get() = !fixedDates

    /** The first day of the traditional dates now under way, or else of the next ones. */
    fun traditionalStart(today: LocalDate): LocalDate =
        start(today.year).takeIf { lastDay(it) >= today } ?: start(today.year + 1)

    fun lastDay(start: LocalDate): LocalDate = start.plus(DatePeriod(days = days - 1))

    companion object {
        private fun beforeFeast(id: String, month: Int, day: Int) = Novena(id, 9, false) { LocalDate(it, month, day) }

        private fun afterEaster(id: String, offset: Int) =
            Novena(id, 9, false) { LocalDate.fromEpochDays(LiturgicalCalendar.easter(it).toEpochDays() + offset) }

        val all: List<Novena> = listOf(
            beforeFeast("novena-to-st-joseph", 3, 10),
            // Good Friday to the Saturday before Divine Mercy Sunday.
            afterEaster("divine-mercy-novena", -2),
            beforeFeast("novena-to-st-rita", 5, 13),
            // The day after Ascension Thursday to the eve of Pentecost.
            afterEaster("novena-to-the-holy-spirit", 40),
            beforeFeast("novena-to-st-anthony", 6, 4),
            // The Sacred Heart is the Friday 68 days after Easter.
            afterEaster("novena-to-the-sacred-heart", 59),
            beforeFeast("novena-to-our-lady-of-perpetual-help", 6, 18),
            beforeFeast("novena-to-st-michael", 9, 20),
            beforeFeast("novena-to-st-therese", 9, 22),
            beforeFeast("novena-to-st-jude", 10, 19),
            beforeFeast("novena-to-our-lady-of-the-miraculous-medal", 11, 18),
            beforeFeast("novena-to-the-immaculate-conception", 11, 29),
            // 30 November to Christmas Eve.
            Novena("st-andrew-christmas-novena", 25, true) { LocalDate(it, 11, 30) },
            beforeFeast("novena-to-our-lady-of-guadalupe", 12, 3),
        )

        fun byId(id: String): Novena? = all.find { it.id == id }
    }
}

/** A novena under way: the date of day 1, and the days prayed, counted from 1. */
data class NovenaProgress(val novena: Novena, val start: LocalDate, val prayed: Set<Int>) {
    /** Which day it is: below 1 before it begins, above [Novena.days] once it is over. */
    fun dayOn(date: LocalDate): Int = (date.toEpochDays() - start.toEpochDays()).toInt() + 1

    fun isOver(today: LocalDate): Boolean =
        dayOn(today) > novena.days || (dayOn(today) == novena.days && novena.days in prayed)
}

/** The novenas being prayed, kept in the app's preferences. */
class NovenaStore(private val repository: CathopediaRepository) {
    fun progress(novena: Novena): NovenaProgress? {
        val stored = repository.getPreference(key(novena)).orEmpty()
        val start = runCatching { LocalDate.parse(stored.substringBefore('|')) }.getOrNull() ?: return null
        val prayed = stored.substringAfter('|', "").split(',').mapNotNull { it.toIntOrNull() }.toSet()
        return NovenaProgress(novena, start, prayed)
    }

    fun active(): List<NovenaProgress> = Novena.all.mapNotNull(::progress)

    fun start(novena: Novena, on: LocalDate) = save(NovenaProgress(novena, on, emptySet()))

    fun setPrayed(progress: NovenaProgress, day: Int, prayed: Boolean) =
        save(progress.copy(prayed = if (prayed) progress.prayed + day else progress.prayed - day))

    fun stop(novena: Novena) = repository.setPreference(key(novena), "")

    private fun save(progress: NovenaProgress) =
        repository.setPreference(key(progress.novena), "${progress.start}|${progress.prayed.sorted().joinToString(",")}")

    private fun key(novena: Novena) = KEY_PREFIX + novena.id

    companion object {
        const val KEY_PREFIX = "novena_state_"

        /** Joins two phones' progress; a novena begun on different days keeps [here]. */
        fun merged(here: String, file: String): String {
            if (here.substringBefore('|') != file.substringBefore('|')) return here
            val days = (here.substringAfter('|', "").split(',') + file.substringAfter('|', "").split(','))
                .mapNotNull { it.toIntOrNull() }.distinct().sorted()
            return "${here.substringBefore('|')}|${days.joinToString(",")}"
        }
    }
}
