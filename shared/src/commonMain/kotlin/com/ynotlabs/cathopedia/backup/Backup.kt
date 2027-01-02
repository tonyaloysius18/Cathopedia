package com.ynotlabs.cathopedia.backup

import com.ynotlabs.cathopedia.db.CathopediaDatabase
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.PilgrimagePlans
import com.ynotlabs.cathopedia.prayer.NovenaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.time.Clock

@Serializable
private data class BackupFile(
    val app: String = "",
    val format: Int = 0,
    val savedAt: Long = 0,
    val preferences: Map<String, String> = emptyMap(),
    val bookmarks: List<BackupBookmark> = emptyList(),
    val favouritePrayers: List<String> = emptyList(),
    val rosaries: List<BackupRosary> = emptyList(),
    val intentions: List<BackupIntention> = emptyList(),
    val pilgrimages: List<Pilgrimage> = emptyList(),
)

@Serializable
private data class BackupBookmark(
    val type: String, val id: String, val name: String, val summary: String, val note: String? = null, val createdAt: Long,
)

@Serializable
private data class BackupRosary(
    val id: String, val mysterySet: String, val startedAt: Long, val completedAt: Long,
    val step: Long, val decades: Long, val seconds: Long,
)

@Serializable
private data class BackupIntention(
    val id: String, val body: String, val createdAt: Long, val timesPrayed: Long,
    val lastPrayedOn: String? = null, val answeredAt: Long? = null,
)

/**
 * Writes what the reader has put into the app to a file they keep, and reads it back on another
 * phone. Content, downloads and the phone's own state (permissions, caches) stay out of it. An
 * examination of conscience is never stored, so it can never be in here.
 */
class Backup(private val database: CathopediaDatabase) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun export(now: Long = Clock.System.now().toEpochMilliseconds()): String = withContext(Dispatchers.Default) {
        json.encodeToString(
            BackupFile(
                app = APP,
                format = FORMAT,
                savedAt = now,
                preferences = database.preferenceQueries.selectAllPreferences().executeAsList()
                    .filter { isPersonal(it.key) }.associate { it.key to it.value_ },
                bookmarks = database.bookmarkQueries.selectAllBookmarks().executeAsList()
                    .map { BackupBookmark(it.entityType, it.entityId, it.name, it.summary, it.note, it.createdAt) },
                favouritePrayers = database.prayerUserStateQueries.selectFavoritePrayerIds().executeAsList(),
                rosaries = database.rosarySessionQueries.selectCompletedSessions().executeAsList().map {
                    BackupRosary(
                        it.id, it.mystery_set, it.started_at, it.completed_at ?: it.started_at,
                        it.current_step_index, it.decades_completed, it.duration_seconds,
                    )
                },
                intentions = database.intentionQueries.selectAllIntentions().executeAsList()
                    .map { BackupIntention(it.id, it.body, it.createdAt, it.timesPrayed, it.lastPrayedOn, it.answeredAt) },
                pilgrimages = database.pilgrimageQueries.selectAllPilgrimages().executeAsList().mapNotNull { PilgrimagePlans.decode(it.plan) },
            ),
        )
    }

    /** Adds [text]'s contents to this phone. False, with nothing changed, if it is not a backup. */
    suspend fun restore(text: String): Boolean = withContext(Dispatchers.Default) {
        val file = runCatching { json.decodeFromString<BackupFile>(text) }.getOrNull()
        if (file == null || file.app != APP || file.format !in 1..FORMAT) return@withContext false
        runCatching {
            database.transaction {
                file.preferences.filterKeys(::isPersonal).forEach { (key, value) ->
                    val here = database.preferenceQueries.getPreference(key).executeAsOneOrNull()
                    database.preferenceQueries.setPreference(key, merged(key, here, value))
                }
                file.bookmarks.forEach {
                    if (database.bookmarkQueries.selectBookmark(it.type, it.id).executeAsOneOrNull() == null) {
                        database.bookmarkQueries.insertBookmark(it.type, it.id, it.name, it.summary, it.note, it.createdAt)
                    }
                }
                // A prayer the app no longer has simply matches no row.
                file.favouritePrayers.forEach { database.prayerUserStateQueries.setPrayerFavorite(1L, it) }
                // An intention already here is kept as it is.
                file.intentions.forEach {
                    database.intentionQueries.insertIntention(it.id, it.body, it.createdAt, it.timesPrayed, it.lastPrayedOn, it.answeredAt)
                }
                file.pilgrimages.forEach {
                    database.pilgrimageQueries.restorePilgrimage(it.id, it.start.toString(), PilgrimagePlans.encode(it))
                }
                file.rosaries.forEach {
                    database.rosarySessionQueries.restoreSession(
                        it.id, it.mysterySet, it.startedAt, it.completedAt, it.step, it.decades, it.seconds,
                    )
                }
            }
        }.isSuccess
    }

    private companion object {
        const val APP = "cathopedia"
        /** 2 added saved articles, intentions and pilgrimages, which older versions of the app cannot read. */
        const val FORMAT = 2

        val KEYS = setOf(
            "language", "theme_mode", "prayer_font_scale", "rosary_organic_shape", "rosary_design", "rosary_own_design",
            "rosary_languages", "ordo_profile",
            "mass_text_scale", "mass_view", "user_profile", "novena_reminder", "intentions_reminder", "pilgrimage_reminder",
            "readings_reminder", "morning_reminder", "angelus_reminder", "rosary_reminder", "evening_reminder", "great_days_reminder",
        )
        val PREFIXES = listOf("bible_", "quiz_best_", NovenaStore.KEY_PREFIX)

        fun isPersonal(key: String) = key in KEYS || PREFIXES.any(key::startsWith)

        /** Lists and progress are joined with what is here; everything else takes the file's value. */
        fun merged(key: String, here: String?, file: String): String = when {
            here.isNullOrEmpty() -> file
            key == "bible_bookmarks" || key == "bible_read" ->
                (here.split('\n') + file.split('\n')).filter(String::isNotBlank).distinct().joinToString("\n")
            key.startsWith("bible_plan_") -> (here.split(',') + file.split(',')).filter(String::isNotBlank).distinct().joinToString(",")
            key.startsWith(NovenaStore.KEY_PREFIX) -> NovenaStore.merged(here, file)
            key.startsWith("quiz_best_") -> maxOf(here.toIntOrNull() ?: 0, file.toIntOrNull() ?: 0).toString()
            else -> file
        }
    }
}
