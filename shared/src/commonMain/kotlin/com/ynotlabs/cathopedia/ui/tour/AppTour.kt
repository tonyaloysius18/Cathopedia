package com.ynotlabs.cathopedia.ui.tour

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.ynotlabs.cathopedia.share.ShareCard
import com.ynotlabs.cathopedia.ui.navigation.Tab

/** Something on screen the tour can point at. The screen that draws it marks it with [tourTarget]. */
enum class TourTarget {
    READINGS, SHARE_BUTTON, SEASON, MASS_FINDER, SEARCH_BUTTON, EXPLORE_HUB, BIBLE_SEARCH, BIBLE_PLANS, ROSARY, SETTINGS_PREFERENCES,
    TAB_HOME, TAB_EXPLORE, TAB_BIBLE, TAB_PRAYERS, TAB_SETTINGS;

    companion object {
        fun of(tab: Tab): TourTarget = when (tab) {
            Tab.HOME -> TAB_HOME
            Tab.EXPLORE -> TAB_EXPLORE
            Tab.BIBLE -> TAB_BIBLE
            Tab.PRAYERS -> TAB_PRAYERS
            Tab.SETTINGS -> TAB_SETTINGS
        }
    }
}

/**
 * One page of the tour, shown on [screen]. [targets] are lit together as a single area; an empty
 * list shows the card alone. [showTab] also lights the screen's own button in the bottom bar.
 * The text is `screen.tour.<key>.title` and `.body`.
 */
enum class TourStep(
    val key: String,
    val screen: Tab,
    val targets: List<TourTarget> = emptyList(),
    val showTab: Boolean = false,
) {
    WELCOME("welcome", Tab.HOME),
    READINGS("readings", Tab.HOME, listOf(TourTarget.READINGS)),
    SHARE("share", Tab.HOME, listOf(TourTarget.SHARE_BUTTON)),
    SEASON("season", Tab.HOME, listOf(TourTarget.SEASON)),
    MASS_FINDER("massfinder", Tab.HOME, listOf(TourTarget.MASS_FINDER)),
    SEARCH("search", Tab.HOME, listOf(TourTarget.SEARCH_BUTTON)),
    EXPLORE("explore", Tab.EXPLORE, listOf(TourTarget.EXPLORE_HUB), showTab = true),
    BIBLE("bible", Tab.BIBLE, listOf(TourTarget.BIBLE_SEARCH, TourTarget.BIBLE_PLANS), showTab = true),
    PRAYERS("prayers", Tab.PRAYERS, listOf(TourTarget.ROSARY), showTab = true),
    SETTINGS("settings", Tab.SETTINGS, listOf(TourTarget.SETTINGS_PREFERENCES), showTab = true),
    ;

    /** Everything that must be on screen before the step can be shown. */
    val allTargets: List<TourTarget> get() = if (showTab) targets + TourTarget.of(screen) else targets
}

/** Whether the tour is running, which step it is on, and where the things it points at are. */
@Stable
class TourState {
    /** The step asked for, or null when the tour is closed. */
    var step by mutableStateOf<TourStep?>(null)
        private set
    val isActive: Boolean get() = step != null

    /** Today's share picture, supplied by Home; the share step shows it in place of its text. */
    var shareCard by mutableStateOf<ShareCard?>(null)

    private class Placed(val coordinates: LayoutCoordinates, val requester: BringIntoViewRequester)

    private val placed = mutableStateMapOf<TourTarget, Placed>()
    /** Bumped on every layout, because the coordinates object itself stays the same as it moves. */
    private var layoutVersion by mutableIntStateOf(0)

    fun start() { step = TourStep.entries.first() }
    fun close() { step = null }

    /** Moves by [by] steps; false when that would leave the tour. */
    fun move(by: Int): Boolean {
        val next = TourStep.entries.getOrNull((step ?: return false).ordinal + by) ?: return false
        step = next
        return true
    }

    /** Composed and laid out, though perhaps still scrolled out of sight. */
    fun isPlaced(target: TourTarget): Boolean = placed[target]?.coordinates?.isAttached == true

    fun hasAll(targets: List<TourTarget>): Boolean = targets.all { boundsOf(it) != null }

    fun boundsOf(target: TourTarget): Rect? {
        layoutVersion
        return placed[target]?.coordinates?.takeIf { it.isAttached }?.boundsInRoot()?.takeUnless { it.isEmpty }
    }

    /** One area around every target that is on screen. */
    fun boundsOf(targets: List<TourTarget>): Rect? = targets.mapNotNull(::boundsOf).reduceOrNull { a, b ->
        Rect(minOf(a.left, b.left), minOf(a.top, b.top), maxOf(a.right, b.right), maxOf(a.bottom, b.bottom))
    }

    /** Scrolls [target] into view, with [roomBelow] px under it so the bottom bar does not cover it. */
    suspend fun bringIntoView(target: TourTarget, roomBelow: Float) {
        val item = placed[target]?.takeIf { it.coordinates.isAttached } ?: return
        val size = item.coordinates.size
        item.requester.bringIntoView(Rect(0f, 0f, size.width.toFloat(), size.height + roomBelow))
    }

    internal fun place(target: TourTarget, coordinates: LayoutCoordinates, requester: BringIntoViewRequester) {
        val known = placed[target]
        if (known?.coordinates !== coordinates || known.requester !== requester) placed[target] = Placed(coordinates, requester)
        layoutVersion++
    }

    internal fun remove(target: TourTarget, requester: BringIntoViewRequester) {
        if (placed[target]?.requester === requester) placed.remove(target)
    }
}

val LocalTourState = staticCompositionLocalOf<TourState?> { null }

/** Marks this element as [target] for the tour. Costs nothing while the tour is closed. */
@Composable
fun Modifier.tourTarget(target: TourTarget): Modifier {
    val tour = LocalTourState.current?.takeIf { it.isActive } ?: return this
    val requester = remember { BringIntoViewRequester() }
    DisposableEffect(tour, target) { onDispose { tour.remove(target, requester) } }
    return this.bringIntoViewRequester(requester).onGloballyPositioned { tour.place(target, it, requester) }
}
