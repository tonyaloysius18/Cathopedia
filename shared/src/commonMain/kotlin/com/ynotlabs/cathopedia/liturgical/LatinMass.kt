package com.ynotlabs.cathopedia.liturgical

import com.ynotlabs.cathopedia.resources.Res
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One line of Latin; [who] is "priest", "people", "all" or "deacon". */
@Serializable
data class LatinLine(val who: String, val text: String) {
    /** Lines the congregation says, shown in bold. */
    val isPeople: Boolean get() = who == "people" || who == "all"
}

@Serializable
private data class LatinFile(val parts: Map<String, List<LatinLine>>)

/**
 * The Latin texts older than the 1970 Missal (public domain) that are still said at Mass. The
 * prayers written for the present Missal are the Holy See's copyright and are not included.
 */
object LatinMass {
    private val json = Json { ignoreUnknownKeys = true }
    private var cached: Map<String, List<LatinLine>>? = null

    suspend fun parts(): Map<String, List<LatinLine>> = cached ?: runCatching {
        json.decodeFromString<LatinFile>(Res.readBytes("files/content/ordo/latin.json").decodeToString()).parts
    }.getOrDefault(emptyMap()).also { cached = it }
}
