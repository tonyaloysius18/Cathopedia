package com.ynotlabs.cathopedia.ui.screens.holymass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.liturgical.HomilyIdea
import com.ynotlabs.cathopedia.liturgical.LatinLine
import com.ynotlabs.cathopedia.i18n.LocalScreenText

/** Whether the reader has turned on the Latin texts. */
internal val LocalShowLatin = staticCompositionLocalOf { false }

/** The Latin of one part of the Mass, in its own box beneath the text. */
@Composable
internal fun LatinBlock(lines: List<LatinLine>, scale: Float) {
    if (!LocalShowLatin.current || lines.isEmpty()) return
    val t = LocalScreenText.current
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(14.dp))
            .background(colors.surfaceContainerLow).padding(14.dp),
    ) {
        Text(t["screen.mass.latin"].uppercase(), color = colors.primary, fontSize = (11 * scale).sp,
            letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
        lines.forEachIndexed { i, line ->
            // Two answers in a row (as at the Gospel) share one speaker label.
            if (i == 0 || lines[i - 1].who != line.who) {
                Text(t["screen.mass.latin.${line.who}"], color = colors.onSurfaceVariant,
                    fontSize = (12 * scale).sp, modifier = Modifier.padding(top = 8.dp))
            }
            Text(
                line.text, color = colors.onSurface, fontFamily = FontFamily.Serif,
                fontWeight = if (line.isPeople) FontWeight.Bold else FontWeight.Normal,
                fontSize = (17 * scale).sp, lineHeight = (25 * scale).sp,
            )
        }
    }
}

/** An outline for the preacher: the main thought, numbered points and a question. */
@Composable
internal fun HomilyIdeaBlock(idea: HomilyIdea, scale: Float, showTitle: Boolean) {
    val t = LocalScreenText.current
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        if (!idea.approved) DraftBanner(t["screen.mass.draft_note"])
        if (showTitle) {
            Text(t["screen.mass.homily_ideas"].uppercase(), color = colors.primary, fontSize = (11 * scale).sp,
                letterSpacing = 1.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
        }
        Text(idea.idea, color = colors.onSurface, fontFamily = FontFamily.Serif,
            fontSize = (21 * scale).sp, lineHeight = (28 * scale).sp, modifier = Modifier.padding(top = 6.dp))
        idea.points.forEachIndexed { i, point ->
            Row(Modifier.padding(top = 12.dp)) {
                Text("${i + 1}.", color = colors.primary, fontWeight = FontWeight.Bold,
                    fontSize = (17 * scale).sp, lineHeight = (26 * scale).sp, modifier = Modifier.padding(end = 10.dp))
                Text(point, color = colors.onSurface, fontSize = (17 * scale).sp, lineHeight = (26 * scale).sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(t["screen.mass.homily_question"], color = colors.primary, fontSize = (13 * scale).sp, fontWeight = FontWeight.SemiBold)
        Text(idea.question, color = colors.onSurface, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic,
            fontSize = (18 * scale).sp, lineHeight = (27 * scale).sp, modifier = Modifier.padding(top = 2.dp))
    }
}
