package com.ynotlabs.cathopedia.data

import com.ynotlabs.cathopedia.db.CathopediaDatabase
import com.ynotlabs.cathopedia.model.ApostleDetail
import com.ynotlabs.cathopedia.model.ApparitionDetail
import com.ynotlabs.cathopedia.model.Intention
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.PilgrimagePlans
import com.ynotlabs.cathopedia.model.SavedItem
import com.ynotlabs.cathopedia.model.SavedKind
import com.ynotlabs.cathopedia.model.ChurchDetail
import com.ynotlabs.cathopedia.model.ContentSummary
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.content.hubContentJson
import com.ynotlabs.cathopedia.content.model.Block
import com.ynotlabs.cathopedia.content.model.EntityRef
import com.ynotlabs.cathopedia.content.model.EntityType
import com.ynotlabs.cathopedia.model.FeastDetail
import com.ynotlabs.cathopedia.model.HubArticleDetail
import com.ynotlabs.cathopedia.model.HubArticleSummary
import com.ynotlabs.cathopedia.model.HubDetail
import com.ynotlabs.cathopedia.model.HubDiagramDetail
import com.ynotlabs.cathopedia.model.HubFactSheetDetail
import com.ynotlabs.cathopedia.model.HubHotspotDetail
import com.ynotlabs.cathopedia.model.HubSectionSummary
import com.ynotlabs.cathopedia.model.HubStepperDetail
import com.ynotlabs.cathopedia.model.HubSummary
import com.ynotlabs.cathopedia.model.HubTimelineDetail
import com.ynotlabs.cathopedia.model.DocumentDetail
import com.ynotlabs.cathopedia.model.DocumentPopeGroup
import com.ynotlabs.cathopedia.model.MiracleDetail
import com.ynotlabs.cathopedia.model.MysteryDetail
import com.ynotlabs.cathopedia.model.MysterySet
import com.ynotlabs.cathopedia.model.MysterySummary
import com.ynotlabs.cathopedia.model.PopeDetail
import com.ynotlabs.cathopedia.model.PRAYER_SEARCH_ENTITY_TYPE
import com.ynotlabs.cathopedia.model.AppSearchResult
import com.ynotlabs.cathopedia.model.SearchTarget
import com.ynotlabs.cathopedia.model.PrayerCategory
import com.ynotlabs.cathopedia.model.PrayerDetail
import com.ynotlabs.cathopedia.model.PrayerSummary
import com.ynotlabs.cathopedia.model.RelatedItem
import com.ynotlabs.cathopedia.model.SaintDetail
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.random.Random

/**
 * Single access point onto the bundled SQLite database. Every list/detail query
 * is language-scoped per the Phase 0 content model; search is FTS5-backed and
 * optionally filtered by content type.
 */
@OptIn(ExperimentalTime::class)
class CathopediaRepository(private val database: CathopediaDatabase) {

    /** Global search includes every published topic and devotional guide, as well as entities. */
    suspend fun searchAll(query: String, language: String, limit: Long = 150): List<AppSearchResult> =
        withContext(Dispatchers.Default) {
            val tokens = SearchQuery.tokens(query)
            if (tokens.isEmpty() || limit <= 0) return@withContext emptyList()

            // Hits matched only through the English or Latin index, by result key.
            val foundElsewhere = mutableMapOf<String, Pair<String, String>>()
            fun fetch(words: List<String>): List<AppSearchResult> =
                listOf(language, "en", "la").distinct().flatMap { lang ->
                    database.searchQueries.search(SearchQuery.match(words), lang, null, limit)
                        .executeAsList().mapNotNull { row ->
                            val target = SearchTarget.decode(row.entityType, row.entityId) ?: return@mapNotNull null
                            val artwork = when (target) {
                                is SearchTarget.Article -> database.hubContentQueries.selectArticle(target.id).executeAsOneOrNull()?.hero_asset
                                is SearchTarget.Hub -> database.hubContentQueries.selectHub(target.id).executeAsOneOrNull()?.hero_asset
                                is SearchTarget.Section -> database.hubContentQueries.selectSections(target.hubId).executeAsList()
                                    .find { it.id == target.id }?.hero_asset
                                else -> null
                            }
                            AppSearchResult(target, row.name.orEmpty(), row.summary.orEmpty(), artwork)
                                .also { if (lang != language) foundElsewhere.getOrPut(it.key) { row.entityType!! to row.entityId!! } }
                        }
                }.distinctBy { it.key }

            var matchedTokens = tokens
            var results = fetch(tokens)
            if (results.isEmpty()) {
                val vocabulary = database.searchQueries.searchNames(language).executeAsList()
                    .flatMap { SearchQuery.tokens(it.name.orEmpty()) }.toSet()
                matchedTokens = SearchQuery.corrected(tokens, vocabulary)
                if (matchedTokens != tokens) results = fetch(matchedTokens)
            }
            // Keep direct title matches ahead of incidental mentions in long articles.
            results.sortedBy { result ->
                val title = SearchQuery.tokens(result.name)
                when {
                    title == matchedTokens -> 0
                    matchedTokens.all { token -> title.any { it.startsWith(token) } } -> 1
                    else -> 2
                }
            }.take(limit.toInt()).map { result ->
                // Ranked by the name that matched; shown in the reader's language when it exists
                // ("Francis" finds the English row, a Tamil or French reader still sees their own text).
                val (type, id) = foundElsewhere[result.key] ?: return@map result
                database.searchQueries.entryFor(type, id, language).executeAsOneOrNull()
                    ?.let { result.copy(name = it.name ?: result.name, summary = it.summary ?: result.summary) }
                    ?: result
            }
        }

    // Sainted popes live in PopeEntity, so they're merged in (as POPE items, opening the
    // pope page) — otherwise the Saints section never shows e.g. St John Paul II.
    suspend fun listSaints(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        val saints = database.saintQueries.selectAllSaints(language = language, fallbackLang = "en")
            .executeAsList()
            .map {
                ContentSummary(
                    type = ContentType.SAINT,
                    id = it.id,
                    // Non-null: COALESCE(language, "en") is nullable to SQLDelight's static
                    // analysis (both sides come from a LEFT JOIN), but every row is guaranteed
                    // to have at least English text, so this can never actually be null.
                    name = it.name!!,
                    summary = it.summary!!,
                    imageUrl = it.imageUrl,
                    feastDay = it.feastDay
                )
            }
        val popes = database.popeQueries.selectSaintedPopes(language = language, fallbackLang = "en")
            .executeAsList()
            .map {
                ContentSummary(
                    type = ContentType.POPE,
                    id = it.id,
                    name = it.name!!,
                    summary = it.summary!!,
                    imageUrl = it.imageUrl,
                    feastDay = it.feastDay
                )
            }
        (saints + popes).sortedBy { it.name.lowercase() }
    }

    suspend fun saintsOfToday(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        val today = LiturgicalCalendar.today()
        val feastDay = "${today.monthNumber.toString().padStart(2, '0')}-${today.dayOfMonth.toString().padStart(2, '0')}"
        saintsByFeastDay(feastDay, language)
    }

    // Sainted popes live in PopeEntity, not SaintEntity, so they're merged in here —
    // otherwise e.g. St Callixtus I (14 Oct) or St John Paul II (22 Oct) never show.
    suspend fun saintsByFeastDay(feastDay: String, language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        val saints = database.saintQueries.selectSaintsByFeastDay(language = language, fallbackLang = "en", feastDay = feastDay)
            .executeAsList()
            .map {
                ContentSummary(
                    type = ContentType.SAINT,
                    id = it.id,
                    name = it.name!!,
                    summary = it.summary!!,
                    imageUrl = it.imageUrl,
                    feastDay = it.feastDay
                )
            }
        val popes = database.popeQueries.selectPopesByFeastDay(language = language, fallbackLang = "en", feastDay = feastDay)
            .executeAsList()
            .map {
                ContentSummary(
                    type = ContentType.POPE,
                    id = it.id,
                    name = it.name!!,
                    summary = it.summary!!,
                    imageUrl = it.imageUrl,
                    feastDay = it.feastDay
                )
            }
        saints + popes
    }

    suspend fun saintDetail(id: String, language: String): SaintDetail? = withContext(Dispatchers.Default) {
        database.saintQueries.selectSaintDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            SaintDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                feastDay = it.feastDay,
                canonizationYear = it.canonizationYear,
                patronage = it.patronage,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.SAINT, id),
            )
        }
    }

    suspend fun listPopes(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.popeQueries.selectAllPopes(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.POPE, it.id, it.name!!, it.summary!!, it.imageUrl, it.papacyStartYear, papacyStart = it.papacyStart, papacyEnd = it.papacyEnd) }
    }

    suspend fun popeDetail(id: String, language: String): PopeDetail? = withContext(Dispatchers.Default) {
        database.popeQueries.selectPopeDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            PopeDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                regnalNumber = it.regnalNumber,
                papacyStart = it.papacyStart,
                papacyEnd = it.papacyEnd,
                feastDay = it.feastDay,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.POPE, id),
            )
        }
    }

    suspend fun listApostles(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.apostleQueries.selectAllApostles(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.APOSTLE, it.id, it.name!!, it.summary!!, it.imageUrl) }
    }

    suspend fun apostleDetail(id: String, language: String): ApostleDetail? = withContext(Dispatchers.Default) {
        database.apostleQueries.selectApostleDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            ApostleDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                originalName = it.originalName,
                martyrdom = it.martyrdom,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.APOSTLE, id),
            )
        }
    }

    suspend fun listChurches(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.churchQueries.selectAllChurches(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.CHURCH, it.id, it.name!!, it.summary!!, it.imageUrl) }
    }

    suspend fun churchDetail(id: String, language: String): ChurchDetail? = withContext(Dispatchers.Default) {
        database.churchQueries.selectChurchDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            ChurchDetail(
                id = it.id,
                address = it.address,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                latitude = it.latitude,
                longitude = it.longitude,
                foundedYear = it.foundedYear,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.CHURCH, id),
            )
        }
    }

    suspend fun listApparitions(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.apparitionQueries.selectAllApparitions(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.APPARITION, it.id, it.name!!, it.summary!!, it.imageUrl) }
    }

    suspend fun apparitionDetail(id: String, language: String): ApparitionDetail? = withContext(Dispatchers.Default) {
        database.apparitionQueries.selectApparitionDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            ApparitionDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                location = it.location,
                apparitionYear = it.apparitionYear,
                approvalStatus = it.approvalStatus,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.APPARITION, id),
            )
        }
    }

    suspend fun listMiracles(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.miracleQueries.selectAllMiracles(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.MIRACLE, it.id, it.name!!, it.summary!!, it.imageUrl) }
    }

    suspend fun miracleDetail(id: String, language: String): MiracleDetail? = withContext(Dispatchers.Default) {
        database.miracleQueries.selectMiracleDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            MiracleDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                location = it.location,
                miracleYear = it.miracleYear,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.MIRACLE, id),
            )
        }
    }

    suspend fun listDocuments(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.documentQueries.selectAllDocuments(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.DOCUMENT, it.id, it.name!!, it.summary!!, it.imageUrl) }
    }

    /** One kind of papal document — what the Encyclical row on Kinds of Papal Documents opens. */
    suspend fun listDocumentsOfKind(kind: String, language: String): List<ContentSummary> =
        withContext(Dispatchers.Default) {
            database.documentQueries.selectDocumentsOfKind(language = language, fallbackLang = "en", kind = kind)
                .executeAsList()
                .map { ContentSummary(ContentType.DOCUMENT, it.id, it.name!!, it.summary!!, it.imageUrl) }
        }

    /**
     * The same list grouped by promulgating pope, most recent pope first and each
     * pope's documents newest first. Pope display names come from the pope entities
     * we already carry; a document whose pope we do not have falls back to its id.
     */
    suspend fun documentsOfKindByPope(kind: String, language: String): List<DocumentPopeGroup> =
        withContext(Dispatchers.Default) {
            val rows = database.documentQueries.selectDocumentsOfKind(language = language, fallbackLang = "en", kind = kind)
                .executeAsList()
            rows.groupBy { it.popeId ?: "" }
                .map { (popeId, docs) ->
                    DocumentPopeGroup(
                        popeId = popeId.ifBlank { null },
                        popeName = popeId.takeIf { it.isNotBlank() }
                            ?.let { summaryOf(ContentType.POPE, it, language)?.name } ?: popeId,
                        documents = docs.map {
                            ContentSummary(ContentType.DOCUMENT, it.id, it.name!!, it.summary!!, it.imageUrl)
                        },
                        // Sort groups by the pope's latest document rather than by name:
                        // regnal numerals do not sort chronologically as text.
                        latestYear = docs.maxOfOrNull { it.documentYear ?: 0L } ?: 0L,
                    )
                }
                .sortedByDescending { it.latestYear }
        }

    suspend fun countDocumentsOfKind(kind: String, language: String): Int = withContext(Dispatchers.Default) {
        database.documentQueries.countDocumentsOfKind(language = language, fallbackLang = "en", kind = kind)
            .executeAsOne().toInt()
    }

    suspend fun documentDetail(id: String, language: String): DocumentDetail? = withContext(Dispatchers.Default) {
        database.documentQueries.selectDocumentDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            DocumentDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                kind = it.kind,
                popeId = it.popeId,
                promulgated = it.promulgated,
                documentYear = it.documentYear,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.DOCUMENT, id),
            )
        }
    }

    suspend fun listFeasts(language: String): List<ContentSummary> = withContext(Dispatchers.Default) {
        database.feastQueries.selectAllFeasts(language = language, fallbackLang = "en")
            .executeAsList()
            .map { ContentSummary(ContentType.FEAST, it.id, it.name!!, it.summary!!, it.imageUrl, rank = it.rank) }
    }

    /**
     * The feast (if any) celebrated on [today] — cross-references each feast's raw
     * `date` string against [LiturgicalCalendar.resolveDate] rather than a SQL date
     * comparison, since movable feasts ("Movable" in the content data) have no
     * calendar date until resolved against that year's Easter. Prefers the
     * higher-ranking feast if more than one somehow lands on the same day.
     */
    suspend fun feastOfToday(language: String, today: LocalDate = LiturgicalCalendar.today()): ContentSummary? =
        withContext(Dispatchers.Default) {
            val todaysFeastIds = database.feastQueries.selectFeastDates()
                .executeAsList()
                .filter { LiturgicalCalendar.resolveDate(it.date, it.id, today.year) == today }
                .map { it.id }
                .toSet()
            if (todaysFeastIds.isEmpty()) return@withContext null

            listFeasts(language)
                .filter { it.id in todaysFeastIds }
                .minByOrNull { if (it.rank == "Solemnity") 0 else 1 }
        }

    /**
     * Every feast from [from] onward, resolved to its actual calendar date and
     * paired with its localized name/summary, ready to hand to a
     * [com.ynotlabs.cathopedia.notifications.FeastNotificationScheduler]. Looks up
     * to three years ahead so [limit] is always filled even right after a content
     * update adds new feasts, then returns the earliest [limit] by date.
     */
    suspend fun upcomingFeasts(
        language: String,
        from: LocalDate = LiturgicalCalendar.today(),
        limit: Int = 60,
    ): List<Pair<LocalDate, ContentSummary>> = withContext(Dispatchers.Default) {
        val rawDates = database.feastQueries.selectFeastDates().executeAsList()
        val textById = listFeasts(language).associateBy { it.id }

        (from.year until from.year + 3)
            .asSequence()
            .flatMap { year ->
                rawDates.asSequence().mapNotNull { row ->
                    val resolved = LiturgicalCalendar.resolveDate(row.date, row.id, year) ?: return@mapNotNull null
                    if (resolved < from) return@mapNotNull null
                    val summary = textById[row.id] ?: return@mapNotNull null
                    resolved to summary
                }
            }
            .sortedBy { it.first }
            .take(limit)
            .toList()
    }

    suspend fun feastDetail(id: String, language: String): FeastDetail? = withContext(Dispatchers.Default) {
        database.feastQueries.selectFeastDetail(language = language, fallbackLang = "en", id = id).executeAsOneOrNull()?.let {
            FeastDetail(
                id = it.id,
                name = it.name!!,
                summary = it.summary!!,
                body = it.body!!,
                date = it.date,
                rank = it.rank,
                imageUrl = it.imageUrl,
                sourceUrl = it.sourceUrl,
                sourceAttribution = it.sourceAttribution,
                related = relatedItems(ContentType.FEAST, id),
            )
        }
    }

    /** Cross-links resolved from EntityRelation, merged from both directions. */
    private fun relatedItems(type: ContentType, id: String): List<RelatedItem> {
        val outgoing = database.relationQueries.selectRelationsFrom(type.tag, id)
            .executeAsList()
            .map { RelatedItem(ContentType.fromTag(it.toType), it.toId, it.relationKind) }
        val incoming = database.relationQueries.selectRelationsTo(type.tag, id)
            .executeAsList()
            .map { RelatedItem(ContentType.fromTag(it.fromType), it.fromId, it.relationKind) }
        return outgoing + incoming
    }

    fun addRelation(from: ContentType, fromId: String, to: ContentType, toId: String, kind: String) {
        database.relationQueries.insertRelation(from.tag, fromId, to.tag, toId, kind)
    }

    /** Re-indexes one entity's language-tagged text into the FTS5 table. Call after every text insert. */
    fun reindexSearch(type: ContentType, id: String, language: String, name: String, summary: String, body: String) {
        database.searchQueries.deleteSearchEntriesFor(type.tag, id, language)
        database.searchQueries.insertSearchEntry(type.tag, id, language, name, summary, body)
    }

    suspend fun search(
        query: String,
        language: String,
        type: ContentType? = null,
        limit: Long = 50,
    ): List<ContentSummary> = withContext(Dispatchers.Default) {
        // FTS5 prefix match so "franc*" finds "Francis" as the user is still typing.
        val matchQuery = SearchQuery.match(query)
        if (matchQuery.isBlank()) return@withContext emptyList()

        database.searchQueries.search(
            matchQuery = matchQuery,
            language = language,
            entityTypeFilter = type?.tag,
            resultLimit = limit,
        )
            .executeAsList()
            .mapNotNull {
                // FTS5 virtual tables can't express NOT NULL, so SQLDelight infers these
                // columns as nullable even though every row is written by insertSearchEntry
                // with real values — safe to assert non-null here.
                val entityType = it.entityType ?: return@mapNotNull null

                // Legacy encyclopedia-only callers do not consume topic/prayer destinations.
                val contentType = ContentType.entries.find { it.tag == entityType } ?: return@mapNotNull null

                ContentSummary(
                    type = contentType,
                    id = it.entityId!!,
                    name = it.name!!,
                    summary = it.summary!!
                )
            }
            .distinctBy { it.type.tag + it.id }
    }

    /** Dispatches to the right per-type list query — used wherever the UI works across all 7 types generically. */
    suspend fun listByType(type: ContentType, language: String): List<ContentSummary> = when (type) {
        ContentType.SAINT -> listSaints(language)
        ContentType.POPE -> listPopes(language)
        ContentType.APOSTLE -> listApostles(language)
        ContentType.CHURCH -> listChurches(language)
        ContentType.APPARITION -> listApparitions(language)
        ContentType.MIRACLE -> listMiracles(language)
        ContentType.FEAST -> listFeasts(language)
        ContentType.DOCUMENT -> listDocuments(language)
    }

    /**
     * How many entries each content type holds, for the Explore tiles.
     *
     * A COUNT per type rather than [listByType]`.size`: the tiles need seven numbers, not the
     * seven hundred-odd summaries that counting by loading would pull off disk first.
     */
    suspend fun contentCounts(language: String): Map<ContentType, Int> = withContext(Dispatchers.Default) {
        mapOf(
            ContentType.SAINT to (database.saintQueries.countSaints(language = language, fallbackLang = "en").executeAsOne() +
                database.popeQueries.countSaintedPopes().executeAsOne()).toInt(),
            ContentType.POPE to database.popeQueries.countPopes(language = language, fallbackLang = "en").executeAsOne().toInt(),
            ContentType.APOSTLE to database.apostleQueries.countApostles(language = language, fallbackLang = "en").executeAsOne().toInt(),
            ContentType.CHURCH to database.churchQueries.countChurches(language = language, fallbackLang = "en").executeAsOne().toInt(),
            ContentType.APPARITION to database.apparitionQueries.countApparitions(language = language, fallbackLang = "en").executeAsOne().toInt(),
            ContentType.MIRACLE to database.miracleQueries.countMiracles(language = language, fallbackLang = "en").executeAsOne().toInt(),
            ContentType.FEAST to database.feastQueries.countFeasts(language = language, fallbackLang = "en").executeAsOne().toInt(),
        )
    }

    /** Resolves a related item's display name — used to label Connected chips with a real title, not a raw id. */
    suspend fun summaryOf(type: ContentType, id: String, language: String): ContentSummary? =
        listByType(type, language).firstOrNull { it.id == id }

    // ---- Search History ----

    suspend fun addSearchHistory(query: String) = withContext(Dispatchers.Default) {
        val cleaned = query.trim()
        if (cleaned.isNotEmpty()) {
            database.searchHistoryQueries.insertSearch(cleaned, Clock.System.now().toEpochMilliseconds())
        }
    }

    suspend fun getSearchHistory(): List<String> = withContext(Dispatchers.Default) {
        database.searchHistoryQueries.selectAllHistory().executeAsList()
    }

    suspend fun removeSearchHistory(query: String) = withContext(Dispatchers.Default) {
        database.searchHistoryQueries.deleteHistory(query)
    }

    suspend fun clearSearchHistory() = withContext(Dispatchers.Default) {
        database.searchHistoryQueries.clearAllHistory()
    }

    // ---- Bookmarks (Saved tab) ----

    suspend fun isBookmarked(type: ContentType, id: String): Boolean = withContext(Dispatchers.Default) {
        database.bookmarkQueries.selectBookmark(type.tag, id).executeAsOneOrNull() != null
    }

    /** Toggles the bookmark and returns the new state. */
    suspend fun toggleBookmark(type: ContentType, id: String, name: String, summary: String): Boolean =
        withContext(Dispatchers.Default) {
            val existing = database.bookmarkQueries.selectBookmark(type.tag, id).executeAsOneOrNull()
            if (existing != null) {
                database.bookmarkQueries.deleteBookmark(type.tag, id)
                false
            } else {
                database.bookmarkQueries.insertBookmark(
                    type.tag, id, name, summary, null, Clock.System.now().toEpochMilliseconds(),
                )
                true
            }
        }

    suspend fun isPageSaved(kind: SavedKind, id: String): Boolean = withContext(Dispatchers.Default) {
        database.bookmarkQueries.selectBookmark(kind.pageTag, id).executeAsOneOrNull() != null
    }

    /** Saves or forgets a hub article or section; [id] is a SavedPageId. */
    suspend fun setPageSaved(kind: SavedKind, id: String, saved: Boolean) = withContext(Dispatchers.Default) {
        if (saved) {
            // The title is looked up again in the reader's language every time the list is shown.
            database.bookmarkQueries.insertBookmark(kind.pageTag, id, "", "", null, Clock.System.now().toEpochMilliseconds())
        } else {
            database.bookmarkQueries.deleteBookmark(kind.pageTag, id)
        }
        Unit
    }

    private val SavedKind.pageTag: String
        get() = when (this) {
            SavedKind.ARTICLE -> "article"
            SavedKind.SECTION -> "section"
            else -> error("$this is not a page")
        }

    /**
     * Saints, places, articles… saved in the Bookmark table, newest first. The stored name and
     * summary may be in another language; each one is re-resolved in [language] and the stored
     * text is only a fallback.
     */
    suspend fun listBookmarks(language: String): List<SavedItem> = withContext(Dispatchers.Default) {
        val rows = database.bookmarkQueries.selectAllBookmarks().executeAsList()
        val types = ContentType.entries.associateBy { it.tag }
        val byType = rows.mapNotNull { types[it.entityType] }.distinct()
            .associateWith { type -> listByType(type, language).associateBy { it.id } }
        rows.mapNotNull { row ->
            val type = types[row.entityType]
            if (type != null) {
                val current = byType[type]?.get(row.entityId)
                SavedItem(SavedKind.ENTITY, row.entityId, current?.name ?: row.name, current?.summary ?: row.summary, type)
            } else {
                savedPage(row.entityType, row.entityId, language)
            }
        }
    }

    /** Null when this version of the app does not have the page. */
    private suspend fun savedPage(tag: String, id: String, language: String): SavedItem? {
        val kind = listOf(SavedKind.ARTICLE, SavedKind.SECTION).firstOrNull { it.pageTag == tag } ?: return null
        val (hubId, pageId) = SavedPageId.parse(id)
        val (titleKey, summaryKey) = if (kind == SavedKind.ARTICLE) {
            hubArticle(pageId)?.let { it.titleKey to it.leadKey }
        } else {
            hubDetail(hubId)?.sections?.find { it.id == pageId }?.let { it.titleKey to it.summaryKey }
        } ?: return null
        val text = resolveHubStrings(listOfNotNull(titleKey, summaryKey), language)
        return SavedItem(kind, id, text[titleKey] ?: return null, summaryKey?.let(text::get).orEmpty())
    }

    // ---- Prayer intentions ----

    suspend fun listIntentions(): List<Intention> = withContext(Dispatchers.Default) {
        database.intentionQueries.selectAllIntentions().executeAsList().map {
            Intention(
                id = it.id,
                body = it.body,
                createdAt = it.createdAt,
                timesPrayed = it.timesPrayed.toInt(),
                lastPrayedOn = it.lastPrayedOn?.let { day -> runCatching { LocalDate.parse(day) }.getOrNull() },
                answeredAt = it.answeredAt,
            )
        }
    }

    suspend fun addIntention(body: String) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        database.intentionQueries.insertIntention("$now-${Random.nextInt(1_000_000)}", body, now, 0, null, null)
        Unit
    }

    /** Puts back a deleted intention with its dates and prayers. */
    suspend fun restoreIntention(intention: Intention) = withContext(Dispatchers.Default) {
        database.intentionQueries.insertIntention(
            intention.id, intention.body, intention.createdAt, intention.timesPrayed.toLong(),
            intention.lastPrayedOn?.toString(), intention.answeredAt,
        )
        Unit
    }

    suspend fun editIntention(id: String, body: String) = withContext(Dispatchers.Default) {
        database.intentionQueries.updateIntentionBody(body, id)
        Unit
    }

    /** Counts a prayer for [intention] today, or takes today's back. */
    suspend fun setIntentionPrayed(intention: Intention, today: LocalDate, prayed: Boolean) = withContext(Dispatchers.Default) {
        if ((intention.lastPrayedOn == today) == prayed) return@withContext
        database.intentionQueries.setIntentionPrayed(
            timesPrayed = (intention.timesPrayed + if (prayed) 1 else -1).coerceAtLeast(0).toLong(),
            lastPrayedOn = if (prayed) today.toString() else null,
            id = intention.id,
        )
        Unit
    }

    suspend fun setIntentionAnswered(id: String, answered: Boolean) = withContext(Dispatchers.Default) {
        database.intentionQueries.setIntentionAnswered(if (answered) Clock.System.now().toEpochMilliseconds() else null, id)
        Unit
    }

    suspend fun deleteIntention(id: String) = withContext(Dispatchers.Default) {
        database.intentionQueries.deleteIntention(id)
        Unit
    }

    // ---- Pilgrimages ----

    suspend fun listPilgrimages(): List<Pilgrimage> = withContext(Dispatchers.Default) {
        database.pilgrimageQueries.selectAllPilgrimages().executeAsList().mapNotNull { PilgrimagePlans.decode(it.plan) }
    }

    suspend fun pilgrimage(id: String): Pilgrimage? = withContext(Dispatchers.Default) {
        database.pilgrimageQueries.selectPilgrimage(id).executeAsOneOrNull()?.let(PilgrimagePlans::decode)
    }

    suspend fun savePilgrimage(plan: Pilgrimage) = withContext(Dispatchers.Default) {
        database.pilgrimageQueries.savePilgrimage(plan.id, plan.start.toString(), PilgrimagePlans.encode(plan))
        Unit
    }

    /** Adds a plan someone sent. Null if [text] is not one. Links to pages this app does not have are dropped. */
    suspend fun importPilgrimage(text: String, language: String): Pilgrimage? {
        val plan = PilgrimagePlans.fromShared(text, newId()) ?: return null
        val known = plan.copy(
            place = plan.place?.takeIf { exists(it, language) },
            stops = plan.stops.map { stop -> stop.copy(link = stop.link?.takeIf { exists(it, language) }) },
        )
        savePilgrimage(known)
        return known
    }

    private suspend fun exists(link: PilgrimLink, language: String): Boolean = when (link.kind) {
        PilgrimLink.STATIONS, PilgrimLink.CONFESSION -> true
        PilgrimLink.PRAYER -> prayerDetail(link.id, language) != null
        else -> link.place?.let { summaryOf(it, link.id, language) } != null
    }

    suspend fun deletePilgrimage(id: String) = withContext(Dispatchers.Default) {
        database.pilgrimageQueries.deletePilgrimage(id)
        Unit
    }

    /** An id for something the reader makes: a pilgrimage, a stop, a thing to pack. */
    fun newId(): String = "${Clock.System.now().toEpochMilliseconds()}-${Random.nextInt(1_000_000)}"

    // ---- Recently viewed / Discover (Home) ----

    fun recordView(type: ContentType, id: String, name: String, summary: String) {
        database.recentlyViewedQueries.recordView(
            type.tag, id, name, summary, Clock.System.now().toEpochMilliseconds(),
        )
    }

    /** The stored name/summary is a snapshot in whatever language was active when viewed; re-resolve it. */
    suspend fun mostRecentlyViewed(language: String): ContentSummary? = withContext(Dispatchers.Default) {
        database.recentlyViewedQueries.selectMostRecent().executeAsOneOrNull()?.let {
            val type = ContentType.fromTag(it.entityType)
            summaryOf(type, it.entityId, language) ?: ContentSummary(type, it.entityId, it.name, it.summary)
        }
    }

    /** One entity, picked at random across every type, for Home's Discover card. */
    suspend fun discoverPick(language: String): ContentSummary? = withContext(Dispatchers.Default) {
        val types = ContentType.entries.shuffled()
        for (type in types) {
            val items = listByType(type, language)
            if (items.isNotEmpty()) return@withContext items[Random.nextInt(items.size)]
        }
        null
    }

    // ---- Prayers ----

    suspend fun listPrayers(category: PrayerCategory, language: String): List<PrayerSummary> =
        withContext(Dispatchers.Default) {
            database.prayerQueries.selectPrayersByCategory(language, category.tag).executeAsList().map {
                PrayerSummary(
                    it.id,
                    it.title ?: it.id.hyphenatedToTitle(),
                    it.subtitle,
                    PrayerCategory.fromTag(it.category),
                    it.isSequence == 1L
                )
            }
        }

    /**
     * The prayer after [id] in library order (categories in order, each by its sort
     * order), wrapping around at the end; null when [id] is the only one.
     */
    suspend fun nextPrayer(id: String, language: String): PrayerSummary? {
        val all = PrayerCategory.entries.flatMap { listPrayers(it, language) }
        val index = all.indexOfFirst { it.id == id }
        if (all.size < 2) return null
        return all[(index + 1).mod(all.size)]
    }

    suspend fun prayerDetail(id: String, language: String): PrayerDetail? = withContext(Dispatchers.Default) {
        database.prayerQueries.selectPrayerDetail(language = language, id = id).executeAsOneOrNull()?.let {
            PrayerDetail(
                id = it.id,
                category = PrayerCategory.fromTag(it.category),
                isSequence = it.isSequence == 1L,
                title = it.title ?: it.id.hyphenatedToTitle(),
                subtitle = it.subtitle,
                bodyMd = it.bodyMd ?: "",
                about = it.about ?: "",
                attribution = it.attribution,
                source = it.source ?: "",
                availableLanguages = database.prayerQueries.selectPrayerLanguages(id).executeAsList(),
            )
        }
    }

    /** FTS5 search scoped to prayers only — see the PRAYER_SEARCH_ENTITY_TYPE note in ContentLoader. */
    suspend fun searchPrayers(query: String, language: String, limit: Long = 50): List<PrayerSummary> =
        withContext(Dispatchers.Default) {
            val matchQuery = SearchQuery.match(query)
            if (matchQuery.isBlank()) return@withContext emptyList()

            database.searchQueries.search(
                matchQuery = matchQuery,
                language = language,
                entityTypeFilter = PRAYER_SEARCH_ENTITY_TYPE,
                resultLimit = limit,
            ).executeAsList().mapNotNull { row ->
                // Search rows carry only title/subtitle, not the full body — resolve
                // against PrayerEntity for category/isSequence so results can be
                // grouped/routed the same as a regular list row.
                val id = row.entityId ?: return@mapNotNull null
                database.prayerQueries.selectPrayerDetail(language = language, id = id).executeAsOneOrNull()?.let {
                    PrayerSummary(
                        it.id,
                        it.title ?: it.id.hyphenatedToTitle(),
                        it.subtitle,
                        PrayerCategory.fromTag(it.category),
                        it.isSequence == 1L
                    )
                }
            }.distinctBy { it.id }
        }

    /**
     * Favourite prayer summaries in reading language, pinned atop PrayersHome.
     * Reuses [prayerDetail] per id rather than a new joined query — favourites
     * are a short list, and this naturally excludes a favourite whose text
     * isn't sourced in [language] yet, same as every other prayer list query.
     */
    suspend fun listFavoritePrayers(language: String): List<PrayerSummary> = withContext(Dispatchers.Default) {
        database.prayerUserStateQueries.selectFavoritePrayerIds().executeAsList().mapNotNull { id ->
            database.prayerQueries.selectPrayerDetail(language = language, id = id).executeAsOneOrNull()?.let {
                PrayerSummary(
                    it.id,
                    it.title ?: it.id.hyphenatedToTitle(),
                    it.subtitle,
                    PrayerCategory.fromTag(it.category),
                    it.isSequence == 1L
                )
            }
        }
    }

    suspend fun isPrayerFavorite(id: String): Boolean = withContext(Dispatchers.Default) {
        database.prayerUserStateQueries.selectPrayerUserState(id).executeAsOneOrNull()?.isFavorite == 1L
    }

    suspend fun listFavoritePrayerIds(): List<String> = withContext(Dispatchers.Default) {
        database.prayerUserStateQueries.selectFavoritePrayerIds().executeAsList()
    }

    /** Toggles the favourite and returns the new state. */
    suspend fun togglePrayerFavorite(id: String): Boolean = withContext(Dispatchers.Default) {
        val newState = !(database.prayerUserStateQueries.selectPrayerUserState(id).executeAsOneOrNull()?.isFavorite == 1L)
        database.prayerUserStateQueries.setPrayerFavorite(if (newState) 1L else 0L, id)
        newState
    }

    /** Bumps timesPrayed and lastOpenedAt — call when a prayer (or the Rosary) is actually recited, not merely viewed. */
    suspend fun recordPrayerRecited(id: String) = withContext(Dispatchers.Default) {
        database.prayerUserStateQueries.recordPrayerOpened(Clock.System.now().toEpochMilliseconds(), id)
    }

    // ---- Rosary mysteries ----

    suspend fun listMysteries(set: MysterySet, language: String): List<MysterySummary> =
        withContext(Dispatchers.Default) {
            database.mysteryQueries.selectMysteriesBySet(language, set.tag).executeAsList().map {
                MysterySummary(it.id, MysterySet.fromTag(it.mysterySet), it.sortOrder, it.title, it.scriptureRef, it.fruit)
            }
        }

    suspend fun mysteryDetail(id: String, language: String): MysteryDetail? = withContext(Dispatchers.Default) {
        database.mysteryQueries.selectMysteryDetail(language = language, id = id).executeAsOneOrNull()?.let {
            MysteryDetail(
                id = it.id,
                set = MysterySet.fromTag(it.mysterySet),
                sortOrder = it.sortOrder,
                scriptureRef = it.scriptureRef,
                title = it.title,
                fruit = it.fruit,
                meditation = it.meditation,
            )
        }
    }

    // ---- Preferences ----

    fun setPreference(key: String, value: String) {
        database.preferenceQueries.setPreference(key, value)
    }

    fun getPreference(key: String): String? =
        database.preferenceQueries.getPreference(key).executeAsOneOrNull()

    // ---- Content pipeline ----

    /** Loads the compiled /content bundle on first launch. See ContentLoader and content/README.md. */
    suspend fun ensureContentLoaded() = withContext(Dispatchers.Default) {
        ContentLoader.loadIfEmpty(database)
    }

    // ---- Topic hubs ----

    /**
     * Batch-resolves hub string [keys] for [language], falling back to English per key —
     * the SQL itself does the per-key COALESCE (see selectStrings in HubContent.sq), so a
     * partially-translated language degrades key-by-key rather than screen-by-screen.
     */
    suspend fun resolveHubStrings(keys: Collection<String>, language: String): Map<String, String> =
        withContext(Dispatchers.Default) {
            if (keys.isEmpty()) return@withContext emptyMap()
            database.hubContentQueries.selectStrings(lang = language, fallbackLang = "en", keys = keys)
                .executeAsList()
                .associate { it.key to it.value_ }
        }

    /** Every string whose key starts with [prefix], for [language] with English fallback per key. */
    suspend fun resolveHubStringsWithPrefix(prefix: String, language: String): Map<String, String> =
        withContext(Dispatchers.Default) {
            database.hubContentQueries.selectStringsWithPrefix(lang = language, fallbackLang = "en", prefix = prefix)
                .executeAsList()
                .associate { it.key to it.value_.orEmpty() }
        }

    suspend fun listHubs(): List<HubSummary> = withContext(Dispatchers.Default) {
        database.hubContentQueries.selectHubsOrdered().executeAsList().map {
            HubSummary(
                id = it.id,
                slug = it.slug,
                titleKey = it.title_key,
                subtitleKey = it.subtitle_key,
                icon = it.icon,
                heroAsset = it.hero_asset,
                accentColor = it.accent_color,
                sortOrder = it.sort_order.toInt(),
            )
        }
    }

    suspend fun hubDetail(hubId: String): HubDetail? = withContext(Dispatchers.Default) {
        val hub = database.hubContentQueries.selectHub(hubId).executeAsOneOrNull() ?: return@withContext null
        val sections = database.hubContentQueries.selectSections(hubId).executeAsList().map {
            HubSectionSummary(
                id = it.id,
                sortOrder = it.sort_order.toInt(),
                status = it.status,
                layout = it.layout,
                titleKey = it.title_key,
                summaryKey = it.summary_key,
                icon = it.icon,
                heroAsset = it.hero_asset,
                accentColor = it.accent_color,
                factSheetId = it.fact_sheet_id,
                stepperId = it.stepper_id,
                timelineId = it.timeline_id,
                diagramId = it.diagram_id,
                articleIds = database.hubContentQueries.selectArticlesForSection(it.id)
                    .executeAsList().map { article -> article.id },
            )
        }
        HubDetail(
            summary = HubSummary(
                id = hub.id,
                slug = hub.slug,
                titleKey = hub.title_key,
                subtitleKey = hub.subtitle_key,
                icon = hub.icon,
                heroAsset = hub.hero_asset,
                accentColor = hub.accent_color,
                sortOrder = hub.sort_order.toInt(),
            ),
            introKey = hub.intro_key,
            sections = sections,
        )
    }

    suspend fun hubArticlesForSection(sectionId: String): List<HubArticleSummary> = withContext(Dispatchers.Default) {
        database.hubContentQueries.selectArticlesForSection(sectionId).executeAsList().map {
            HubArticleSummary(
                id = it.id,
                sortOrder = it.sort_order.toInt(),
                titleKey = it.title_key,
                leadKey = it.lead_key,
                readingTimeMinutes = it.reading_time?.toInt(),
            )
        }
    }

    suspend fun hubArticle(articleId: String): HubArticleDetail? = withContext(Dispatchers.Default) {
        val row = database.hubContentQueries.selectArticle(articleId).executeAsOneOrNull() ?: return@withContext null
        HubArticleDetail(
            id = row.id,
            titleKey = row.title_key,
            leadKey = row.lead_key,
            heroAsset = row.hero_asset,
            // A block this app version doesn't recognize (schemaVersion is gated at ingestion in
            // ContentLoader, but this is the belt to that suspenders) drops the whole list rather
            // than the article — Article detail then just renders lead/related/sources, never crashes.
            blocks = runCatching { hubContentJson.decodeFromString<List<Block>>(row.blocks_json) }.getOrDefault(emptyList()),
            related = hubContentJson.decodeFromString(row.related_json),
            sources = hubContentJson.decodeFromString(row.sources_json),
        )
    }

    suspend fun hubDiagram(diagramId: String): HubDiagramDetail? = withContext(Dispatchers.Default) {
        val row = database.hubContentQueries.selectDiagram(diagramId).executeAsOneOrNull() ?: return@withContext null
        val hotspots = database.hubContentQueries.selectHotspots(diagramId).executeAsList().map {
            HubHotspotDetail(
                id = it.id,
                labelKey = it.label_key,
                blurbKey = it.blurb_key,
                order = it.tour_order?.toInt(),
                shape = hubContentJson.decodeFromString(it.shape_json),
                target = if (it.target_type != null && it.target_id != null) {
                    EntityRef(type = EntityType.valueOf(it.target_type), id = it.target_id)
                } else {
                    null
                },
            )
        }
        HubDiagramDetail(
            id = row.id,
            titleKey = row.title_key,
            captionKey = row.caption_key,
            asset = row.asset,
            aspectRatio = row.aspect_ratio.toFloat(),
            minZoom = row.min_zoom.toFloat(),
            maxZoom = row.max_zoom.toFloat(),
            hotspots = hotspots,
        )
    }

    suspend fun hubFactSheet(factSheetId: String): HubFactSheetDetail? = withContext(Dispatchers.Default) {
        database.hubContentQueries.selectFactSheet(factSheetId).executeAsOneOrNull()?.let { row ->
            HubFactSheetDetail(id = row.id, titleKey = row.title_key, facts = hubContentJson.decodeFromString(row.facts_json))
        }
    }

    suspend fun hubStepper(stepperId: String): HubStepperDetail? = withContext(Dispatchers.Default) {
        database.hubContentQueries.selectStepper(stepperId).executeAsOneOrNull()?.let { row ->
            HubStepperDetail(
                id = row.id,
                titleKey = row.title_key,
                introKey = row.intro_key,
                steps = hubContentJson.decodeFromString(row.steps_json),
            )
        }
    }

    suspend fun hubTimeline(timelineId: String): HubTimelineDetail? = withContext(Dispatchers.Default) {
        database.hubContentQueries.selectTimeline(timelineId).executeAsOneOrNull()?.let { row ->
            HubTimelineDetail(id = row.id, titleKey = row.title_key, events = hubContentJson.decodeFromString(row.events_json))
        }
    }

    private fun String.hyphenatedToTitle(): String =
        this.split("-").joinToString(" ") { it.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } }
}
