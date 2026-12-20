package com.ynotlabs.cathopedia.ui.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

@Composable
internal actual fun ThemedSystemBars(themeMode: ThemeMode, isDark: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    // MainActivity's first call follows the phone's theme; this one replaces it with the app's.
    DisposableEffect(activity, isDark) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark }
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        onDispose { }
    }
}
