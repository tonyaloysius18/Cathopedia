package com.ynotlabs.cathopedia.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Keeps the clock and battery readable when the app's theme differs from the phone's: light
 * icons on the dark theme, dark icons on the light one.
 */
@Composable
internal expect fun ThemedSystemBars(themeMode: ThemeMode, isDark: Boolean)

/** How many pages that are dark in both themes are on screen; see DarkSystemBars. */
internal object AlwaysDarkPages {
    var shown by mutableIntStateOf(0)
}
