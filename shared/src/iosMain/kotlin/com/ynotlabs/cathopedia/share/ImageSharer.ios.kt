package com.ynotlabs.cathopedia.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

private const val APP_STORE_LINK = "https://apps.apple.com/app/id6847387856"

@Composable
actual fun rememberImageSharer(): ImageSharer = remember {
    ImageSharer { image, text ->
        val data = withContext(Dispatchers.Default) { image.pngData() } ?: return@ImageSharer
        val picture = UIImage(data = data)
        val sheet = UIActivityViewController(listOf(picture, "$text\n$APP_STORE_LINK"), null)
        topViewController()?.presentViewController(sheet, animated = true, completion = null)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ImageBitmap.pngData(): NSData? {
    val bytes = Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: return null
    return bytes.usePinned { NSData.dataWithBytes(it.addressOf(0), bytes.size.toULong()) }
}

/** The controller on top, so the sheet opens over a dialog as well as over a page. */
internal fun topViewController(): UIViewController? {
    val windows = UIApplication.sharedApplication.connectedScenes.filterIsInstance<UIWindowScene>()
        .flatMap { it.windows.filterIsInstance<UIWindow>() }
    var top = (windows.firstOrNull { it.isKeyWindow() } ?: windows.firstOrNull())?.rootViewController
    while (true) top = top?.presentedViewController ?: return top
}
