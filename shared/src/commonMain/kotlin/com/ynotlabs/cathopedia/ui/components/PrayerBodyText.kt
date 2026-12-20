package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ynotlabs.cathopedia.speech.prayerParagraphs
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.ui.theme.CathopediaTypography

/**
 * Renders prayer_text.body_md per content/README.md's markdown convention:
 * blank lines separate stanzas, and a `> ` prefix marks a versicle/response
 * line, rendered in italics. `**bold**` and `*italic*` are the only marks
 * inside a line. Not a general markdown engine.
 */
@Composable
fun PrayerBodyText(
    bodyMd: String,
    color: Color,
    fontScale: Float = 1f,
    modifier: Modifier = Modifier,
    /** The paragraph being read aloud, drawn in [highlightColor]; null when nothing is. */
    highlightedParagraph: Int? = null,
    highlightColor: Color = color,
) {
    val paragraphs = remember(bodyMd) { prayerParagraphs(bodyMd) }
    val bodySize = (CathopediaTypography.bodyLarge.fontSize.value * fontScale).sp
    val lineHeight = (CathopediaTypography.bodyLarge.lineHeight.value * fontScale).sp

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        paragraphs.forEachIndexed { index, paragraph ->
            val lines = paragraph.lines()
            val isVersicle = lines.all { it.isBlank() || it.trimStart().startsWith(">") }
            val text = lines.joinToString("\n") { it.trimStart().removePrefix(">").trim() }
            val highlighted = index == highlightedParagraph
            val baseColor = if (isVersicle) color.copy(alpha = 0.82f) else color

            Text(
                text = remember(text) { inlineMarks(text) },
                fontSize = bodySize,
                lineHeight = lineHeight,
                fontStyle = if (isVersicle) FontStyle.Italic else FontStyle.Normal,
                color = if (highlighted) highlightColor else baseColor,
                fontWeight = if (highlighted) FontWeight.SemiBold else null,
                textAlign = if (isVersicle) TextAlign.Center else TextAlign.Start,
            )
        }
    }
}

private val INLINE_MARK = Regex("""\*\*(.+?)\*\*|\*(.+?)\*""")

internal fun inlineMarks(text: String): AnnotatedString = buildAnnotatedString {
    var at = 0
    INLINE_MARK.findAll(text).forEach { mark ->
        append(text.substring(at, mark.range.first))
        val bold = mark.groupValues[1]
        if (bold.isNotEmpty()) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
        } else {
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(mark.groupValues[2]) }
        }
        at = mark.range.last + 1
    }
    append(text.substring(at))
}
