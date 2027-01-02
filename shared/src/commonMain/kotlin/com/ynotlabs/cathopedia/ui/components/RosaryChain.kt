package com.ynotlabs.cathopedia.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.ceil

/** The chain between two beads, shared by the strand and full Rosary. A photographed strip is [thickness] high. */
internal fun DrawScope.drawRosaryChain(start: Offset, end: Offset, look: ChainLook, thickness: Dp = 5.5.dp) {
    if (look.strip == null) drawLinks(start, end, look.color) else drawStrip(start, end, look.strip, thickness.toPx())
}

/** Lays the strip along the line, repeated where the line is longer. */
private fun DrawScope.drawStrip(start: Offset, end: Offset, strip: ImageBitmap, thickness: Float) {
    val delta = end - start
    val length = delta.getDistance()
    // Resources can briefly supply a tiny placeholder while loading.
    if (length < 1f || strip.height <= 1) return
    val scale = thickness / strip.height
    rotate(atan2(delta.y, delta.x) * 180f / kotlin.math.PI.toFloat(), start) {
        translate(start.x, start.y - thickness / 2) {
            scale(scale, scale, pivot = Offset.Zero) {
                var x = 0
                val total = ceil(length / scale).toInt()
                while (x < total) {
                    val width = minOf(strip.width, total - x)
                    drawImage(
                        strip,
                        srcSize = IntSize(width, strip.height),
                        dstOffset = IntOffset(x, 0),
                        filterQuality = FilterQuality.Medium,
                    )
                    x += width
                }
            }
        }
    }
}

/** Alternating face-on and edge-on metal links. */
private fun DrawScope.drawLinks(start: Offset, end: Offset, metal: Color) {
    val delta = end - start
    val length = delta.getDistance()
    if (length < 1f) return
    val count = ceil(length / 4.dp.toPx()).toInt().coerceAtLeast(1)
    val angle = (atan2(delta.y, delta.x) * 180f / kotlin.math.PI.toFloat()) - 90f
    repeat(count) { index ->
        val center = start + delta * ((index + 0.5f) / count)
        val width = if (index % 2 == 0) 3.6.dp.toPx() else 1.7.dp.toPx()
        val height = length / count + 1.5.dp.toPx()
        rotate(angle, center) {
            val corner = center - Offset(width / 2, height / 2)
            drawOval(metal.copy(alpha = 0.9f), corner, Size(width, height), style = Stroke(0.85.dp.toPx()))
            drawOval(
                Color.White.copy(alpha = 0.65f),
                corner + Offset(-0.25.dp.toPx(), -0.25.dp.toPx()),
                Size(width, height),
                style = Stroke(0.3.dp.toPx()),
            )
        }
    }
}
