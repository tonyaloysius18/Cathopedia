package com.ynotlabs.cathopedia.quiz

import com.ynotlabs.cathopedia.bible.Bible
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.bookNameAt
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.ui.Portraits
import com.ynotlabs.cathopedia.ui.SacramentImages
import org.jetbrains.compose.resources.DrawableResource
import kotlin.random.Random

enum class QuizTopic(val id: String) {
    SAINTS("saints"), SYMBOLS("symbols"), FAITH("faith"), BIBLE("bible");

    companion object {
        fun byId(id: String): QuizTopic? = entries.find { it.id == id }
    }
}

data class QuizQuestion(
    val text: String,
    val options: List<String>,
    val answer: Int,
    val image: DrawableResource? = null,
    /** An image named by its place in a hub's content, for the symbols. */
    val asset: String? = null,
    /**
     * A line from the app's own text, shown once answered: a saint's summary, a symbol's meaning, what a
     * sacrament does, a commandment in full, or where a book sits in the Bible.
     */
    val fact: String? = null,
)

/**
 * Makes quizzes out of what the app already teaches, so every question is in the reader's
 * language and can never disagree with the page it comes from.
 */
class QuizBuilder(
    private val repository: CathopediaRepository,
    private val language: String,
    private val t: ScreenText,
    private val random: Random = Random.Default,
) {
    suspend fun build(topic: QuizTopic): List<QuizQuestion> = when (topic) {
        QuizTopic.SAINTS -> saints()
        QuizTopic.SYMBOLS -> symbols()
        QuizTopic.FAITH -> faith()
        QuizTopic.BIBLE -> bible()
    }.shuffled(random).take(QUESTIONS)

    private suspend fun saints(): List<QuizQuestion> {
        val all = repository.listSaints(language).filter { it.feastDay != null }
        val known = all.filter { it.type == ContentType.SAINT && it.id in KNOWN_SAINTS }
        // Two saints can share a day, so options are drawn from saints on different days.
        val chosen = known.shuffled(random).distinctBy { it.feastDay }
        return chosen.take(QUESTIONS).mapIndexedNotNull { i, saint ->
            val others = chosen.filter { it.id != saint.id }.shuffled(random)
            if (i % 2 == 0) {
                question(
                    text = fill("feast", "name" to saint.name),
                    right = dayMonth(saint.feastDay!!),
                    wrong = others.map { dayMonth(it.feastDay!!) },
                    image = Portraits.forEntity(saint.type, saint.id),
                    fact = firstSentence(saint.summary),
                )
            } else {
                question(
                    fill("who", "date" to dayMonth(saint.feastDay!!)), saint.name, others.map { it.name },
                    fact = firstSentence(saint.summary),
                )
            }
        }
    }

    private suspend fun symbols(): List<QuizQuestion> {
        val strings = repository.resolveHubStringsWithPrefix("sym.", language)
        val names = strings
            .filterKeys { it.endsWith(".name") }
            .mapKeys { it.key.removePrefix("sym.").removeSuffix(".name") }
            .filterKeys { it !in AMBIGUOUS_SYMBOLS }
        return names.entries.shuffled(random).take(QUESTIONS).mapNotNull { (id, name) ->
            question(
                text = t["screen.quiz.q.symbol"],
                right = name,
                wrong = names.filterKeys { it != id }.values.shuffled(random),
                asset = "hub/symbols/symbol_$id.png",
                fact = strings["sym.$id.desc"]?.let(::firstSentence),
            )
        }
    }

    private suspend fun faith(): List<QuizQuestion> {
        val names = repository.resolveHubStrings(
            SACRAMENTS.flatMap { listOf("sac.$it.label", "sac.$it.value") } + (1..10).map { "cmd.$it.value" },
            language,
        )
        val sacraments = SACRAMENTS.mapNotNull { id ->
            val right = names["sac.$id.label"] ?: return@mapNotNull null
            question(
                text = t["screen.quiz.q.sacrament"],
                right = right,
                wrong = SACRAMENTS.mapNotNull { names["sac.$it.label"] }.filter { it != right }.shuffled(random),
                image = SacramentImages.forFact("sac.$id"),
                fact = names["sac.$id.value"],
            )
        }
        val commandments = (1..10).mapNotNull { n ->
            question(
                text = fill("commandment", "title" to t["screen.catechism.commandments.title.$n"]),
                right = n.toString(),
                wrong = (1..10).filter { it != n }.shuffled(random).map { it.toString() },
                sortNumbers = true,
                fact = names["cmd.$n.value"],
            )
        }
        return sacraments.shuffled(random).take(5) + commandments.shuffled(random).take(5)
    }

    private suspend fun bible(): List<QuizQuestion> {
        val books = Bible.index().books
        fun name(i: Int) = bookNameAt(i, language) ?: books[i].name
        // "Exodus · Old Testament · Pentateuch · 40 chapters": built from the index, so it is always right.
        fun about(i: Int): String {
            val b = books[i]
            val testament = t[if (b.testament == "nt") "screen.bible.new_testament" else "screen.bible.old_testament"]
            val chapters = if (b.chapterCount == 1) t["screen.bible.chapter_one"]
            else t["screen.bible.chapters"].replace("{n}", b.chapterCount.toString())
            return listOf(name(i), testament, t["screen.bible.group.${b.group}"], chapters).joinToString(" · ")
        }
        // Only where every Bible keeps the same order: the Law and the New Testament.
        val ordered = books.indices.filter { i ->
            val b = books[i]
            i + 1 < books.size && (b.group == "pentateuch" || b.testament == "nt")
        }
        val next = ordered.mapNotNull { i ->
            val near = books.indices.filter { it != i && it != i + 1 && books[it].testament == books[i + 1].testament }
            question(
                fill("next_book", "book" to name(i)), name(i + 1), near.shuffled(random).map(::name),
                fact = about(i + 1),
            )
        }
        val groups = books.map { it.group }.distinct()
        val groupOf = books.indices
            // One-book groups give themselves away, and who wrote Hebrews is an open question.
            .filter { books[it].group !in setOf("acts", "revelation") && books[it].code != "HEB" }
            .mapNotNull { i ->
                val group = books[i].group
                question(
                    fill("group", "book" to name(i)),
                    t["screen.bible.group.$group"],
                    groups.filter { it != group }.shuffled(random).map { t["screen.bible.group.$it"] },
                    fact = about(i),
                )
            }
        return next.shuffled(random).take(5) + groupOf.shuffled(random).take(5)
    }

    private fun question(
        text: String,
        right: String,
        wrong: List<String>,
        image: DrawableResource? = null,
        asset: String? = null,
        sortNumbers: Boolean = false,
        fact: String? = null,
    ): QuizQuestion? {
        val others = wrong.filter { it != right }.distinct().take(OPTIONS - 1)
        if (others.size < OPTIONS - 1) return null
        val options = (others + right).let { o -> if (sortNumbers) o.sortedBy { it.toInt() } else o.shuffled(random) }
        return QuizQuestion(text, options, options.indexOf(right), image, asset, fact?.takeIf { it.isNotBlank() })
    }

    /**
     * Up to the first full stop that ends a sentence, so the banner stays a line or two. Stops in
     * the first 40 characters are skipped: they are abbreviations such as "St." more often than not.
     */
    private fun firstSentence(text: String): String {
        val trimmed = text.trim()
        val end = Regex("""[.!?।](\s|$)""").findAll(trimmed).firstOrNull { it.range.first >= 40 }?.range?.first
        return if (end == null) trimmed else trimmed.substring(0, end + 1)
    }

    private fun fill(key: String, vararg pairs: Pair<String, String>): String =
        pairs.fold(t["screen.quiz.q.$key"]) { text, (name, value) -> text.replace("{$name}", value) }

    /** "10-04" as "4 October". */
    private fun dayMonth(feastDay: String): String {
        val (month, day) = feastDay.split('-').map { it.toInt() }
        return "$day ${t["screen.saints.month.$month"]}"
    }

    companion object {
        const val QUESTIONS = 10
        const val OPTIONS = 4

        private val SACRAMENTS = listOf("baptism", "confirmation", "eucharist", "penance", "anointing", "orders", "matrimony")

        /** Saints many people could place; the rest of the catalogue would be guesswork. */
        internal val KNOWN_SAINTS = setOf(
            "agnes-of-rome", "aloysius-gonzaga", "alphonsa-of-india", "anne", "anthony-of-padua", "augustine-of-hippo",
            "benedict-of-nursia", "bernadette-soubirous", "blaise", "carlo-acutis", "catherine-of-siena", "cecilia",
            "charbel-makhlouf", "clare-of-assisi", "dominic", "edith-stein", "faustina-kowalska", "francis-de-sales",
            "francis-of-assisi", "francis-xavier", "george", "gianna-beretta-molla", "ignatius-of-loyola", "jerome",
            "joan-of-arc", "john-bosco", "john-the-baptist", "john-vianney", "joseph", "josephine-bakhita", "juan-diego",
            "kateri-tekakwitha", "lawrence", "lucy-of-syracuse", "luke-the-evangelist", "maria-goretti",
            "mark-the-evangelist", "martin-de-porres", "martin-of-tours", "mary-magdalene", "maximilian-kolbe",
            "michael-the-archangel", "monica", "nicholas-of-myra", "oscar-romero", "padre-pio", "patrick", "rita-of-cascia",
            "rose-of-lima", "sebastian", "stephen", "teresa-of-avila", "teresa-of-calcutta", "therese-of-lisieux",
            "thomas-aquinas", "valentine-of-rome", "vincent-de-paul",
        )

        /** Symbols that could fairly be called by another symbol's name in the same quiz. */
        private val AMBIGUOUS_SYMBOLS = setOf(
            "cross", "chi_rho", "labarum", "jesuit_ihs", "crown", "christ_king", "halo", "candle", "sword", "scroll",
            "gospel_book", "evangelist_john", "barque_of_peter", "net_boat", "triangle", "augustinian_heart",
        )
    }
}

class QuizScores(private val repository: CathopediaRepository) {
    fun best(topic: QuizTopic): Int? = best(topic.id)

    /** [id]: a topic's id, or a monthly set's route id. */
    fun best(id: String): Int? = repository.getPreference(KEY_PREFIX + id)?.toIntOrNull()

    fun record(id: String, score: Int) {
        if (score > (best(id) ?: -1)) repository.setPreference(KEY_PREFIX + id, score.toString())
    }

    companion object {
        const val KEY_PREFIX = "quiz_best_"
    }
}
