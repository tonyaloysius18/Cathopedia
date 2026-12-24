package com.ynotlabs.cathopedia.liturgical

import com.ynotlabs.cathopedia.resources.Res
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A short outline for the preacher: one main thought, three points from the day's readings and a
 * closing question. Like [LiturgyNote], screens show it only in development builds until [approved].
 */
@Serializable
data class HomilyIdea(
    val status: String,
    val idea: String,
    val points: List<String>,
    val question: String,
) {
    val approved: Boolean get() = status == "approved"
}

@Serializable
private data class HomilyIdeasFile(val ideas: Map<String, HomilyIdea>)

object HomilyIdeas {
    private val json = Json { ignoreUnknownKeys = true }
    private var cached: Map<String, HomilyIdea>? = null

    /** Keyed like the notes: the Sunday cycle first, then one outline for every year ("all"). */
    suspend fun ideaFor(day: OrdoDay, celebrationKey: String): HomilyIdea? {
        val ideas = cached ?: runCatching {
            json.decodeFromString<HomilyIdeasFile>(
                Res.readBytes("files/content/ordo/homily_ideas.en.json").decodeToString(),
            ).ideas
        }.getOrDefault(emptyMap()).also { cached = it }
        return ideas["${celebrationKey}_${day.sundayCycle}"] ?: ideas["${celebrationKey}_all"]
    }
}
