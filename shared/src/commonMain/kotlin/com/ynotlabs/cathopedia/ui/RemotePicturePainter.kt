package com.ynotlabs.cathopedia.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.ynotlabs.cathopedia.data.RemotePictures

/** What a downloaded picture is doing: [painter] is set once it can be shown. */
class RemotePicture(val painter: Painter?, val failed: Boolean)

/** Loads the picture called [name] from the phone, or downloads it the first time. */
@Composable
fun rememberRemotePicture(name: String): RemotePicture = key(name) {
    val picture by produceState(RemotePicture(RemotePictures.recent(name)?.let(::BitmapPainter), failed = false)) {
        if (value.painter == null) {
            val image = RemotePictures.load(name)
            value = RemotePicture(image?.let(::BitmapPainter), failed = image == null)
        }
    }
    picture
}
