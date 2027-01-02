package com.ynotlabs.cathopedia.data

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

/**
 * The large portraits and the miracle photographs. They are kept out of the app to make it a
 * smaller download: each one is fetched from remote/pictures/ on `main` the first time it is shown,
 * then read from the phone. Nothing here may be the only way to see something: show the bundled
 * small version, or say the picture needs internet, when this returns null.
 */
object RemotePictures {
    private const val FOLDER = "remote/pictures/"

    /** Cache folder (not backed up, and the system may clear it); set by the platform at launch. */
    var directory: String? = null

    /**
     * Pictures redrawn since they were first published. Their saved copy has another name, so a phone
     * that kept the old picture downloads the new one. Raise the number when one changes again.
     */
    private val EDITIONS = mapOf(
        "miracle_full_alatri" to 2,
        "miracle_full_bagno_di_romagna" to 2,
        "miracle_full_bettbrunn" to 2,
        "miracle_full_cimballa" to 2,
        "miracle_full_daroca" to 2,
        "miracle_full_florence" to 2,
    )

    private fun cacheName(name: String): String = EDITIONS[name]?.let { "$name-$it.webp" } ?: "$name.webp"

    // The last few decoded pictures, so going back to a page does not flash the small version first.
    private const val KEEP = 8
    private val recent = LinkedHashMap<String, ImageBitmap>()

    /** The picture if it was shown a moment ago. Call on the main thread, like [load]. */
    fun recent(name: String): ImageBitmap? = recent[name]

    /** The picture called [name], or null when it was never downloaded and there is no internet. */
    suspend fun load(name: String): ImageBitmap? {
        recent[name]?.let { return it }
        val image = withContext(Dispatchers.IO) {
            val bytes = RemoteCache.fileBytes("$FOLDER$name.webp", directory, cacheName(name)) ?: return@withContext null
            try {
                bytes.decodeToImageBitmap()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Not a picture (a login page on public Wi-Fi, for instance): forget it, so it is fetched again.
                RemoteCache.delete(directory, cacheName(name))
                null
            }
        } ?: return null
        recent[name] = image
        while (recent.size > KEEP) recent.remove(recent.keys.first())
        return image
    }
}
