package com.ynotlabs.cathopedia.ui.screens.startup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.ui.components.DarkSystemBars
import org.jetbrains.compose.resources.ExperimentalResourceApi

private val CathopediaSplashGreen = Color(0xFF061A13)

/**
 * Plays the Cathopedia startup animation while the bundled content/database
 * initializes in parallel.
 *
 * Navigation continues only after BOTH:
 * 1. repository.ensureContentLoaded() has finished, and
 * 2. startup_cathopedia.mp4 has finished playing.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun SplashScreen(
    isFirstRun: Boolean,
    repository: CathopediaRepository,
    playIntro: Boolean = true,
    onReady: (Boolean) -> Unit,
) {
    // The splash art is dark green in both themes.
    DarkSystemBars()
    var contentReady by remember { mutableStateOf(false) }
    // Without the intro (a quick return to the app), only the content load is waited for.
    var videoFinished by remember { mutableStateOf(!playIntro) }
    var navigationTriggered by remember { mutableStateOf(false) }
    val videoUri = Res.getUri("files/startup_cathopedia.mp4")

    // Load/prepare Cathopedia data while the video is playing.
    LaunchedEffect(repository) {
        repository.ensureContentLoaded()
        contentReady = true
    }

    // Continue only when initialization AND the startup animation are complete.
    LaunchedEffect(contentReady, videoFinished) {
        if (contentReady && videoFinished && !navigationTriggered) {
            navigationTriggered = true
            onReady(isFirstRun)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CathopediaSplashGreen),
    ) {
        if (playIntro) {
            PlatformStartupVideo(
                uri = videoUri,
                modifier = Modifier.fillMaxSize(),
                onFinished = {
                    videoFinished = true
                },
            )
        }
    }
}

/**
 * Platform implementation of the startup video.
 *
 * Android implementation:
 * androidMain/.../ui/screens/PlatformStartupVideo.android.kt
 */
@Composable
expect fun PlatformStartupVideo(
    uri: String,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit,
)

/**
 * Whether the startup animation should play. It plays on the first run and when the app is opened
 * after being away for a while; it is skipped when the app comes back soon after being left
 * (Android recreates the screen after Back, iOS may reclaim a backgrounded app's memory), which
 * otherwise replays the same animation every time someone glances at another app.
 */
object StartupIntro {
    /** Away for less than this, the app opens straight on Home. */
    private const val SKIP_IF_AWAY_LESS_THAN_MS = 30 * 60 * 1000L

    /** True once the intro has been seen in this process; survives the UI being recreated. */
    var shownThisProcess = false

    fun shouldPlay(isFirstRun: Boolean, lastBackgroundedAt: Long?, now: Long): Boolean = when {
        isFirstRun -> true
        shownThisProcess -> false
        lastBackgroundedAt == null -> true
        else -> now - lastBackgroundedAt >= SKIP_IF_AWAY_LESS_THAN_MS
    }
}
