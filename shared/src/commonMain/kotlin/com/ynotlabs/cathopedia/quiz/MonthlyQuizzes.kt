package com.ynotlabs.cathopedia.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.random.Random

/**
 * files/quiz/monthly.json: Bible questions written by hand, a set each month.
 * Text is keyed by language code; a language that is missing falls back to
 * English, then Tamil (the sets start life in Tamil).
 */
@Serializable
data class MonthlyQuizFeed(
    val schemaVersion: Int = 1,
    /** ISO-8601 instant; the newer of the bundled, cached and remote copies wins. */
    val updated: String = "",
    val sets: List<MonthlyQuizSet> = emptyList(),
)

@Serializable
data class MonthlyQuizSet(
    /** Unique and never reused, e.g. "2027-01"; best scores are kept under it. */
    val id: String,
    /** "YYYY-MM": the month the set belongs to. Newest month is listed first. */
    val month: String,
    /** Optional name; without one the card shows the month. */
    val title: Map<String, String> = emptyMap(),
    /** Credit line shown under the title, e.g. the book or magazine the questions come from. */
    val source: Map<String, String> = emptyMap(),
    val questions: List<MonthlyQuestion> = emptyList(),
) {
    fun title(language: String) = title.localized(language)
    fun source(language: String) = source.localized(language)

    /** Questions that are complete in some language; the rest are skipped rather than shown broken. */
    fun playable(language: String): List<MonthlyQuestion> = questions.filter { it.isValid(language) }

    val year: Int? get() = month.substringBefore('-').toIntOrNull()
    val monthNumber: Int? get() = month.substringAfter('-', "").toIntOrNull()?.takeIf { it in 1..12 }
}

@Serializable
data class MonthlyQuestion(
    val q: Map<String, String> = emptyMap(),
    /** 2 to 5 choices per language, in the same order in every language. */
    val options: Map<String, List<String>> = emptyMap(),
    /** Index of the right choice in [options]. */
    val answer: Int = 0,
    /** Shown once answered, like the app's own quizzes. */
    val fact: Map<String, String> = emptyMap(),
    /** Bible reference for the answer, e.g. "Jn 3:16"; added after the fact. */
    val ref: String = "",
) {
    fun text(language: String) = q.localized(language)
    fun options(language: String): List<String> =
        options[language]?.takeIf { it.isNotEmpty() } ?: options["en"]?.takeIf { it.isNotEmpty() } ?: options["ta"].orEmpty()

    fun isValid(language: String): Boolean {
        val o = options(language)
        return text(language).isNotBlank() && o.size in 2..5 && answer in o.indices && o.all { it.isNotBlank() }
    }

    /** As the quiz screen plays it: choices shuffled, the answer followed. */
    fun toQuestion(language: String, random: Random): QuizQuestion {
        val o = options(language)
        val order = o.indices.shuffled(random)
        val shuffled = order.map { o[it] }
        val fact = listOf(fact.localized(language), ref).filter { it.isNotBlank() }.joinToString(" · ")
        return QuizQuestion(
            text = text(language),
            options = shuffled,
            answer = order.indexOf(answer),
            fact = fact.ifBlank { null },
        )
    }
}

private fun Map<String, String>.localized(language: String): String =
    this[language]?.takeIf { it.isNotBlank() } ?: this["en"]?.takeIf { it.isNotBlank() } ?: this["ta"].orEmpty()

/**
 * Like Catholic News: the file ships in the app and is also read from the
 * public repo, so a set merged to main reaches every install without a
 * release. The last good remote copy is kept for offline use.
 */
object MonthlyQuizzes {
    /** Route ids for a set start with this, to tell them from the built-in topics. */
    const val ROUTE_PREFIX = "monthly-"

    private const val FEED_PATH = "files/quiz/monthly.json"
    private const val REMOTE =
        "https://raw.githubusercontent.com/tonyaloysius18/Cathopedia/main/shared/src/commonMain/composeResources/files/quiz/monthly.json"
    private const val CACHE_KEY = "monthly_quiz_cache"

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var refreshed = false

    /** The current feed; null until [load] has run once. */
    var feed by mutableStateOf<MonthlyQuizFeed?>(null)
        private set

    /** Sets with at least one question to play in [language], newest month first. */
    fun sets(language: String): List<MonthlyQuizSet> =
        feed?.sets.orEmpty().filter { it.playable(language).isNotEmpty() }.sortedByDescending { it.month }

    fun set(id: String): MonthlyQuizSet? = feed?.sets?.firstOrNull { it.id == id }

    /** Loads the bundled and cached copies, then refreshes from the repo once per launch. */
    suspend fun load(repository: CathopediaRepository) {
        mutex.withLock {
            if (feed == null) feed = newer(bundled(), cached(repository))
        }
        refresh(repository)
    }

    private suspend fun refresh(repository: CathopediaRepository) = mutex.withLock {
        if (refreshed) return@withLock
        refreshed = true
        val text = withContext(Dispatchers.IO) {
            runCatching {
                val client = HttpClient { install(HttpTimeout) { requestTimeoutMillis = 10_000 } }
                try {
                    val response = client.get(REMOTE)
                    if (response.status.isSuccess()) response.bodyAsText() else null
                } finally {
                    client.close()
                }
            }.getOrNull()
        } ?: return@withLock
        val remote = parse(text) ?: return@withLock
        if (remote.updated > feed?.updated.orEmpty()) {
            feed = remote
            repository.setPreference(CACHE_KEY, text)
        }
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun bundled(): MonthlyQuizFeed? =
        runCatching { Res.readBytes(FEED_PATH).decodeToString() }.getOrNull()?.let(::parse)

    private fun cached(repository: CathopediaRepository): MonthlyQuizFeed? =
        repository.getPreference(CACHE_KEY)?.let(::parse)

    private fun parse(text: String): MonthlyQuizFeed? =
        runCatching { json.decodeFromString<MonthlyQuizFeed>(text) }.getOrNull()?.takeIf { it.schemaVersion == 1 }

    private fun newer(a: MonthlyQuizFeed?, b: MonthlyQuizFeed?): MonthlyQuizFeed =
        listOfNotNull(a, b).maxByOrNull { it.updated } ?: MonthlyQuizFeed()
}
