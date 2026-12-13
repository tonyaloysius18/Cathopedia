package com.ynotlabs.cathopedia.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.ynotlabs.cathopedia.liturgical.LiturgicalColor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Tints the app's green base (the "sanctuary" background, surfaces and bar) into the colour of the
 * day's Mass, matching the chasubles drawn in the app: a deep shade of the vestment's own fabric. Gold, text and artwork are untouched:
 * only greens (hue 80–190°) move, so semantic colours are never shifted by accident.
 *
 * [color] is snapshot state, so every colour read through [shift] (in composition, layout or
 * drawing) updates by itself when the day changes.
 */
object LiturgicalTint {
    var color by mutableStateOf(LiturgicalColor.GREEN)

    private class Target(val hue: Float, val saturation: Float, val value: Float)

    // Hues sampled from the fabric of the app's own chasuble artwork (drawable/*_chausable):
    // green #084C12, violet #520658, rose #E15661, red #A2060B, white #E0D8D0, gold #D18D1D.
    // Saturation and value lift the dark base towards each fabric while keeping it dark enough
    // for the gold text.
    private fun target(c: LiturgicalColor): Target = when (c) {
        LiturgicalColor.GREEN -> Target(hue = 129f, saturation = 1.3f, value = 1.0f)
        LiturgicalColor.VIOLET -> Target(hue = 296f, saturation = 1.4f, value = 1.15f)
        LiturgicalColor.ROSE -> Target(hue = 350f, saturation = 0.72f, value = 2.1f)
        LiturgicalColor.RED -> Target(hue = 358f, saturation = 1.45f, value = 1.15f)
        LiturgicalColor.WHITE -> Target(hue = 30f, saturation = 0.12f, value = 1.35f)
        LiturgicalColor.GOLD -> Target(hue = 37f, saturation = 1.3f, value = 1.2f)
    }

    fun shift(c: Color): Color {
        val t = target(color)
        val r = c.red; val g = c.green; val b = c.blue
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val d = mx - mn
        if (d < 1e-4f || mx <= 0f) return c
        val hue = when (mx) {
            r -> 60f * (((g - b) / d) % 6f)
            g -> 60f * ((b - r) / d + 2f)
            else -> 60f * ((r - g) / d + 4f)
        }.let { if (it < 0f) it + 360f else it }
        val sat = d / mx
        if (hue !in 80f..190f || sat < 0.08f) return c
        val s = (sat * t.saturation).coerceIn(0f, 1f)
        var v = (mx * t.value).coerceIn(0f, 1f)
        var out = hsv(t.hue, s, v, c.alpha)
        // Keep text legible: every text colour was tuned against the green surfaces, so a tinted
        // surface may be at most [MAX_CONTRAST_LOSS] lighter (in contrast terms) than the green it
        // replaces. Without this the rose lift turned raised cards bright pink and the muted grey
        // text on them fell to ~1.2:1.
        val limit = (luminance(c) + 0.05f) * MAX_CONTRAST_LOSS - 0.05f
        var i = 0
        while (luminance(out) > limit && i < 40) {
            v *= 0.97f
            out = hsv(t.hue, s, v, c.alpha)
            i++
        }
        return out
    }

    private const val MAX_CONTRAST_LOSS = 1.15f

    private fun channel(x: Float): Float =
        if (x <= 0.04045f) x / 12.92f else ((x + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()

    private fun luminance(c: Color): Float =
        0.2126f * channel(c.red) + 0.7152f * channel(c.green) + 0.0722f * channel(c.blue)

    private fun hsv(h: Float, s: Float, v: Float, alpha: Float): Color {
        val c = v * s
        val x = c * (1 - abs((h / 60f) % 2f - 1))
        val m = v - c
        val (r, g, b) = when ((h / 60f).toInt() % 6) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(r + m, g + m, b + m, alpha)
    }
}

/**
 * Light theme: the parchment keeps its warmth but takes a faint wash of the day's chasuble fabric,
 * so the whole page reads green, violet, rose… rather than only the borders.
 */
fun Color.liturgicalWash(amount: Float = 0.07f): Color {
    val fabric = when (LiturgicalTint.color) {
        LiturgicalColor.GREEN -> Color(0xFF084C12)
        LiturgicalColor.VIOLET -> Color(0xFF520658)
        LiturgicalColor.ROSE -> Color(0xFFE15661)
        LiturgicalColor.RED -> Color(0xFFA2060B)
        LiturgicalColor.WHITE -> Color(0xFFE0D8D0)
        LiturgicalColor.GOLD -> Color(0xFFD18D1D)
    }
    return Color(
        red + (fabric.red - red) * amount,
        green + (fabric.green - green) * amount,
        blue + (fabric.blue - blue) * amount,
        alpha,
    )
}

/** This colour in the day's liturgical tint (unchanged unless it is one of the app's greens). */
fun Color.liturgical(): Color = LiturgicalTint.shift(this)
