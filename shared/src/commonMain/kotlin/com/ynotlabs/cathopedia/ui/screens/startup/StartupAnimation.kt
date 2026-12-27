package com.ynotlabs.cathopedia.ui.screens.startup

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.ui.components.isReduceMotionEnabled
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** How long the startup animation runs, in seconds. */
private const val DURATION = 5.6f

/** With reduced motion the finished logo fades in and is held this long instead. */
private const val STILL_DURATION = 1.8f

/** When every piece is in place: the still picture is drawn from here. */
private const val SETTLED = 5f

/** When the first picture, the book, appears. */
private const val FIRST_PICTURE = 0.75f

// The pictures' shapes, height over width, known before they are loaded.
private const val LOGO_SHAPE = 914f / 1000f
private const val WORDMARK_SHAPE = 560f / 1920f

private val Gold = Color(0xFFFFD98A)
private val WarmWhite = Color(0xFFFFF6DC)
private val DeepGreen = Color(0xFF0B3A2A)

/** The logo cut into pieces (tools/build_startup_art.py), all on the same frame, and the lettering. */
private class StartupArt(
    val ring: ImageBitmap,
    val mary: ImageBitmap,
    val dome: ImageBitmap,
    val host: ImageBitmap,
    val chalice: ImageBitmap,
    val book: ImageBitmap,
    val logo: ImageBitmap,
    val wordmark: ImageBitmap,
)

@OptIn(ExperimentalResourceApi::class)
private suspend fun loadStartupArt(): StartupArt = withContext(Dispatchers.Default) {
    suspend fun piece(name: String) = Res.readBytes("files/startup/$name.webp").decodeToImageBitmap()
    StartupArt(
        ring = piece("ring"),
        mary = piece("mary"),
        dome = piece("dome"),
        host = piece("host"),
        chalice = piece("chalice"),
        book = piece("book"),
        logo = piece("logo"),
        wordmark = piece("wordmark"),
    )
}

/**
 * The startup animation, drawn by the app itself. It used to be a video, and on iOS a video player
 * takes over the phone's audio even when the video is silent, which stopped the user's music.
 *
 * A cross of light appears, the book opens, the chalice rises from it and the Host from the
 * chalice; Our Lady and St Peter's come in from the sides, the gold ring closes around them, and
 * the name lights up outwards from its cross.
 */
@Composable
internal fun StartupAnimation(modifier: Modifier = Modifier, onFinished: () -> Unit) {
    val finished = rememberUpdatedState(onFinished)
    val reduceMotion = isReduceMotionEnabled()
    var art by remember { mutableStateOf<StartupArt?>(null) }
    var time by remember { mutableFloatStateOf(0f) }

    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            art = loadStartupArt()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Never keep anyone out of the app for an animation.
            failed = true
        }
    }

    LaunchedEffect(Unit) {
        val end = if (reduceMotion) STILL_DURATION else DURATION
        // The opening cross is only light, so it starts at once and waits, if it must, for the pictures.
        val needsArt = if (reduceMotion) 0f else FIRST_PICTURE
        var last = withFrameNanos { it }
        while (time < end && !failed) {
            withFrameNanos { now ->
                // The content loads at the same time: a slow frame holds the animation, never skips it.
                val next = time + ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                time = if (art == null) min(next, needsArt) else next
                last = now
            }
        }
        finished.value()
    }

    val sparks = remember { Sparks() }
    Canvas(modifier.semantics { contentDescription = "Cathopedia, A Catholic Encyclopedia" }) {
        if (reduceMotion) {
            drawScene(art, sparks, SETTLED, fade = ramp(time, 0f, 0.5f))
        } else {
            drawScene(art, sparks, time, fade = 1f)
        }
    }
}

/** 0 before [from], 1 after [to], straight in between. */
private fun ramp(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)

/** Like [ramp], arriving gently. */
private fun easeOut(t: Float, from: Float, to: Float): Float = 1f - (1f - ramp(t, from, to)).pow(3)

private fun smooth(t: Float, from: Float, to: Float): Float = ramp(t, from, to).let { it * it * (3f - 2f * it) }

/** Up to 1 at [peak], then back to 0 at [to]. */
private fun pulse(t: Float, from: Float, peak: Float, to: Float): Float =
    if (t < peak) smooth(t, from, peak) else 1f - smooth(t, peak, to)

/** The emblem's place on the screen; pieces are given in the logo's own 1000-wide coordinates. */
private class Emblem(val left: Float, val top: Float, val width: Float, val height: Float) {
    val unit = width / 1000f
    fun at(x: Float, y: Float) = Offset(left + x * unit, top + y * unit)
}

private val HostCentre = Offset(500f, 298f)
private val RingCentre = Offset(500f, 452f)
private const val RING_RADIUS = 393f
private const val CHALICE_RIM = 399f

private fun DrawScope.drawScene(art: StartupArt?, sparks: Sparks, t: Float, fade: Float) {
    // Emblem and lettering together, centred, whatever the screen's shape.
    val textWidth = min(size.width * 0.889f, size.height * 0.5f)
    val textHeight = textWidth * WORDMARK_SHAPE
    val logoWidth = min(size.width * 0.82f, size.height * 0.46f)
    val logoHeight = logoWidth * LOGO_SHAPE
    val gap = logoHeight * 0.03f
    val top = (size.height - logoHeight - gap - textHeight) / 2f
    val e = Emblem((size.width - logoWidth) / 2f, top, logoWidth, logoHeight)
    val host = e.at(HostCentre.x, HostCentre.y)

    // A little green light behind the emblem, gone at the edges so the launch colour carries on.
    glow(DeepGreen, e.at(500f, 440f), size.maxDimension * 0.42f, 0.75f * ramp(t, 0f, 1.6f) * fade, BlendMode.SrcOver)

    // The whole emblem settles back slightly as it comes together.
    val zoom = 1.09f - 0.09f * smooth(t, 0.6f, 4f)
    withTransform({ scale(zoom, zoom, e.at(500f, 452f)) }) {
        lightRays(host, e.unit * 900f, t, smooth(t, 1.7f, 2.5f) * (1f - 0.55f * smooth(t, 3.6f, 4.8f)) * fade)
        crossOfLight(e, t, fade)
        if (art != null) drawEmblem(art, e, t, fade)
        ringOfLight(e, t)
        sparks.run { draw(e, t, fade) }
    }

    if (art != null) drawWordmark(art.wordmark, Offset((size.width - textWidth) / 2f, top + logoHeight + gap), Size(textWidth, textHeight), t, fade)
}

private fun DrawScope.drawEmblem(art: StartupArt, e: Emblem, t: Float, fade: Float) {
    val whole = smooth(t, 3.45f, 3.85f)
    if (whole < 1f) {
        // The Host rises out of the chalice, so it is never seen below the rim.
        val rise = smooth(t, 1.45f, 2.2f)
        if (rise > 0f) {
            clipRect(bottom = e.at(0f, CHALICE_RIM + 1f).y) {
                piece(art.host, e, alpha = ramp(t, 1.45f, 1.6f), dy = 235f * (1f - rise))
            }
        }

        // Our Lady from the left and St Peter's from the right.
        val mary = easeOut(t, 2.05f, 3.05f)
        piece(art.mary, e, alpha = smooth(t, 2.05f, 2.75f), dx = -70f * (1f - mary))
        val dome = easeOut(t, 2.25f, 3.25f)
        piece(art.dome, e, alpha = smooth(t, 2.25f, 2.95f), dx = 70f * (1f - dome))

        // The book opens from its spine, then the chalice rises from it.
        val open = easeOut(t, FIRST_PICTURE, 1.45f)
        if (open > 0f) {
            withTransform({ scale(0.06f + 0.94f * open, 0.8f + 0.2f * open, e.at(500f, 780f)) }) {
                piece(art.book, e, alpha = ramp(t, FIRST_PICTURE, 1f))
            }
        }
        val chalice = easeOut(t, 1f, 1.7f)
        piece(art.chalice, e, alpha = smooth(t, 1f, 1.45f), dy = 90f * (1f - chalice))

        ringSweep(art.ring, e, t)
    }
    // The pieces are soft at their cuts: the real logo takes over once they are all home.
    piece(art.logo, e, alpha = whole * fade)

    // Light on the Host as it comes up, and a last quiet glow.
    val light = pulse(t, 1.6f, 2.2f, 3.3f) * 0.85f + pulse(t, 3.2f, 3.5f, 4.3f) * 0.35f
    glow(Gold, e.at(HostCentre.x, HostCentre.y), 420f * e.unit, light * 0.6f * fade)
    // Light out of the opening book.
    glow(Gold, e.at(500f, 690f), 360f * e.unit, pulse(t, 0.7f, 1.2f, 2.1f) * 0.55f * fade)
}

private fun DrawScope.piece(image: ImageBitmap, e: Emblem, alpha: Float, dx: Float = 0f, dy: Float = 0f) {
    if (alpha <= 0f) return
    drawImage(
        image = image,
        dstOffset = IntOffset((e.left + dx * e.unit).roundToInt(), (e.top + dy * e.unit).roundToInt()),
        dstSize = IntSize(e.width.roundToInt(), e.height.roundToInt()),
        alpha = alpha.coerceIn(0f, 1f),
        filterQuality = FilterQuality.Medium,
    )
}

/** How far round each side the ring has come, in degrees from the bottom. */
private fun ringAngle(t: Float): Float = 180f * smooth(t, 2.55f, 3.45f)

/** The gold ring and laurels, uncovered from the bottom up both sides at once. */
private fun DrawScope.ringSweep(ring: ImageBitmap, e: Emblem, t: Float) {
    val angle = ringAngle(t)
    if (angle <= 0f) return
    if (angle >= 179.5f) return piece(ring, e, 1f)
    val c = e.at(RingCentre.x, RingCentre.y)
    val r = 800f * e.unit
    val wedge = Path().apply {
        moveTo(c.x, c.y)
        arcTo(Rect(c, r), startAngleDegrees = 90f - angle, sweepAngleDegrees = angle * 2f, forceMoveTo = false)
        close()
    }
    clipPath(wedge) { piece(ring, e, 1f) }
}

/** The two points of light that draw the ring, with their tails, and the flare where they meet. */
private fun DrawScope.ringOfLight(e: Emblem, t: Float) {
    val angle = ringAngle(t)
    val strength = smooth(t, 2.5f, 2.7f) * (1f - smooth(t, 3.4f, 3.65f))
    val c = e.at(RingCentre.x, RingCentre.y)
    val r = RING_RADIUS * e.unit
    if (strength > 0f) {
        for (side in intArrayOf(-1, 1)) {
            val segments = 14
            for (i in 0 until segments) {
                val tail = (angle - i * 3.2f)
                if (tail <= 0f) break
                val k = 1f - i / segments.toFloat()
                drawArc(
                    color = WarmWhite.copy(alpha = strength * k * k * 0.8f),
                    startAngle = 90f - side * tail,
                    sweepAngle = side * 3.4f,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2, r * 2),
                    style = Stroke(width = (3f + 9f * k) * e.unit),
                    blendMode = BlendMode.Plus,
                )
            }
            val head = ringPoint(e, angle, side, RING_RADIUS)
            glow(Gold, head, 95f * e.unit, strength * 0.9f)
            glow(WarmWhite, head, 34f * e.unit, strength)
        }
    }
    val meet = pulse(t, 3.25f, 3.48f, 4.1f)
    if (meet > 0f) star(e.at(500f, 58f), 190f * e.unit * (0.5f + 0.5f * meet), meet)
}

private fun ringPoint(e: Emblem, angle: Float, side: Int, radius: Float): Offset {
    val a = angle * PI.toFloat() / 180f
    return e.at(RingCentre.x + side * radius * sin(a), RingCentre.y + radius * cos(a))
}

/** The opening cross: a line of light grows, its arms open, and it gathers into the Host. */
private fun DrawScope.crossOfLight(e: Emblem, t: Float, fade: Float) {
    val alpha = smooth(t, 0.05f, 0.45f) * (1f - smooth(t, 1.75f, 2.2f)) * fade
    if (alpha <= 0f) return
    val centre = e.at(HostCentre.x, HostCentre.y - 30f)
    val shrink = 1f - 0.65f * smooth(t, 1.45f, 2.15f)
    val up = 190f * easeOut(t, 0.1f, 0.8f) * shrink * e.unit
    val down = 330f * easeOut(t, 0.1f, 0.95f) * shrink * e.unit
    val arm = 150f * easeOut(t, 0.45f, 1.05f) * shrink * e.unit
    glow(Gold, centre, 330f * e.unit, alpha * 0.5f)
    beam(Offset(centre.x, centre.y - up), Offset(centre.x, centre.y + down), centre, e.unit, alpha)
    beam(Offset(centre.x - arm, centre.y), Offset(centre.x + arm, centre.y), centre, e.unit, alpha)
    glow(WarmWhite, centre, 60f * e.unit, alpha * 0.45f)
}

/**
 * One bar of the cross. Its light falls off smoothly to both sides, so no edge shows at any screen
 * density, and fades towards both ends.
 */
private fun DrawScope.beam(from: Offset, to: Offset, centre: Offset, unit: Float, alpha: Float) {
    val length = (to - from).getDistance()
    if (length < 1f) return
    val upright = from.x == to.x
    val half = BEAM_HALF_WIDTH * unit
    val area = if (upright) Rect(centre.x - half, from.y, centre.x + half, to.y) else Rect(from.x, centre.y - half, to.x, centre.y + half)
    // The mask below reaches past the light, or the outline of the bar would show as a hairline.
    val layer = area.inflate(3f)
    drawIntoCanvas { it.saveLayer(layer, Paint().apply { blendMode = BlendMode.Plus }) }
    // Along the bar, outwards from the crossing: warm white, golden near the end, then nothing.
    val middle = (centre - from).getDistance() / length
    val along = Array(BeamFade.size * 2) { i ->
        val (out, color) = if (i < BeamFade.size) BeamFade[BeamFade.lastIndex - i] else BeamFade[i - BeamFade.size]
        val at = if (i < BeamFade.size) middle * (1f - out) else middle + (1f - middle) * out
        at to color.copy(alpha = color.alpha * alpha)
    }
    drawRect(Brush.linearGradient(*along, start = from, end = to), area.topLeft, area.size)
    // Across it: a bright core melting into a soft halo.
    drawRect(
        if (upright) {
            Brush.horizontalGradient(*BeamProfile, startX = area.left, endX = area.right)
        } else {
            Brush.verticalGradient(*BeamProfile, startY = area.top, endY = area.bottom)
        },
        layer.topLeft,
        layer.size,
        blendMode = BlendMode.DstIn,
    )
    drawIntoCanvas { it.restore() }
}

/** The light of a bar from the crossing (0) to its end (1). */
private val BeamFade = listOf(
    0f to WarmWhite,
    0.6f to WarmWhite.copy(alpha = 0.97f),
    0.82f to Gold.copy(alpha = 0.8f),
    0.93f to Gold.copy(alpha = 0.3f),
    1f to Gold.copy(alpha = 0f),
)

/** Half the width of a bar with its halo, in the logo's 1000-wide coordinates. */
private const val BEAM_HALF_WIDTH = 30f

/** How much light a bar has across its width: a narrow core on a wide, faint halo. */
private val BeamProfile: Array<Pair<Float, Color>> = Array(41) { i ->
    val x = (i / 20f - 1f) * BEAM_HALF_WIDTH
    val core = exp(-(x / 6f).pow(4))
    val halo = 0.24f * exp(-(x / 13f).pow(2))
    i / 40f to Color.Black.copy(alpha = if (i == 0 || i == 40) 0f else (core * 0.95f + halo * (1f - core)).coerceIn(0f, 1f))
}

/** Long soft rays turning slowly behind the emblem. */
private fun DrawScope.lightRays(centre: Offset, reach: Float, t: Float, alpha: Float) {
    if (alpha <= 0f) return
    val brush = Brush.radialGradient(
        0f to Gold.copy(alpha = 0.16f * alpha),
        0.35f to Gold.copy(alpha = 0.07f * alpha),
        0.7f to Gold.copy(alpha = 0.018f * alpha),
        1f to Gold.copy(alpha = 0f),
        center = centre,
        radius = reach,
    )
    // Each ray is laid down three times, narrower each time, so its sides are soft.
    for (layer in floatArrayOf(1f, 0.66f, 0.33f)) {
        val path = Path()
        for (i in 0 until 18) {
            val half = (if (i % 2 == 0) 5.4f else 3f) * layer * PI.toFloat() / 180f
            val a = (i * 20f + t * 5f) * PI.toFloat() / 180f
            path.moveTo(centre.x, centre.y)
            path.lineTo(centre.x + reach * cos(a - half), centre.y + reach * sin(a - half))
            path.lineTo(centre.x + reach * cos(a + half), centre.y + reach * sin(a + half))
            path.close()
        }
        drawPath(path, brush, blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.glow(color: Color, centre: Offset, radius: Float, alpha: Float, blend: BlendMode = BlendMode.Plus) {
    if (alpha <= 0.003f || radius <= 0f) return
    val a = alpha.coerceAtMost(1f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to color.copy(alpha = a),
            0.2f to color.copy(alpha = a * 0.6f),
            0.4f to color.copy(alpha = a * 0.26f),
            0.6f to color.copy(alpha = a * 0.09f),
            0.8f to color.copy(alpha = a * 0.02f),
            1f to color.copy(alpha = 0f),
            center = centre,
            radius = radius,
        ),
        radius = radius,
        center = centre,
        blendMode = blend,
    )
}

/** A four-pointed glint. */
private fun DrawScope.star(centre: Offset, reach: Float, alpha: Float) {
    glow(Gold, centre, reach, alpha * 0.7f)
    for (turn in floatArrayOf(0f, 90f)) {
        rotate(turn, centre) {
            val half = reach * 0.035f
            val path = Path().apply {
                moveTo(centre.x - reach, centre.y)
                lineTo(centre.x, centre.y - half)
                lineTo(centre.x + reach, centre.y)
                lineTo(centre.x, centre.y + half)
                close()
            }
            drawPath(path, WarmWhite.copy(alpha = alpha.coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        }
    }
}

// Rows of wordmark.webp: the name, the line with its diamond, and the tagline.
private const val WORDMARK_WIDTH = 1920f
private const val NAME_BOTTOM = 312
private const val LINE_BOTTOM = 380
private const val NAME_CROSS = 534f

private fun DrawScope.drawWordmark(image: ImageBitmap, at: Offset, area: Size, t: Float, fade: Float) {
    if (t < 3.3f) return
    val k = area.width / WORDMARK_WIDTH
    val bounds = Rect(at, area).inflate(40f * k)

    fun row(top: Int, bottom: Int, alpha: Float, dy: Float = 0f) {
        if (alpha <= 0f) return
        drawImage(
            image = image,
            srcOffset = IntOffset(0, top),
            srcSize = IntSize(image.width, bottom - top),
            dstOffset = IntOffset(at.x.roundToInt(), (at.y + (top + dy) * k).roundToInt()),
            dstSize = IntSize(area.width.roundToInt(), ((bottom - top) * k).roundToInt()),
            alpha = alpha,
            filterQuality = FilterQuality.Medium,
        )
    }

    /** Keeps what was drawn in [content] only within [reach] of [centre], with a soft edge. */
    fun uncovered(centre: Float, reach: Float, softness: Float, content: () -> Unit) {
        drawIntoCanvas { it.saveLayer(bounds, Paint()) }
        content()
        val solid = (reach / (reach + softness)).coerceIn(0f, 1f)
        drawRect(
            brush = Brush.horizontalGradient(
                0f to Color.Transparent,
                (1f - solid) / 2f to Color.Black,
                1f - (1f - solid) / 2f to Color.Black,
                1f to Color.Transparent,
                startX = at.x + (centre - reach - softness) * k,
                endX = at.x + (centre + reach + softness) * k,
            ),
            topLeft = bounds.topLeft,
            size = bounds.size,
            blendMode = BlendMode.DstIn,
        )
        drawIntoCanvas { it.restore() }
    }

    drawIntoCanvas { it.saveLayer(bounds, Paint().apply { alpha = fade }) }
    val name = smooth(t, 3.35f, 4.2f)
    if (name > 0f) {
        if (name < 1f) uncovered(NAME_CROSS, 1420f * name, 220f) { row(0, NAME_BOTTOM, 1f) } else row(0, NAME_BOTTOM, 1f)
    }
    val line = smooth(t, 3.85f, 4.4f)
    if (line > 0f) {
        if (line < 1f) uncovered(972f, 500f * line, 60f) { row(NAME_BOTTOM, LINE_BOTTOM, 1f) } else row(NAME_BOTTOM, LINE_BOTTOM, 1f)
    }
    row(LINE_BOTTOM, image.height, smooth(t, 4f, 4.55f), dy = 26f * (1f - easeOut(t, 4f, 4.6f)))

    // One sweep of light across the gold.
    val sweep = ramp(t, 4.35f, SETTLED)
    if (sweep > 0f && sweep < 1f) {
        val x = at.x + (-200f + 2320f * sweep) * k
        drawRect(
            brush = Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to WarmWhite.copy(alpha = 0.85f),
                1f to Color.Transparent,
                start = Offset(x - 130f * k, at.y),
                end = Offset(x + 130f * k, at.y + 70f * k),
            ),
            topLeft = bounds.topLeft,
            size = bounds.size,
            blendMode = BlendMode.SrcAtop,
        )
    }
    drawIntoCanvas { it.restore() }

    // The cross in the name catches the light first.
    val glint = pulse(t, 3.3f, 3.55f, 4.2f)
    if (glint > 0f) star(Offset(at.x + NAME_CROSS * k, at.y + 118f * k), 260f * k, glint * 0.9f)
}

/** Gold dust: some drifts through the whole scene, some is thrown off by the Host and by the ring. */
private class Sparks {
    private class Mote(val x: Float, val y: Float, val drift: Float, val rise: Float, val size: Float, val phase: Float)
    private class Spark(val born: Float, val angle: Float, val speed: Float, val size: Float, val life: Float, val side: Int)

    private val random = Random(33)
    private fun between(a: Float, b: Float) = a + (b - a) * random.nextFloat()

    private val motes = List(46) {
        Mote(between(-150f, 1150f), between(-500f, 1500f), between(-14f, 14f), between(10f, 34f), between(1.6f, 4f), between(0f, 6.28f))
    }
    private val fromHost = List(54) {
        Spark(between(1.85f, 2.25f), between(0f, 6.28f), between(130f, 480f), between(2f, 5f), between(0.8f, 1.6f), 0)
    }
    private val fromRing = List(90) {
        Spark(between(2.6f, 3.45f), between(0f, 6.28f), between(15f, 110f), between(2f, 5f), between(0.5f, 1.2f), if (it % 2 == 0) -1 else 1)
    }

    fun DrawScope.draw(e: Emblem, t: Float, fade: Float) {
        val shown = smooth(t, 0.3f, 1.8f) * fade
        for (m in motes) {
            val twinkle = 0.45f + 0.55f * sin(t * 2.1f + m.phase)
            dot(e.at(m.x + m.drift * t, m.y - m.rise * t), m.size * e.unit, shown * twinkle.coerceAtLeast(0f) * 0.55f)
        }
        for (s in fromHost) {
            val age = (t - s.born) / s.life
            if (age <= 0f || age >= 1f) continue
            val far = 100f + s.speed * (1f - (1f - age) * (1f - age))
            val p = e.at(HostCentre.x + far * cos(s.angle), HostCentre.y + far * sin(s.angle) + 60f * age * age)
            dot(p, s.size * e.unit, (1f - age) * ramp(age, 0f, 0.1f) * fade)
        }
        for (s in fromRing) {
            val age = (t - s.born) / s.life
            if (age <= 0f || age >= 1f) continue
            val start = ringPoint(e, ringAngle(s.born), s.side, RING_RADIUS)
            val far = s.speed * (1f - (1f - age) * (1f - age)) * e.unit
            dot(start + Offset(far * cos(s.angle), far * sin(s.angle) + 50f * age * age * e.unit), s.size * e.unit, (1f - age) * fade)
        }
    }

    private fun DrawScope.dot(at: Offset, radius: Float, alpha: Float) {
        if (alpha <= 0.02f) return
        drawCircle(Gold.copy(alpha = alpha * 0.22f), radius * 2.6f, at, blendMode = BlendMode.Plus)
        drawCircle(WarmWhite.copy(alpha = alpha), radius * 0.8f, at, blendMode = BlendMode.Plus)
    }
}
