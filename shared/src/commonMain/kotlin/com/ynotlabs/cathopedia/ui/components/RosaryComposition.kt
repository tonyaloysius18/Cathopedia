package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.rosary.BeadKind
import com.ynotlabs.cathopedia.rosary.RosaryBead
import com.ynotlabs.cathopedia.rosary.RosaryCrucifix
import com.ynotlabs.cathopedia.rosary.RosaryDesign
import com.ynotlabs.cathopedia.rosary.rosaryLayout
import com.ynotlabs.cathopedia.ui.theme.rosaryColors
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource

/** The artwork the tuned coordinates were laid out against (portrait). */
private const val ROSARY_ASPECT = 600f / 900f

/** Shared artwork for the prayer strand and overview, including the landing's exact crucifix. */
@Composable
fun beadPainter(bead: RosaryBead, design: RosaryDesign = LocalRosaryDesign.current): Painter {
    val sprite = design.spriteFor(bead)
    if (bead.kind != BeadKind.CROSS || design.crucifix != RosaryCrucifix.BLUE_ENAMEL) return painterResource(sprite)

    val image = imageResource(sprite)
    return remember(image) {
        if (image.width <= 1 || image.height <= 1) {
            // Resources can briefly supply a transparent placeholder while loading.
            BitmapPainter(image)
        } else {
            // Only display the crucifix and its top eyelet from the approved
            // 1254 × 1254 landing artwork. Scale bounds for density-aware decoding.
            BitmapPainter(
                image = image,
                srcOffset = IntOffset(image.width * 492 / 1254, image.height * 884 / 1254),
                srcSize = IntSize(image.width * 272 / 1254, image.height * 354 / 1254),
                filterQuality = FilterQuality.High,
            )
        }
    }
}

/**
 * The whole Rosary composed from the individual bead sprites (A4) — never a
 * single flat image. The cord is drawn in Compose behind the beads, following
 * the same [rosaryLayout] path. Sizes and positions are fractions of the box, so
 * this scales cleanly and the geometry is reusable (A8).
 */
@Composable
fun RosaryComposition(
    modifier: Modifier = Modifier,
    beads: List<RosaryBead> = rosaryLayout,
    selectedBeadIndex: Int? = null,
    aspectRatio: Float = ROSARY_ASPECT,
    /** Pairs of bead indices the chain joins. */
    links: List<Pair<Int, Int>> = fullRosaryLinks,
) {
    val colors = rosaryColors()
    val chain = rosaryChainLook()
    BoxWithConstraints(modifier.aspectRatio(aspectRatio)) {
        val w = maxWidth
        val h = maxHeight

        Canvas(Modifier.size(w, h)) { drawCord(beads, links, chain) }

        beads.forEach { bead ->
            val diameter = w * (bead.radius * 2f)
            val left = w * bead.x - diameter / 2
            val top = h * bead.y - diameter / 2
            val painter = beadPainter(bead)
            val beadModifier = Modifier.offset(x = left, y = top).size(diameter)
            if (bead.index == selectedBeadIndex) {
                Box(
                    Modifier.offset(x = left - 12.dp, y = top - 12.dp).size(diameter + 24.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0f to colors.candle.copy(alpha = 0.65f),
                                    0.5f to colors.candle.copy(alpha = 0.38f),
                                    1f to Color.Transparent,
                                    center = center,
                                    radius = size.minDimension / 2,
                                ),
                            )
                        },
                )
            }
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = beadModifier,
            )
        }
    }
}

/** The pendant up to the medal, round the five decades, and back to the medal. */
private val fullRosaryLinks: List<Pair<Int, Int>> = (0 until 61).map { it to it + 1 } + (61 to 6)

private fun DrawScope.drawCord(beads: List<RosaryBead>, links: List<Pair<Int, Int>>, chain: ChainLook) {
    if (beads.isEmpty()) return
    fun point(index: Int): Offset? = beads.firstOrNull { it.index == index }?.let {
        Offset(it.x * size.width, it.y * size.height)
    }

    fun link(from: Int, to: Int) {
        val start = point(from) ?: return
        val end = point(to) ?: return
        // Finer in the small pictures.
        drawRosaryChain(start, end, chain, (size.width * 0.03f).toDp().coerceIn(1.8.dp, 5.5.dp))
    }
    links.forEach { (from, to) -> link(from, to) }
}
