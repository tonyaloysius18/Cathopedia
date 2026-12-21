package com.ynotlabs.cathopedia.groups

import androidx.compose.runtime.Composable

/**
 * Reads the text on the clipboard when called (on a tap). Compose's own clipboard reader
 * returns nothing on iOS, so each platform reads its pasteboard itself.
 */
@Composable
expect fun rememberClipboardReader(): () -> String?
