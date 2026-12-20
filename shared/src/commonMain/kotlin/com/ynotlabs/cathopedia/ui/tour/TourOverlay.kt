package com.ynotlabs.cathopedia.ui.tour

import com.ynotlabs.cathopedia.ui.components.DarkSystemBars
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.share.ShareCard
import com.ynotlabs.cathopedia.share.ShareCardPreview
import com.ynotlabs.cathopedia.ui.components.isReduceMotionEnabled
import com.ynotlabs.cathopedia.ui.theme.DarkGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** How long a step waits for its screen to draw; after that the card is shown without a highlight. */
private const val TARGET_TIMEOUT_MS = 2_500L
/** Lets a newly opened tab finish its first layout passes before the light goes on. */
private const val SETTLE_MS = 180L
/** Below this the share picture is too small to read; the card then covers part of the screen instead. */
private val PictureCardMinHeight = 380.dp
/** The floating bottom bar's height with its margin, kept clear when scrolling to a target. */
private val BarRoom = 136.dp

/**
 * The guided tour: dims the app, lights up one feature at a time and explains it on a card.
 * It must be the last child of a full-window box, so its coordinates match the targets' own.
 *
 * [onShow] opens the step's screen at its top, [onFinish] runs after the last step or Skip.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TourOverlay(tour: TourState, language: String, onShow: suspend (TourStep) -> Unit, onFinish: () -> Unit) {
    val requested = tour.step ?: return
    DarkSystemBars()
    val t = LocalScreenText.current
    val reduceMotion = isReduceMotionEnabled()
    val density = LocalDensity.current
    val show by rememberUpdatedState(onShow)

    // The step on screen. It trails the requested one while the next screen opens and scrolls,
    // so the card never describes something that is not there yet.
    var shown by remember { mutableStateOf<TourStep?>(null) }
    val scrim = remember { Animatable(0f) }
    val light = remember { Animatable(0f) }

    LaunchedEffect(requested) {
        light.animateTo(0f, if (reduceMotion) snap() else tween(120))
        show(requested)
        if (scrim.value < 1f) scrim.animateTo(1f, if (reduceMotion) snap() else tween(250))
        withTimeoutOrNull(TARGET_TIMEOUT_MS) {
            // A target that starts below the fold has no visible bounds yet, so scroll first.
            requested.targets.firstOrNull()?.let { first ->
                snapshotFlow { tour.isPlaced(first) }.first { it }
                tour.bringIntoView(first, with(density) { BarRoom.toPx() })
            }
            snapshotFlow { tour.hasAll(requested.allTargets) }.first { it }
        }
        delay(SETTLE_MS)
        shown = requested
        light.animateTo(1f, if (reduceMotion) snap() else tween(220))
    }

    val ready = shown == requested
    val previous = { if (ready && !tour.move(-1)) onFinish() }
    // Back goes one step back, and leaves the tour from its first step.
    @Suppress("DEPRECATION")
    BackHandler(enabled = true) { previous() }

    Box(
        Modifier.fillMaxSize()
            // The app underneath must not react while it is being explained.
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Color.Black.copy(alpha = 0.74f * scrim.value))
            val step = shown ?: return@Canvas
            tour.boundsOf(step.targets)?.let { lightArea(it, light.value) }
            if (step.showTab) tour.boundsOf(TourTarget.of(step.screen))?.let { lightCircle(it, light.value) }
        }

        shown?.let { step ->
            val insets = WindowInsets.safeDrawing
            Layout(
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = light.value },
                content = {
                    TourCard(
                        step = step,
                        picture = if (step == TourStep.SHARE) tour.shareCard else null,
                        language = language,
                        counter = t["screen.tour.step"]
                            .replace("{n}", (step.ordinal + 1).toString())
                            .replace("{total}", TourStep.entries.size.toString()),
                        onNext = { if (ready && !tour.move(1)) onFinish() },
                        onBack = previous,
                        onSkip = onFinish,
                    )
                },
            ) { measurables, constraints ->
                val margin = 16.dp.roundToPx()
                val gap = 18.dp.roundToPx()
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val safeTop = insets.getTop(this) + margin
                val area = tour.boundsOf(step.targets)
                val tab = if (step.showTab) tour.boundsOf(TourTarget.of(step.screen)) else null
                val safeBottom = tab?.let { it.top.toInt() - gap } ?: (height - insets.getBottom(this) - margin)
                // The picture shrinks to the free space beside the button it belongs to, so both stay visible.
                val pictureRoom = if (step == TourStep.SHARE && tour.shareCard != null && area != null) {
                    maxOf(area.top - gap - safeTop, safeBottom - area.bottom - gap).toInt()
                        .coerceAtLeast(PictureCardMinHeight.roundToPx())
                } else Int.MAX_VALUE
                val card = measurables.first().measure(
                    Constraints(
                        maxWidth = (width - 2 * margin).coerceAtMost(440.dp.roundToPx()).coerceAtLeast(0),
                        maxHeight = (safeBottom - safeTop).coerceAtMost(pictureRoom).coerceAtLeast(0),
                    ),
                )
                val highest = (safeBottom - card.height).coerceAtLeast(safeTop)
                val y = when {
                    area == null -> (height - card.height) / 2
                    area.bottom + gap + card.height <= safeBottom -> (area.bottom + gap).toInt()
                    area.top - gap - card.height >= safeTop -> (area.top - gap).toInt() - card.height
                    // No room on either side (large text, short screen): cover as little as possible.
                    area.top - safeTop > safeBottom - area.bottom -> safeTop
                    else -> highest
                }
                layout(width, height) { card.place((width - card.width) / 2, y.coerceIn(safeTop, highest)) }
            }
        }
    }
}

private fun DrawScope.lightArea(bounds: Rect, strength: Float) {
    val area = bounds.inflate(6.dp.toPx())
    // A small pill gets fully round ends, a card keeps its own corner shape.
    val corner = CornerRadius(minOf(26.dp.toPx(), area.height / 2, area.width / 2))
    drawRoundRect(Color.Black.copy(alpha = strength), area.topLeft, area.size, corner, blendMode = BlendMode.DstOut)
    drawRoundRect(DarkGold.copy(alpha = strength), area.topLeft, area.size, corner, style = Stroke(2.dp.toPx()))
}

private fun DrawScope.lightCircle(bounds: Rect, strength: Float) {
    val radius = maxOf(bounds.width, bounds.height) / 2 + 6.dp.toPx()
    drawCircle(Color.Black.copy(alpha = strength), radius, bounds.center, blendMode = BlendMode.DstOut)
    drawCircle(DarkGold.copy(alpha = strength), radius, bounds.center, style = Stroke(2.dp.toPx()))
}

@Composable
private fun TourCard(
    step: TourStep,
    /** Shown in place of the step's text, which then only describes it to screen readers. */
    picture: ShareCard?,
    language: String,
    counter: String,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
) {
    val s = LocalStrings.current
    val t = LocalScreenText.current
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    val isFirst = step.ordinal == 0
    val isLast = step == TourStep.entries.last()
    Column(
        Modifier.widthIn(max = 440.dp).fillMaxWidth()
            .background(colors.surfaceContainerHigh, shape)
            .border(1.5.dp, colors.primary.copy(alpha = 0.7f), shape)
            // Taps on the card itself stay on the card.
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 10.dp),
    ) {
        val title = @Composable {
            Text(
                t["screen.tour.${step.key}.title"], color = colors.primary, fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp,
                // Announced as each step appears.
                modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
            )
        }
        val body = t["screen.tour.${step.key}.body"]
        if (picture != null) {
            title()
            Spacer(Modifier.height(10.dp))
            ShareCardPreview(
                picture, language,
                Modifier.weight(1f, fill = false).align(Alignment.CenterHorizontally).padding(end = 8.dp)
                    .clearAndSetSemantics { contentDescription = body },
            )
        } else {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(end = 8.dp)) {
                title()
                Spacer(Modifier.height(8.dp))
                Text(body, color = colors.onBackground, fontSize = 15.sp, lineHeight = 22.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.padding(end = 8.dp).semantics(mergeDescendants = true) { contentDescription = counter },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TourStep.entries.forEach {
                Box(
                    Modifier.size(7.dp).background(
                        if (it == step) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.35f), CircleShape,
                    ),
                )
            }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
            // The last step has nothing left to skip.
            if (!isLast) TextButton(onSkip) { Text(s.skip, color = colors.onSurfaceVariant) }
            Spacer(Modifier.weight(1f))
            if (!isFirst) TextButton(onBack) { Text(s.back, color = colors.primary) }
            Spacer(Modifier.size(6.dp))
            Button(onNext) {
                Text(
                    when {
                        isFirst -> t["screen.tour.start"]
                        isLast -> t["screen.tour.done"]
                        else -> t["screen.mass.next"]
                    },
                )
            }
        }
    }
}
