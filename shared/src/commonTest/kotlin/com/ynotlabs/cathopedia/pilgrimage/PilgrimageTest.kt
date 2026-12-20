package com.ynotlabs.cathopedia.pilgrimage

import com.ynotlabs.cathopedia.prayer.Novena
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PilgrimageTest {
    private val plan = Pilgrimage(
        id = "a", name = "Lourdes", start = LocalDate(2027, 2, 9), days = 4,
        place = PilgrimLink("apparition", "lourdes", "Our Lady of Lourdes"),
        stops = listOf(
            PilgrimStop("1", 1, "Arrival"),
            PilgrimStop("2", 3, "Procession", time = "21:00"),
            PilgrimStop("3", 3, "Mass", time = "09:30", note = "At the Grotto"),
            PilgrimStop("4", 4, "Rosary", link = PilgrimLink("prayer", "holy-rosary", "Rosary")),
        ),
        packing = listOf(PackingItem("p", "Rosary", packed = true)),
        notes = "Hotel booking 1234",
        novena = "novena-to-st-jude",
    )

    @Test
    fun daysFollowTheDates() {
        assertEquals(LocalDate(2027, 2, 12), plan.end)
        assertEquals(0, plan.dayOn(LocalDate(2027, 2, 8)))
        assertEquals(4, plan.dayOn(plan.end))
        assertTrue(!plan.isOver(plan.end) && plan.isOver(LocalDate(2027, 2, 13)))
        assertEquals(listOf("Mass", "Procession"), plan.programme(3).map { it.title })
    }

    @Test
    fun shorteningKeepsEveryStop() {
        val shorter = plan.withDates(LocalDate(2027, 5, 1), 2)
        assertEquals(LocalDate(2027, 5, 2), shorter.end)
        assertEquals(plan.stops.map { it.id }.toSet(), shorter.stops.map { it.id }.toSet())
        assertEquals(3, shorter.programme(2).size)
    }

    @Test
    fun aSharedCopyLeavesOutWhatIsPrivate() {
        val file = PilgrimagePlans.toShare(plan)
        assertTrue("1234" !in file && "st-jude" !in file)
        val copy = assertNotNull(PilgrimagePlans.fromShared(file, "b"))
        assertEquals("b", copy.id)
        assertEquals(plan.place, copy.place)
        assertEquals(plan.stops.map { listOf(it.day, it.title, it.time, it.note, it.link) }, copy.stops.map { listOf(it.day, it.title, it.time, it.note, it.link) })
        assertEquals(listOf(false), copy.packing.map { it.packed })
        assertEquals(plan, PilgrimagePlans.decode(PilgrimagePlans.encode(plan)))
    }

    @Test
    fun aFileFromElsewhereIsRefusedOrCutToSize() {
        listOf("", "hello", "{}", "[]", """{"app":"cathopedia","format":2}""").forEach { assertNull(PilgrimagePlans.fromShared(it, "x"), it) }
        fun file(body: String) = """{"app":"cathopedia-pilgrimage","format":1,"pilgrimage":{"id":"z","start":"2027-02-09",$body}}"""
        assertNull(PilgrimagePlans.fromShared(file(""""name":"  ","days":2"""), "x"))
        val odd = assertNotNull(
            PilgrimagePlans.fromShared(
                file(
                    """"name":"${"n".repeat(500)}","days":99999,"place":{"kind":"settings","id":"x","name":"x"},
                    "stops":[{"id":"1","day":-5,"title":"A\nB","time":"99:99","link":{"kind":"evil","id":"x","name":"x"}}]""",
                ),
                "x",
            ),
        )
        assertEquals(Pilgrimage.MAX_NAME, odd.name.length)
        assertEquals(Pilgrimage.MAX_DAYS, odd.days)
        assertNull(odd.place)
        odd.stops.single().let {
            assertEquals(1, it.day)
            assertEquals("A B", it.title)
            assertNull(it.time)
            assertNull(it.link)
        }
    }

    @Test
    fun aPreparationNovenaEndsOnTheEve() {
        val novena = Novena.byId("novena-to-st-jude")!!
        assertEquals(LocalDate(2027, 2, 8), novena.lastDay(plan.novenaStart(novena)))
        assertTrue(novena in plan.novenasInTime(LocalDate(2027, 1, 31)))
        assertTrue(plan.novenasInTime(LocalDate(2027, 2, 1)).isEmpty())
        assertTrue(plan.novenasInTime(LocalDate(2027, 1, 1)).none { it.id == "st-andrew-christmas-novena" })
    }
}
