package com.ynotlabs.cathopedia.backup

import androidx.compose.runtime.Composable

/** The phone's own "save to" and "open" file screens. Only the chosen file is ever touched. */
interface BackupFilePicker {
    /** [onDone] gets true once saved, false on failure, and is not called if the reader cancels. */
    fun save(fileName: String, text: String, onDone: (Boolean) -> Unit)

    /** [onOpened] gets the file's text, or null if it cannot be read; not called on cancel. */
    fun open(onOpened: (String?) -> Unit)
}

@Composable
expect fun rememberBackupFilePicker(): BackupFilePicker
