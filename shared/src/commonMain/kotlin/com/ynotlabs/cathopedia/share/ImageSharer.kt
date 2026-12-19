package com.ynotlabs.cathopedia.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/** Opens the phone's own share sheet with the picture alone: no caption or link travels with it. */
fun interface ImageSharer {
    suspend fun share(image: ImageBitmap)
}

@Composable
expect fun rememberImageSharer(): ImageSharer
