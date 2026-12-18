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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.cathopedia_app_logo_transparent
import com.ynotlabs.cathopedia.resources.daily_readings_card_bg
import com.ynotlabs.cathopedia.ui.theme.DarkGold
import com.ynotlabs.cathopedia.ui.theme.DarkText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

/** What goes on a card made to be shared as a picture. */
sealed interface ShareCard {
    /** The line sent with the picture. */
    val message: String

    data class Page(val kind: String, val name: String, val detail: String?, val summary: String, val image: DrawableResource) : ShareCard {
        override val message get() = name
    }

    /** [credit] names the Bible, which some licences require to travel with the text. */
    data class Verse(val text: String, val citation: String, val credit: String, val dayTitle: String) : ShareCard {
        override val message get() = citation
    }
}

// 4:5 is the tallest picture Instagram shows uncropped, and it fills a WhatsApp chat nicely.
private const val CARD_WIDTH = 1080
private const val CARD_HEIGHT = 1350

// Cards keep one royal black-and-gold look whatever the day's liturgical colour: a picture sent
// to someone else should not change with the season the sender happened to share it in.
private val RoyalInk = Color(0xFF0E0A05)
private val RoyalBronze = Color(0xFF33260F)
private val GoldLeaf = Color(0xFFE9CF7A)

/** Shows the finished card and hands it to the phone's share sheet. */
@Composable
fun ShareCardDialog(card: ShareCard, language: String, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val sharer = rememberImageSharer()
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    var busy by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.weight(1f, fill = false).widthIn(max = 340.dp).clip(RoundedCornerShape(16.dp))) {
                CardPicture(card, language, layer)
            }
            Spacer(Modifier.height(16.dp))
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
                                sharer.share(layer.toImageBitmap(), "${card.message} · Cathopedia")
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

/**
 * Lays the card out at its full 1080×1350 whatever the phone, with its own density so the text
 * ignores the system font size, and only scales it down to fit the preview.
 */
@Composable
private fun CardPicture(card: ShareCard, language: String, layer: GraphicsLayer) {
    val density = Density(density = 3f, fontScale = AppLanguages.forCode(language).textScale)
    CompositionLocalProvider(LocalDensity provides density) {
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
                    layer.record(size = IntSize(CARD_WIDTH, CARD_HEIGHT)) { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                }
                .background(RoyalInk),
        ) {
            when (card) {
                is ShareCard.Page -> PageCard(card)
                is ShareCard.Verse -> VerseCard(card)
            }
            Box(Modifier.fillMaxSize().padding(9.dp).border(1.5.dp, DarkGold, RoundedCornerShape(10.dp)))
            Box(Modifier.fillMaxSize().padding(14.dp).border(0.75.dp, DarkGold.copy(alpha = 0.6f), RoundedCornerShape(7.dp)))
        }
    }
}

@Composable
private fun PageCard(card: ShareCard.Page) {
    Image(painterResource(card.image), null, Modifier.fillMaxSize(), alignment = Alignment.TopCenter, contentScale = ContentScale.Crop)
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0f to Color.Transparent, 0.38f to Color.Transparent,
                0.66f to RoyalInk.copy(alpha = 0.88f), 1f to RoyalInk,
            ),
        ),
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp), verticalArrangement = Arrangement.Bottom) {
        Text(card.kind.uppercase(), color = DarkGold, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
        Text(
            card.name, color = DarkText, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp, lineHeight = 32.sp, maxLines = 3, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
        card.detail?.let {
            Text(it, color = DarkGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        }
        Text(
            card.summary, color = DarkText.copy(alpha = 0.92f), fontSize = 13.sp, lineHeight = 18.sp,
            maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.height(14.dp))
        CardFooter()
    }
}

@Composable
private fun VerseCard(card: ShareCard.Verse) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(RoyalBronze, RoyalInk))))
    Box(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(GoldLeaf.copy(alpha = 0.18f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(540f, 300f), radius = 900f),
        ),
    )
    Image(
        painterResource(Res.drawable.daily_readings_card_bg), null, Modifier.fillMaxSize(),
        alignment = Alignment.CenterEnd, contentScale = ContentScale.Crop, alpha = 0.3f,
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            card.dayTitle, color = DarkGold, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.weight(1f))
        // Long verses step down in size rather than being cut: Scripture is never shown truncated.
        val size = when (card.text.length) {
            in 0..110 -> 25
            in 111..190 -> 21
            in 191..280 -> 18
            in 281..400 -> 15
            else -> 12
        }
        Text(
            "“${card.text}”", color = DarkText, fontFamily = FontFamily.Serif, fontSize = size.sp,
            lineHeight = (size * 1.36f).sp, textAlign = TextAlign.Center,
        )
        Box(Modifier.padding(vertical = 14.dp).width(44.dp).height(1.5.dp).background(DarkGold))
        Text(card.citation, color = DarkGold, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        if (card.credit.isNotBlank()) {
            Text(
                card.credit, color = DarkText.copy(alpha = 0.7f), fontSize = 9.sp, lineHeight = 12.sp,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 3.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { CardFooter() }
    }
}

@Composable
private fun CardFooter() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(Res.drawable.cathopedia_app_logo_transparent), null, Modifier.size(26.dp))
        Column(Modifier.padding(start = 8.dp)) {
            Text("Cathopedia", color = DarkText, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(LocalStrings.current.brandTagline, color = DarkGold, fontSize = 9.sp, lineHeight = 12.sp)
        }
    }
}
