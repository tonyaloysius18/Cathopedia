package com.ynotlabs.cathopedia.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/** Opens the phone's own share sheet with an image and a line of text. */
fun interface ImageSharer {
    suspend fun share(image: ImageBitmap, text: String)
}

@Composable
expect fun rememberImageSharer(): ImageSharer
