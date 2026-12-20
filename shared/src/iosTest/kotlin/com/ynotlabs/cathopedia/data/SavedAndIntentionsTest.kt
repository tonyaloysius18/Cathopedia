package com.ynotlabs.cathopedia.data

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.ynotlabs.cathopedia.backup.Backup
import com.ynotlabs.cathopedia.db.CathopediaDatabase
import com.ynotlabs.cathopedia.model.SavedKind
import com.ynotlabs.cathopedia.prayer.Novena
import com.ynotlabs.cathopedia.prayer.NovenaStore
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.prayer.prayerReminders
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Intentions, novenas and saved pages in a real database, and through a backup to another phone. */
class SavedAndIntentionsTest {
    private fun database() = CathopediaDatabase(
        NativeSqliteDriver(
            schema = CathopediaDatabase.Schema,
            name = "saved_test_${Random.nextLong()}.db",
            onConfiguration = { it.copy(inMemory = true) },
        ),
    )

    @Test
    fun aPrayerIsCountedOncePerDay() = runBlocking {
        val repository = CathopediaRepository(database())
        val today = LocalDate(2026, 12, 20)
        repository.addIntention("For my mother")
        repository.setIntentionPrayed(repository.listIntentions().single(), today, true)
        repository.setIntentionPrayed(repository.listIntentions().single(), today, true)
        assertEquals(1, repository.listIntentions().single().timesPrayed)
        repository.setIntentionPrayed(repository.listIntentions().single(), today, false)
        repository.listIntentions().single().let {
            assertEquals(0, it.timesPrayed)
            assertNull(it.lastPrayedOn)
        }
    }

    @Test
    fun theReminderStaysQuietOncePrayedAndNeverShowsTheIntention() = runBlocking {
        val repository = CathopediaRepository(database())
        val today = LocalDate(2026, 12, 20)
        repository.addIntention("A private matter")
        assertTrue(prayerReminders(repository, "en", today).isEmpty())
        PrayerReminder.INTENTIONS.set(repository, 21)
        val all = prayerReminders(repository, "en", today)
        assertEquals(today, all.first().date)
        assertEquals(21, all.first().hour)
        assertTrue(all.none { "private" in it.title + it.body })
        repository.setIntentionPrayed(repository.listIntentions().single(), today, true)
        assertEquals(LocalDate(2026, 12, 21), prayerReminders(repository, "en", today).first().date)
        repository.setIntentionAnswered(repository.listIntentions().single().id, true)
        assertTrue(prayerReminders(repository, "en", today).isEmpty())
    }

    @Test
    fun aBackupCarriesThemToAnotherPhone() = runBlocking {
        val from = database()
        val novena = Novena.byId("novena-to-st-jude")!!
        CathopediaRepository(from).run {
            addIntention("For my mother")
            setPageSaved(SavedKind.ARTICLE, SavedPageId.of("mass", "art.mass.books"), true)
            NovenaStore(this).start(novena, LocalDate(2026, 12, 20))
        }
        val text = Backup(from).export()
        val to = database()
        assertTrue(Backup(to).restore(text))
        assertTrue(Backup(to).restore(text), "restoring twice adds nothing")
        CathopediaRepository(to).run {
            assertEquals("For my mother", listIntentions().single().body)
            assertTrue(isPageSaved(SavedKind.ARTICLE, "mass|art.mass.books"))
            assertEquals(LocalDate(2026, 12, 20), assertNotNull(NovenaStore(this).progress(novena)).start)
            // The page itself is not in this empty database, so it is left out rather than crashing.
            assertTrue(listBookmarks("en").isEmpty())
        }
    }
}
