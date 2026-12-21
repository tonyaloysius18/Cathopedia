package com.ynotlabs.cathopedia.groups

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberClipboardReader(): () -> String? = remember { { UIPasteboard.generalPasteboard.string } }
