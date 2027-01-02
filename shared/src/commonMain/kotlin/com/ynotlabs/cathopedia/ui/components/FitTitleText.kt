package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp

/** Sizes to try, best first: a little smaller on two lines before a third or fourth line. */
private val TitleSteps = listOf(
    37 to 2, 35 to 2, 33 to 2, 31 to 2,
    31 to 3, 29 to 3, 27 to 3,
    26 to 4, 24 to 4, 22 to 4,
)

/**
 * The large title over a detail page's picture. It uses the first of [TitleSteps] that shows the
 * whole name without breaking a word, so long names ("Eucharistic Miracle of Bagno di Romagna")
 * are not cut off. Not for rows sized with IntrinsicSize: it reads its width with BoxWithConstraints.
 */
@Composable
fun FitTitleText(text: String, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val base = LocalTextStyle.current
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val (style, lines) = remember(text, width, base, measurer) {
            val options = TitleSteps.map { (size, lines) -> base.merge(titleStyle(size)) to lines }
            options.firstOrNull { (style, lines) ->
                val widestWord = text.split(' ').maxOf { measurer.measure(it, style, softWrap = false).size.width }
                widestWord <= width &&
                    measurer.measure(text, style, constraints = Constraints(maxWidth = width)).lineCount <= lines
            } ?: options.last()
        }
        Text(text, color = color, style = style, maxLines = lines, overflow = TextOverflow.Ellipsis)
    }
}

private fun titleStyle(size: Int) = TextStyle(
    fontFamily = FontFamily.Serif,
    fontSize = size.sp,
    lineHeight = (size + 3).sp,
    fontWeight = FontWeight.SemiBold,
)
