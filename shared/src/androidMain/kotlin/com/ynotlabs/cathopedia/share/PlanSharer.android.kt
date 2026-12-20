package com.ynotlabs.cathopedia.share

import android.content.ClipData
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
actual fun rememberPlanSharer(): PlanSharer {
    val context = LocalContext.current
    return remember(context) {
        object : PlanSharer {
            override fun text(text: String) {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                context.startActivity(Intent.createChooser(send, null))
            }

            override fun file(content: String) {
                // One file, overwritten each time, in the cache folder the FileProvider exposes.
                val file = File(context.cacheDir, "share").apply { mkdirs() }.resolve(PLAN_FILE_NAME)
                file.writeText(content)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.share", file)
                val send = Intent(Intent.ACTION_SEND)
                    .setType("application/json")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                send.clipData = ClipData.newRawUri(null, uri)
                context.startActivity(Intent.createChooser(send, null))
            }
        }
    }
}
