package com.ynotlabs.cathopedia.bible

import com.ynotlabs.cathopedia.liturgical.bookNameAt
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BiblePlansTest {
    /** Codes and chapter counts of the bundled Bible, in canon order. */
    private val books = (
        "GEN:50 EXO:40 LEV:27 NUM:36 DEU:34 JOS:24 JDG:21 RUT:4 1SA:31 2SA:24 1KI:22 2KI:25 1CH:29 2CH:36 EZR:10 " +
            "NEH:13 TOB:14 JDT:16 ESG:10 1MA:16 2MA:15 JOB:42 PSA:150 PRO:31 ECC:12 SOL:8 WIS:19 SIR:51 ISA:66 JER:52 " +
            "LAM:5 BAR:6 EZE:48 DNG:14 HOS:14 JOE:3 AMO:9 OBA:1 JON:4 MIC:7 NAH:3 HAB:3 ZEP:3 HAG:2 ZEC:14 MAL:4 " +
            "MAT:28 MAR:16 LUK:24 JOH:21 ACT:28 ROM:16 1CO:16 2CO:13 GAL:6 EPH:6 PHI:4 COL:4 1TH:5 2TH:3 1TI:6 2TI:4 " +
            "TIT:3 PHM:1 HEB:13 JAM:5 1PE:5 2PE:3 1JO:5 2JO:1 3JO:1 JUD:1 REV:22"
        ).split(' ').mapIndexed { i, entry ->
            val (code, chapters) = entry.split(':')
            BibleBook(code, code, code, if (i < 46) "ot" else "nt", "", List(chapters.toInt()) { 1 })
        }

    @Test
    fun everyPlanFillsEveryDayWithChaptersThatExist() {
        BiblePlan.entries.forEach { plan ->
            val days = BiblePlans.schedule(plan, books)
            assertEquals(plan.days, days.size, plan.id)
            days.forEachIndexed { i, refs ->
                assertTrue(refs.isNotEmpty(), "${plan.id} day ${i + 1} is empty")
                refs.forEach { ref ->
                    val book = assertNotNull(books.find { it.code == ref.book }, "${plan.id}: ${ref.book}")
                    assertTrue(ref.chapter in 1..book.chapterCount, "${plan.id}: ${ref.key()}")
                }
            }
        }
    }

    @Test
    fun theYearPlanReadsTheWholeBibleOnce() {
        val read = BiblePlans.schedule(BiblePlan.YEAR, books).flatten()
        assertEquals(books.sumOf { it.chapterCount }, read.size)
        assertEquals(read.size, read.toSet().size)
    }

    @Test
    fun lentRunsFromAshWednesdayToHolySaturday() {
        assertEquals(LocalDate(2027, 2, 10), BiblePlans.lentStart(LocalDate(2026, 12, 17)))
        assertEquals(LocalDate(2027, 2, 10), BiblePlans.lentStart(LocalDate(2027, 3, 27)))
        assertEquals(LocalDate(2027, 3, 27), lentPlanDate(BiblePlan.LENT.days - 1, LocalDate(2027, 3, 1)))
        // Easter Day is 28 March 2027: from then on the plan looks to the next Lent.
        assertEquals(LocalDate(2028, 3, 1), BiblePlans.lentStart(LocalDate(2027, 3, 28)))
    }

    @Test
    fun passagesJoinNeighbouringChapters() {
        val refs = listOf(BibleRef("GEN", 1), BibleRef("GEN", 2), BibleRef("GEN", 3), BibleRef("MAT", 1))
        assertEquals("Genesis 1–3 · Matthew 1", BiblePlans.passage(refs, books, "en"))
        assertEquals("Księga Rodzaju 1–3 · Ewangelia Mateusza 1", BiblePlans.passage(refs, books, "pl"))
    }

    @Test
    fun everyBookHasANameInEveryLanguage() {
        listOf("en", "fr", "it", "de", "es", "pt", "nl", "pl", "ta").forEach { language ->
            val names = books.indices.map { assertNotNull(bookNameAt(it, language)) }
            assertEquals(books.size, names.toSet().size, language)
        }
        assertEquals("Revelation", bookNameAt(books.lastIndex, "en"))
        assertEquals("Malachi", bookNameAt(45, "en"))
    }
}
