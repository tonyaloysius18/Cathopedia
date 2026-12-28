package com.ynotlabs.cathopedia.share

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import com.ynotlabs.cathopedia.i18n.AppLanguage
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.stringsFor
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.cathopedia_app_logo_transparent
import com.ynotlabs.cathopedia.resources.daily_readings_card_bg
import com.ynotlabs.cathopedia.resources.share_card_manuscript
import com.ynotlabs.cathopedia.resources.share_card_border_baroque
import com.ynotlabs.cathopedia.resources.share_card_border_byzantine
import com.ynotlabs.cathopedia.resources.share_card_border_celtic
import com.ynotlabs.cathopedia.resources.share_card_border_gothic
import com.ynotlabs.cathopedia.ui.theme.DarkGold
import com.ynotlabs.cathopedia.ui.theme.DarkText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

/** What goes on a card made to be shared as a picture. */
sealed interface ShareCard {
    data class Page(val kind: String, val name: String, val detail: String?, val summary: String, val image: DrawableResource) : ShareCard

    /** [credit] names the Bible; the card shows it only when [creditRequired]. */
    data class Verse(
        val text: String,
        val citation: String,
        val credit: String,
        val dayTitle: String,
        /** The day's saint, shown in a gold medallion in the top-right corner. */
        val saintImage: DrawableResource? = null,
        val saintName: String? = null,
        /** The day the verse belongs to, as epoch days: picks that day's border. */
        val day: Long = 0,
    ) : ShareCard {
        /** Public-domain Bibles need no credit; a licensed one (the Tamil, CC BY-SA) must carry it. */
        val creditRequired: Boolean get() = "©" in credit || "CC BY" in credit
    }
}

// 4:5 is the tallest picture Instagram shows uncropped, and it fills a WhatsApp chat nicely.
private const val CARD_WIDTH = 1080
private const val CARD_HEIGHT = 1350

// Cards keep one look whatever the day's liturgical colour: a picture sent to someone else
// should not change with the season the sender happened to share it in. Both carry the
// illuminated vine border; the verse sits on royal black and gold, a page on parchment.
private val RoyalInk = Color(0xFF0E0A05)
private val RoyalBronze = Color(0xFF33260F)
private val GoldLeaf = Color(0xFFE9CF7A)

/**
 * A border and how far its straight outer edge sits inside the picture, in card pixels. The
 * background stops there, so nothing shows around the frame; crosses and corners may reach past it.
 */
private class VerseBorder(val art: DrawableResource, val left: Int, val top: Int, val right: Int, val bottom: Int)

/** The verse card's borders, in turn: Gothic tracery, Celtic knotwork, Baroque scrolls, Byzantine jewels. */
// New art needs its insets here and in tools/fill_border_ornaments.py.
private val VerseBorders = listOf(
    VerseBorder(Res.drawable.share_card_border_gothic, 16, 36, 16, 35),
    VerseBorder(Res.drawable.share_card_border_celtic, 30, 30, 30, 31),
    VerseBorder(Res.drawable.share_card_border_baroque, 15, 17, 15, 21),
    VerseBorder(Res.drawable.share_card_border_byzantine, 23, 28, 22, 27),
)

private fun verseBorderFor(day: Long): VerseBorder = VerseBorders[day.mod(VerseBorders.size)]

/** Rounds a parchment page's corners on screen; a verse card keeps the outline of its frame. */
private fun Modifier.cardCorners(card: ShareCard, radius: Dp): Modifier =
    if (card is ShareCard.Page) clip(RoundedCornerShape(radius)) else this

/** Black-brown ink for the text on the parchment. */
private val ManuscriptInk = Color(0xFF2A1D10)
/** The red of a missal's rubrics, for labels, citations and the name. */
private val Rubric = Color(0xFF8E1B1B)
/** A deeper gold than the app's, so it still reads on cream parchment. */
private val Gilt = Color(0xFFA8761A)

/**
 * Shows the finished card and hands it to the phone's share sheet. [cardIn] makes the same card in
 * another language, or null where it has no text; the row above the buttons offers those that exist.
 */
@Composable
fun ShareCardDialog(card: ShareCard, language: String, cardIn: suspend (String) -> ShareCard?, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val sharer = rememberImageSharer()
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    var busy by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf(language) }
    val cards = remember(card) { mutableStateMapOf(language to card) }
    LaunchedEffect(card) {
        AppLanguages.all.forEach { other -> if (other.code !in cards) cardIn(other.code)?.let { cards[other.code] = it } }
    }
    val shown = cards[chosen] ?: card
    val shownLanguage = if (chosen in cards) chosen else language

    Dialog(onDismissRequest = onDismiss) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.weight(1f, fill = false).widthIn(max = 340.dp).cardCorners(shown, 16.dp)) {
                CardPicture(shown, shownLanguage, layer)
            }
            Spacer(Modifier.height(12.dp))
            // The app's language first, then the others in the order the settings list them.
            LanguageRow(
                languages = AppLanguages.all.filter { it.code in cards }.sortedByDescending { it.code == language },
                selected = shownLanguage,
                onSelect = { chosen = it },
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, DarkGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = RoyalInk, contentColor = DarkText),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(s.back) }
                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                sharer.share(layer.toImageBitmap())
                            } finally {
                                busy = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGold, contentColor = Color(0xFF1E1A14)),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(s.detailShare, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

/** Each language under its own name, so whoever will receive the card can find theirs. */
@Composable
private fun LanguageRow(languages: List<AppLanguage>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(Modifier.widthIn(max = 340.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(languages, key = { it.code }) { item ->
            val on = item.code == selected
            Box(
                Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(50))
                    .background(if (on) DarkGold else RoyalInk)
                    .border(1.dp, DarkGold.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(item.code) }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    item.nativeName, color = if (on) Color(0xFF1E1A14) else DarkText, fontSize = 14.sp, maxLines = 1,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

/** The finished picture, as large as the space allows, without the share screen around it. */
@Composable
fun ShareCardPreview(card: ShareCard, language: String, modifier: Modifier = Modifier) {
    Box(modifier.widthIn(max = 340.dp).cardCorners(card, 14.dp)) {
        CardPicture(card, language, rememberGraphicsLayer())
    }
}

/**
 * Lays the card out at its full 1080×1350 whatever the phone, with its own density so the text
 * ignores the system font size, and only scales it down to fit the preview.
 */
@Composable
private fun CardPicture(card: ShareCard, language: String, layer: GraphicsLayer) {
    val density = Density(density = 3f, fontScale = AppLanguages.forCode(language).textScale)
    CompositionLocalProvider(LocalDensity provides density, LocalStrings provides stringsFor(language)) {
        Box(
            Modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(Constraints.fixed(CARD_WIDTH, CARD_HEIGHT))
                    val scale = minOf(
                        if (constraints.hasBoundedWidth) constraints.maxWidth / CARD_WIDTH.toFloat() else 1f,
                        if (constraints.hasBoundedHeight) constraints.maxHeight / CARD_HEIGHT.toFloat() else 1f,
                    )
                    layout((CARD_WIDTH * scale).roundToInt(), (CARD_HEIGHT * scale).roundToInt()) {
                        placeable.placeWithLayer(0, 0) {
                            scaleX = scale
                            scaleY = scale
                            transformOrigin = TransformOrigin(0f, 0f)
                        }
                    }
                }
                .drawWithContent {
                    // The shared file is backed to its edges: chat apps paint clear pixels white. On screen
                    // the card keeps the outline of its frame.
                    layer.record(size = IntSize(CARD_WIDTH, CARD_HEIGHT)) {
                        drawRect(RoyalInk)
                        this@drawWithContent.drawContent()
                    }
                    drawContent()
                },
        ) {
            when (card) {
                is ShareCard.Page -> {
                    // The parchment page with its gilded vine border, drawn once without any text.
                    Image(painterResource(Res.drawable.share_card_manuscript), null, Modifier.fillMaxSize().background(Color(0xFFF3E4C2)), contentScale = ContentScale.FillBounds)
                    PageCard(card)
                }
                is ShareCard.Verse -> {
                    // One of four gold borders, a different one each day.
                    val border = verseBorderFor(card.day)
                    VerseCard(card, border)
                    Image(painterResource(border.art), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                }
            }
        }
    }
}

@Composable
private fun PageCard(card: ShareCard.Page) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GiltPicture(card.image, Modifier.fillMaxWidth().weight(1f), Alignment.TopCenter)
        Spacer(Modifier.height(14.dp))
        Text(
            card.kind.uppercase(), color = Rubric, fontSize = 10.sp, letterSpacing = 1.6.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
        Text(
            card.name, color = ManuscriptInk, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp, lineHeight = 30.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp),
        )
        card.detail?.let {
            Text(
                it, color = Rubric, fontFamily = FontFamily.Serif, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 3.dp),
            )
        }
        Text(
            card.summary, color = ManuscriptInk.copy(alpha = 0.9f), fontFamily = FontFamily.Serif, fontSize = 12.5.sp,
            lineHeight = 17.sp, maxLines = 4, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        GiltDivider(Modifier.padding(top = 12.dp, bottom = 10.dp))
        CardFooter()
    }
}

@Composable
private fun VerseCard(card: ShareCard.Verse, border: VerseBorder) {
    val insets = with(LocalDensity.current) {
        PaddingValues(border.left.toDp(), border.top.toDp(), border.right.toDp(), border.bottom.toDp())
    }
    Box(Modifier.fillMaxSize().padding(insets).background(Brush.verticalGradient(listOf(RoyalBronze, RoyalInk)))) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(GoldLeaf.copy(alpha = 0.18f), Color.Transparent), center = Offset(540f, 300f), radius = 900f),
            ),
        )
        Image(
            painterResource(Res.drawable.daily_readings_card_bg), null, Modifier.fillMaxSize(),
            alignment = Alignment.CenterEnd, contentScale = ContentScale.Crop, alpha = 0.3f,
        )
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        // The header takes whatever height the verse leaves: the saint's medallion grows to fill it
        // (and shrinks again for a long verse), with the day's title beside it.
        Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                // Short titles ("Advent Weekday") stand large; long feast names step down to stay whole.
                val titleSize = when {
                    card.dayTitle.length <= 18 -> 24f
                    card.dayTitle.length <= 32 -> 20f
                    else -> 16f
                }
                Text(
                    card.dayTitle, color = DarkGold, fontFamily = FontFamily.Serif, fontSize = titleSize.sp,
                    lineHeight = (titleSize * 1.2f).sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                    maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
                GoldRule(Modifier.padding(top = 10.dp))
            }
            if (card.saintImage != null) {
                SaintMedallion(card.saintImage, card.saintName, Modifier.padding(start = 10.dp).fillMaxHeight())
            }
        }
        // Long verses step down in size rather than being cut: Scripture is never shown truncated.
        val size = when (card.text.length) {
            in 0..110 -> 24f
            in 111..190 -> 19.5f
            in 191..280 -> 16.5f
            in 281..400 -> 14f
            else -> 11.5f
        }
        Text(
            "“${card.text}”", color = DarkText, fontFamily = FontFamily.Serif, fontSize = size.sp,
            lineHeight = (size * 1.36f).sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
        )
        Box(Modifier.padding(vertical = 14.dp).width(44.dp).height(1.5.dp).background(DarkGold))
        Text(card.citation, color = DarkGold, fontFamily = FontFamily.Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        if (card.creditRequired) {
            Text(
                card.credit, color = DarkGold, fontFamily = FontFamily.Serif, fontSize = 9.sp, lineHeight = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 3.dp),
            )
        }
        Box(Modifier.padding(top = 16.dp)) { CardFooter(onDark = true) }
    }
}

/** The day's saint in a round gilt frame, as large as the height it is given allows, with the name beneath. */
@Composable
private fun SaintMedallion(image: DrawableResource, name: String?, modifier: Modifier) {
    Column(modifier.widthIn(max = 116.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(
            Modifier.weight(1f, fill = false).sizeIn(maxWidth = 112.dp, maxHeight = 112.dp)
                .aspectRatio(1f, matchHeightConstraintsFirst = true)
                .clip(CircleShape).background(GoldLeaf).padding(2.5.dp)
                .clip(CircleShape).background(RoyalInk).padding(2.dp).clip(CircleShape),
        ) {
            Image(painterResource(image), null, Modifier.fillMaxSize(), alignment = Alignment.TopCenter, contentScale = ContentScale.Crop)
        }
        if (!name.isNullOrBlank()) {
            Text(
                name, color = DarkGold, fontFamily = FontFamily.Serif, fontSize = 10.sp, lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp),
            )
        }
    }
}

/** A short gold rule with a lozenge, under the day's title. */
@Composable
private fun GoldRule(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(34.dp).height(1.dp).background(DarkGold.copy(alpha = 0.8f)))
        Box(Modifier.padding(horizontal = 5.dp).size(5.dp).rotate(45f).background(DarkGold))
        Box(Modifier.width(34.dp).height(1.dp).background(DarkGold.copy(alpha = 0.8f)))
    }
}

@Composable
private fun GiltPicture(image: DrawableResource, modifier: Modifier, alignment: Alignment) {
    Box(
        modifier
            .border(1.5.dp, Gilt, RoundedCornerShape(8.dp))
            .padding(3.dp)
            .border(0.75.dp, Gilt.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .padding(2.dp)
            .clip(RoundedCornerShape(5.dp)),
    ) {
        Image(painterResource(image), null, Modifier.fillMaxSize(), alignment = alignment, contentScale = ContentScale.Crop)
    }
}

/** A gold rule with a small lozenge in the middle. */
@Composable
private fun GiltDivider(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(64.dp).height(1.dp).background(Gilt))
        Box(Modifier.padding(horizontal = 6.dp).size(5.dp).rotate(45f).background(Gilt))
        Box(Modifier.width(64.dp).height(1.dp).background(Gilt))
    }
}

@Composable
private fun CardFooter(onDark: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(Res.drawable.cathopedia_app_logo_transparent), null, Modifier.size(30.dp))
        Column(Modifier.padding(start = 8.dp)) {
            Text(
                "Cathopedia", color = if (onDark) DarkText else Rubric, fontFamily = FontFamily.Serif,
                fontSize = 16.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold,
            )
            Text(
                LocalStrings.current.brandTagline, color = if (onDark) DarkGold else ManuscriptInk,
                fontFamily = FontFamily.Serif, fontSize = 9.sp, lineHeight = 12.sp,
            )
        }
    }
}
