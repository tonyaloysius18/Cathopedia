package com.ynotlabs.cathopedia.backup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ynotlabs.cathopedia.share.topViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfURL
import platform.Foundation.writeToURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.darwin.NSObject

@Composable
actual fun rememberBackupFilePicker(): BackupFilePicker = remember { IosBackupFilePicker() }

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class IosBackupFilePicker : BackupFilePicker {
    // UIKit keeps only a weak reference to a picker's delegate.
    private var delegate: PickerDelegate? = null

    override fun save(fileName: String, text: String, onDone: (Boolean) -> Unit) {
        val file = NSURL.fileURLWithPath(NSTemporaryDirectory() + fileName)
        val written = NSString.create(string = text).writeToURL(file, atomically = true, encoding = NSUTF8StringEncoding, error = null)
        if (!written) return onDone(false)
        present(UIDocumentPickerViewController(forExportingURLs = listOf(file), asCopy = true)) { url ->
            NSFileManager.defaultManager.removeItemAtURL(file, null)
            if (url != null) onDone(true)
        }
    }

    override fun open(onOpened: (String?) -> Unit) {
        present(UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeJSON), asCopy = true)) { url ->
            if (url != null) onOpened(NSString.stringWithContentsOfURL(url, NSUTF8StringEncoding, null))
        }
    }

    private fun present(picker: UIDocumentPickerViewController, onPicked: (NSURL?) -> Unit) {
        val handler = PickerDelegate(onPicked)
        delegate = handler
        picker.delegate = handler
        topViewController()?.presentViewController(picker, animated = true, completion = null)
    }
}

private class PickerDelegate(private val onPicked: (NSURL?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) =
        onPicked(didPickDocumentsAtURLs.firstOrNull() as? NSURL)

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = onPicked(null)
}
