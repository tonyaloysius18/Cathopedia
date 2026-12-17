package com.ynotlabs.cathopedia.bible

import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.liturgical.bookNameAt
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.plus

/** A plan for reading part of the Bible over a set number of days. [id] also names its strings. */
enum class BiblePlan(val id: String, val days: Int) {
    /** The only plan tied to dates: day 1 is Ash Wednesday, day 46 Holy Saturday. */
    LENT("lent", 46),
    GOSPELS("gospels", 45),
    PSALMS("psalms", 30),
    PROVERBS("proverbs", 31),
    NEW_TESTAMENT("nt", 90),
    YEAR("year", 365);

    companion object {
        fun byId(id: String): BiblePlan? = entries.find { it.id == id }
    }
}

object BiblePlans {
    private val GOSPELS = setOf("MAT", "MAR", "LUK", "JOH")

    /** What to read on each day, first day first. Every list is [BiblePlan.days] long. */
    fun schedule(plan: BiblePlan, books: List<BibleBook>): List<List<BibleRef>> {
        fun chapters(include: (BibleBook) -> Boolean) =
            books.filter(include).flatMap { b -> (1..b.chapterCount).map { BibleRef(b.code, it) } }
        return when (plan) {
            BiblePlan.LENT -> LENT_READINGS.map { day -> day.split(", ").mapNotNull(BibleRef::parse) }
            BiblePlan.GOSPELS -> spread(chapters { it.code in GOSPELS }, plan.days)
            BiblePlan.PSALMS -> spread(chapters { it.code == "PSA" }, plan.days)
            BiblePlan.PROVERBS -> spread(chapters { it.code == "PRO" }, plan.days)
            BiblePlan.NEW_TESTAMENT -> spread(chapters { it.testament == "nt" }, plan.days)
            BiblePlan.YEAR -> {
                val old = spread(chapters { it.testament == "ot" }, plan.days)
                val new = spread(chapters { it.testament == "nt" }, plan.days)
                old.zip(new) { o, n -> o + n }
            }
        }
    }

    /** Splits [chapters] over [days] as evenly as whole chapters allow, keeping their order. */
    private fun spread(chapters: List<BibleRef>, days: Int): List<List<BibleRef>> =
        (0 until days).map { chapters.subList(it * chapters.size / days, (it + 1) * chapters.size / days) }

    /** The Lent now under way, or the next one to come. */
    fun lentStart(today: LocalDate): LocalDate {
        val thisYear = LiturgicalCalendar.ashWednesday(today.year)
        val over = today >= LiturgicalCalendar.easter(today.year)
        return if (over) LiturgicalCalendar.ashWednesday(today.year + 1) else thisYear
    }

    /** "Genesis 1–3 · Matthew 1": neighbouring chapters joined, books named in [language]. */
    fun passage(refs: List<BibleRef>, books: List<BibleBook>, language: String): String {
        val parts = mutableListOf<Triple<String, Int, Int>>()
        refs.forEach { ref ->
            val last = parts.lastOrNull()
            if (last != null && last.first == ref.book && last.third + 1 == ref.chapter) {
                parts[parts.lastIndex] = last.copy(third = ref.chapter)
            } else {
                parts += Triple(ref.book, ref.chapter, ref.chapter)
            }
        }
        return parts.joinToString(" · ") { (code, first, last) ->
            val position = books.indexOfFirst { it.code == code }
            val name = bookNameAt(position, language) ?: books.getOrNull(position)?.name ?: code
            if (first == last) "$name $first" else "$name $first–$last"
        }
    }

    /**
     * The Lent plan, chosen for this app: repentance in the first days; then the Exodus, the
     * covenant and the prophets; the Letter to the Hebrews; and the Passion in Holy Week. Each
     * Sunday has a Gospel long read on that Sunday of Lent.
     */
    private val LENT_READINGS = listOf(
        // Ash Wednesday to Saturday
        "JOE 2", "ISA 58", "PSA 51", "MAT 6",
        // First week: temptation in the desert; slavery and the call of Moses
        "MAT 4", "EXO 1", "EXO 2", "EXO 3", "EXO 4", "EXO 12", "EXO 14",
        // Second week: the Transfiguration; the desert and the covenant
        "MAT 17", "EXO 16", "EXO 17", "EXO 19", "EXO 20", "EXO 24", "EXO 32",
        // Third week: the Samaritan woman; the covenant renewed
        "JOH 4", "EXO 33", "EXO 34", "DEU 6", "DEU 8", "DEU 30", "JOS 24",
        // Fourth week: the man born blind; the prophets call Israel home
        "JOH 9", "LUK 15", "HOS 11", "EZE 36", "JER 31", "JON 3", "MIC 6",
        // Fifth week: Lazarus; Christ the high priest
        "JOH 11", "HEB 4", "HEB 5", "HEB 9", "HEB 10", "HEB 12", "PHI 2",
        // Holy Week
        "LUK 19", "ISA 42, JOH 12", "ISA 49, JOH 13", "ISA 50, MAT 26", "LUK 22, JOH 17",
        "ISA 53, JOH 18, JOH 19", "LAM 3, PSA 130",
    )
}

/** Which days of each plan are done, kept in the app's preferences. */
class BiblePlanStore(private val repository: CathopediaRepository) {
    fun isActive(plan: BiblePlan): Boolean = !repository.getPreference(key(plan)).isNullOrEmpty()

    /** Days read, counted from 0. */
    fun done(plan: BiblePlan): Set<Int> =
        repository.getPreference(key(plan)).orEmpty().split(',').mapNotNull { it.toIntOrNull() }.toSet()

    fun start(plan: BiblePlan) = repository.setPreference(key(plan), STARTED)

    fun stop(plan: BiblePlan) = repository.setPreference(key(plan), "")

    fun setDone(plan: BiblePlan, day: Int, isDone: Boolean) {
        val now = if (isDone) done(plan) + day else done(plan) - day
        repository.setPreference(key(plan), (listOf(STARTED) + now.sorted()).joinToString(","))
    }

    /** The first day not yet read; null when the whole plan is read. */
    fun nextDay(plan: BiblePlan): Int? = done(plan).let { read -> (0 until plan.days).firstOrNull { it !in read } }

    /** Plans under way, for the Bible page and the reminder. */
    fun active(): List<BiblePlan> = BiblePlan.entries.filter { isActive(it) && nextDay(it) != null }

    var reminder: Boolean
        get() = repository.getPreference(REMINDER) == "true"
        set(value) = repository.setPreference(REMINDER, value.toString())

    private fun key(plan: BiblePlan) = "$KEY_PREFIX${plan.id}"

    companion object {
        const val KEY_PREFIX = "bible_plan_"
        private const val REMINDER = "bible_reminder"
        /** Keeps a plan with no day read yet apart from one never started. */
        private const val STARTED = "s"
    }
}

/** The date on which [day] (0-based) of the Lent plan falls, for the Lent under way or to come. */
fun lentPlanDate(day: Int, today: LocalDate): LocalDate = BiblePlans.lentStart(today).plus(DatePeriod(days = day))
