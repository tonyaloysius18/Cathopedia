package com.ynotlabs.cathopedia.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Far above any real backup; stops a wrongly picked video from being read into memory. */
private const val MAX_BYTES = 20 * 1024 * 1024

private class Pending {
    var text = ""
    var onSaved: (Boolean) -> Unit = {}
    var onOpened: (String?) -> Unit = {}
}

@Composable
actual fun rememberBackupFilePicker(): BackupFilePicker {
    val resolver = LocalContext.current.contentResolver
    val pending = remember { Pending() }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            pending.onSaved(
                runCatching {
                    // "wt" truncates, so saving over an older, longer backup leaves no tail behind.
                    resolver.openOutputStream(uri, "wt")!!.use { it.write(pending.text.encodeToByteArray()) }
                }.isSuccess,
            )
        }
        pending.text = ""
    }
    // Some file apps label .json files as plain or unknown data, so any type can be picked.
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pending.onOpened(
                runCatching {
                    resolver.openInputStream(uri)!!.use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            out.write(buffer, 0, n)
                            check(out.size() <= MAX_BYTES)
                        }
                        out.toByteArray().decodeToString()
                    }
                }.getOrNull(),
            )
        }
    }
    return remember(saver, opener) {
        object : BackupFilePicker {
            override fun save(fileName: String, text: String, onDone: (Boolean) -> Unit) {
                pending.text = text
                pending.onSaved = onDone
                runCatching { saver.launch(fileName) }.onFailure { onDone(false) }
            }

            override fun open(onOpened: (String?) -> Unit) {
                pending.onOpened = onOpened
                runCatching { opener.launch(arrayOf("*/*")) }.onFailure { onOpened(null) }
            }
        }
    }
}
