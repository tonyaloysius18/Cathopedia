package com.ynotlabs.cathopedia.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController

@Composable
actual fun rememberPlanSharer(): PlanSharer = remember {
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    object : PlanSharer {
        override fun text(text: String) = open(text)

        override fun file(content: String) {
            val file = NSURL.fileURLWithPath(NSTemporaryDirectory() + PLAN_FILE_NAME)
            val written = NSString.create(string = content).writeToURL(file, atomically = true, encoding = NSUTF8StringEncoding, error = null)
            if (written) open(file)
        }

        private fun open(item: Any) {
            topViewController()?.presentViewController(UIActivityViewController(listOf(item), null), animated = true, completion = null)
        }
    }
}
