package com.ynotlabs.cathopedia.data

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.ynotlabs.cathopedia.backup.Backup
import com.ynotlabs.cathopedia.db.CathopediaDatabase
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.PilgrimStop
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.PilgrimagePlans
import com.ynotlabs.cathopedia.pilgrimage.alignNovena
import com.ynotlabs.cathopedia.pilgrimage.pilgrimageReminders
import com.ynotlabs.cathopedia.prayer.Novena
import com.ynotlabs.cathopedia.prayer.NovenaStore
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Pilgrimages in a real database, through a backup, and as reminders. */
class PilgrimageStorageTest {
    private fun database() = CathopediaDatabase(
        NativeSqliteDriver(
            schema = CathopediaDatabase.Schema,
            name = "pilgrimage_test_${Random.nextLong()}.db",
            onConfiguration = { it.copy(inMemory = true) },
        ),
    )

    private fun plan(id: String, start: LocalDate, days: Int = 3) =
        Pilgrimage(id, "Fatima", start, days, stops = listOf(PilgrimStop("s", 2, "Mass")), notes = "private")

    @Test
    fun plansAreKeptSoonestFirstAndBackedUp() = runBlocking {
        val here = database()
        val repository = CathopediaRepository(here)
        repository.savePilgrimage(plan("late", LocalDate(2027, 5, 13)))
        repository.savePilgrimage(plan("soon", LocalDate(2027, 2, 9)))
        assertEquals(listOf("soon", "late"), repository.listPilgrimages().map { it.id })

        val there = database()
        val other = CathopediaRepository(there)
        other.savePilgrimage(plan("soon", LocalDate(2027, 2, 9)).copy(name = "Kept"))
        assertTrue(Backup(there).restore(Backup(here).export()))
        assertEquals(listOf("Kept", "Fatima"), other.listPilgrimages().map { it.name })
        assertEquals("private", other.pilgrimage("late")?.notes)
        other.deletePilgrimage("late")
        assertNull(other.pilgrimage("late"))
    }

    @Test
    fun remindersCoverTheEveAndTheDaysLeft() = runBlocking {
        val repository = CathopediaRepository(database())
        val start = LocalDate(2027, 2, 9)
        repository.savePilgrimage(plan("a", start))
        assertTrue(pilgrimageReminders(repository, "en", start).isEmpty())
        PrayerReminder.PILGRIMAGE.set(repository, 7)
        val all = pilgrimageReminders(repository, "en", LocalDate(2027, 1, 1))
        assertEquals((8..11).map { LocalDate(2027, 2, it) }, all.map { it.date })
        assertTrue("Mass" in all[2].body && all.none { "private" in it.body })
        assertEquals(4, all.map { it.requestId }.toSet().size)
        assertEquals(2, pilgrimageReminders(repository, "en", LocalDate(2027, 2, 10)).size)
        assertTrue(pilgrimageReminders(repository, "en", LocalDate(2027, 2, 12)).isEmpty())
    }

    @Test
    fun aSharedPlanLosesLinksThisAppDoesNotHave() = runBlocking {
        val repository = CathopediaRepository(database())
        val sent = plan("a", LocalDate(2027, 2, 9)).copy(
            place = PilgrimLink("church", "no-such-church", "Nowhere"),
            stops = listOf(
                PilgrimStop("1", 1, "Way of the Cross", link = PilgrimLink("stations", "", "Way of the Cross")),
                PilgrimStop("2", 1, "Prayer", link = PilgrimLink("prayer", "no-such-prayer", "x")),
            ),
        )
        val plan = assertNotNull(repository.importPilgrimage(PilgrimagePlans.toShare(sent), "en"))
        assertNull(plan.place)
        assertEquals(listOf("stations", null), plan.stops.map { it.link?.kind })
        assertEquals(listOf(plan), repository.listPilgrimages())
    }

    @Test
    fun movingTheDatesMovesANovenaNotYetBegun() = runBlocking {
        val store = NovenaStore(CathopediaRepository(database()))
        val novena = Novena.byId("novena-to-st-jude")!!
        val today = LocalDate(2027, 1, 1)
        store.start(novena, LocalDate(2027, 1, 31))
        val plan = plan("a", LocalDate(2027, 3, 10)).copy(novena = novena.id)
        store.alignNovena(plan, today)
        assertEquals(LocalDate(2027, 3, 1), store.progress(novena)?.start)
        store.setPrayed(store.progress(novena)!!, 1, true)
        store.alignNovena(plan.withDates(LocalDate(2027, 4, 10), 3), today)
        assertEquals(LocalDate(2027, 3, 1), store.progress(novena)?.start)
    }
}
