package com.ynotlabs.cathopedia.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.ui.theme.DarkGold
import com.ynotlabs.cathopedia.ui.theme.DarkRaised
import com.ynotlabs.cathopedia.ui.theme.DarkText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MESSAGE_MS = 2_500L

/** Longer, so there is time to reach for Undo. */
private const val UNDO_MS = 6_000L

/** The short messages at the bottom of the screen, as in Itinera. A newer one replaces the one showing. */
@Stable
class ToastState(private val scope: CoroutineScope) {
    /** A fresh instance per message, so the same words shown again restart the timer. */
    internal class Message(val text: String, val undo: (suspend () -> Unit)?)

    internal var current by mutableStateOf<Message?>(null)

    /** Goes up after each Undo; lists key their loading on it to show what came back. */
    var undoCount by mutableIntStateOf(0)
        private set

    /** With [undo] the message has an Undo button. It still works once the page that asked is gone. */
    fun show(text: String, undo: (suspend () -> Unit)? = null) {
        current = Message(text, undo)
    }

    internal fun undo() {
        val action = current?.undo ?: return
        current = null
        scope.launch {
            action()
            undoCount++
        }
    }
}

val LocalToast = staticCompositionLocalOf<ToastState> { error("No ToastState") }

@Composable
fun ToastHost(state: ToastState, modifier: Modifier = Modifier) {
    val t = LocalScreenText.current
    val message = state.current
    // Kept so the text stays while the toast fades out.
    var last by remember { mutableStateOf<ToastState.Message?>(null) }
    if (message != null) last = message
    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect
        delay(if (message.undo != null) UNDO_MS else MESSAGE_MS)
        state.current = null
    }

    // Swipe down to dismiss: the toast follows the finger, and springs back if let go early.
    val density = LocalDensity.current
    val dismissPx = with(density) { 40.dp.toPx() }
    val fadePx = with(density) { 90.dp.toPx() }
    val dragY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(message) { if (message != null) dragY.snapTo(0f) }

    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        val hasUndo = last?.undo != null
        // Dark in both themes and see-through; any lighter and the text would not read over a white page.
        Surface(
            modifier = Modifier.widthIn(max = 560.dp)
                .then(if (hasUndo) Modifier.fillMaxWidth() else Modifier)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .graphicsLayer {
                    translationY = dragY.value
                    alpha = 1f - (dragY.value / fadePx).coerceIn(0f, 0.7f)
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dy ->
                            change.consume()
                            scope.launch { dragY.snapTo((dragY.value + dy).coerceAtLeast(0f)) }
                        },
                        onDragEnd = {
                            if (dragY.value > dismissPx) state.current = null
                            else scope.launch { dragY.animateTo(0f, spring()) }
                        },
                        onDragCancel = { scope.launch { dragY.animateTo(0f, spring()) } },
                    )
                },
            shape = RoundedCornerShape(if (hasUndo) 18.dp else 24.dp),
            color = DarkRaised.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, DarkGold.copy(alpha = 0.75f)),
        ) {
            Row(
                Modifier.padding(start = 20.dp, end = if (hasUndo) 8.dp else 20.dp).heightIn(min = 46.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    last?.text.orEmpty(),
                    color = DarkText,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    textAlign = if (hasUndo) TextAlign.Start else TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = hasUndo).padding(vertical = 11.dp),
                )
                if (hasUndo) {
                    TextButton(onClick = state::undo) {
                        Text(t["screen.toast.undo"], color = DarkGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
