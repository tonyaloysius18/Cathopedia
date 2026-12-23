package com.ynotlabs.cathopedia.ui.screens.vestments

import android.annotation.SuppressLint
import android.view.ViewParent
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal actual fun FigureSurface(html: String, background: Color, modifier: Modifier) {
    // The viewer's dialog has its own window, so its clock and battery icons are set here.
    val view = LocalView.current
    SideEffect {
        val window = generateSequence<ViewParent>(view.parent) { it.parent }
            .filterIsInstance<DialogWindowProvider>().firstOrNull()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = background.luminance() > 0.5f
            isAppearanceLightNavigationBars = background.luminance() > 0.5f
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(background.toArgb())
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.javaScriptEnabled = true
                // Stream the document locally, including models larger than the data URL limit.
                val viewerUrl = "https://appassets.androidplatform.net/vestments"
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest,
                    ): WebResourceResponse = if (request.url.toString() == viewerUrl) {
                        WebResourceResponse("text/html", "UTF-8", html.byteInputStream())
                    } else {
                        WebResourceResponse("text/plain", "UTF-8", null)
                    }
                }
                loadUrl(viewerUrl)
            }
        },
        onReset = null,
        onRelease = { it.destroy() },
    )
}
