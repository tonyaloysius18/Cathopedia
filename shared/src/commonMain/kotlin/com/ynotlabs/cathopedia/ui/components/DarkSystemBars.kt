package com.ynotlabs.cathopedia.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.ynotlabs.cathopedia.ui.theme.AlwaysDarkPages

/**
 * While composed, draws light status- and navigation-bar icons, for a screen
 * that is always dark (the startup, the Rosary praying screen) even in the
 * light theme. [com.ynotlabs.cathopedia.ui.theme.CathopediaTheme] sets the bars.
 */
@Composable
fun DarkSystemBars() {
    DisposableEffect(Unit) {
        AlwaysDarkPages.shown++
        onDispose { AlwaysDarkPages.shown-- }
    }
}
