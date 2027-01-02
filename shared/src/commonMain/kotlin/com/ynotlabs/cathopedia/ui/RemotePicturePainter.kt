package com.ynotlabs.cathopedia.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.ynotlabs.cathopedia.data.RemotePictures
import kotlin.math.roundToInt

/** What a downloaded picture is doing: [painter] is set once it can be shown. */
class RemotePicture(private val image: ImageBitmap?, val failed: Boolean) {
    val painter: Painter? = image?.let(::BitmapPainter)

    /**
     * The middle of the picture, cut to the shape of its bundled small version ([aspectRatio], width over
     * height). Drawn over the small one it shows exactly the same view, so nothing moves when it arrives.
     */
    @Composable
    fun framedLike(aspectRatio: Float): Painter? = remember(this, aspectRatio) {
        image?.let {
            val frame = centredFrame(it.width, it.height, aspectRatio)
            BitmapPainter(it, IntOffset((it.width - frame.width) / 2, (it.height - frame.height) / 2), frame)
        }
    }
}

/** The largest size of shape [aspectRatio] that fits inside [width] x [height]. */
internal fun centredFrame(width: Int, height: Int, aspectRatio: Float): IntSize = when {
    aspectRatio.isNaN() || aspectRatio <= 0f -> IntSize(width, height)
    width > height * aspectRatio -> IntSize((height * aspectRatio).roundToInt().coerceIn(1, width), height)
    else -> IntSize(width, (width / aspectRatio).roundToInt().coerceIn(1, height))
}

/** Loads the picture called [name] from the phone, or downloads it the first time. */
@Composable
fun rememberRemotePicture(name: String): RemotePicture = key(name) {
    val picture by produceState(RemotePicture(RemotePictures.recent(name), failed = false)) {
        if (value.painter == null) {
            val image = RemotePictures.load(name)
            value = RemotePicture(image, failed = image == null)
        }
    }
    picture
}
