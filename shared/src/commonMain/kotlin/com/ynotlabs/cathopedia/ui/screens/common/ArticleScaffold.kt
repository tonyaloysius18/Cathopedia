package com.ynotlabs.cathopedia.ui.screens.common

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.components.PageSaveButton
import com.ynotlabs.cathopedia.ui.components.GoldCardAccent
import com.ynotlabs.cathopedia.ui.components.SacredDivider

/*
 * The chrome shared by Cathopedia's bespoke article screens — the green-and-gold
 * palette, the floating header panel, and the cards that every one of these pages
 * needs. Each screen keeps whatever makes it distinctive (the Four Marks'
 * illustration rows, the Patriarch/Pope comparison, the liturgical colour
 * swatches) and takes the rest from here.
 */

val ArticleBackground: Color @Composable get() = MaterialTheme.colorScheme.background
val ArticleSurface: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerHigh
val ArticleSurfaceRaised: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerHighest
val ArticleHeader: Color @Composable get() = MaterialTheme.colorScheme.surface
val ArticleGold: Color @Composable get() = MaterialTheme.colorScheme.primary
val ArticleGoldSoft: Color @Composable get() = MaterialTheme.colorScheme.secondary
val ArticleCream: Color @Composable get() = MaterialTheme.colorScheme.onBackground
val ArticleMuted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

/**
 * A scrolling article page under a floating header.
 *
 * The header's height is measured rather than assumed, so a title that wraps to
 * two lines still leaves the list clear of it; [content] is a normal
 * `LazyListScope`, and the caller supplies the items.
 */
@Composable
fun ArticleScaffold(
    title: String,
    subtitle: String,
    backDescription: String,
    /** Null hides the back button, e.g. on a page that is the root of a bottom-bar tab. */
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    horizontalPadding: Dp = 20.dp,
    /** Optional artwork drawn at the header's right edge, behind the title (left part transparent). */
    headerArt: DrawableResource? = null,
    content: LazyListScope.() -> Unit,
) {
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeight = with(LocalDensity.current) { headerHeightPx.toDp() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArticleBackground),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = horizontalPadding,
                top = headerHeight + 6.dp,
                end = horizontalPadding,
                bottom = 120.dp,
            ),
            content = content,
        )

        ArticleHeaderPanel(
            title = title,
            subtitle = subtitle,
            backDescription = backDescription,
            onBack = onBack,
            art = headerArt,
            modifier = Modifier.onGloballyPositioned {
                if (headerHeightPx != it.size.height) headerHeightPx = it.size.height
            },
        )
    }
}

/** The opening paragraph, in the same bordered card every article uses. */
@Composable
fun ArticleIntroCard(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ArticleSurface,
        contentColor = ArticleCream,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Box {
            GoldCardAccent(Modifier.align(Alignment.CenterStart))
            Text(
                text = text,
                color = ArticleCream,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                modifier = Modifier.padding(start = 22.dp, top = 20.dp, end = 20.dp, bottom = 20.dp),
            )
        }
    }
}

/**
 * A callout. [emphasised] raises the surface and strengthens the border, for the
 * one point on a page a reader must not miss.
 */
@Composable
fun ArticleCalloutCard(
    title: String?,
    body: String,
    emphasised: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (emphasised) ArticleSurfaceRaised else ArticleSurface,
        contentColor = ArticleCream,
        border = BorderStroke(
            width = if (emphasised) 1.5.dp else 1.dp,
            color = ArticleGold.copy(alpha = if (emphasised) 0.75f else 0.35f),
        ),
    ) {
        Box {
            GoldCardAccent(Modifier.align(Alignment.CenterStart))
            Column(
                modifier = Modifier.padding(start = 22.dp, top = 18.dp, end = 18.dp, bottom = 18.dp),
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        color = ArticleGold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = body,
                    color = ArticleCream.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
            }
        }
    }
}

/** A closing quote, centred under a divider. */
@Composable
fun ArticleQuoteCard(text: String, attribution: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SacredDivider()
        Spacer(Modifier.height(16.dp))
        Text(
            text = text,
            color = ArticleCream,
            fontFamily = FontFamily.Serif,
            fontSize = 17.sp,
            lineHeight = 25.sp,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
        )
        if (attribution.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = attribution.uppercase(),
                color = ArticleGold,
                fontSize = 10.sp,
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/** The small gold label that opens a group of entries. */
@Composable
fun ArticleSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = ArticleGold,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(bottom = 12.dp).semantics { heading() },
    )
}

@Composable
private fun ArticleHeaderPanel(
    title: String,
    subtitle: String,
    backDescription: String,
    onBack: (() -> Unit)?,
    art: DrawableResource? = null,
    modifier: Modifier = Modifier,
) {
    var titleLineCount by remember { mutableIntStateOf(1) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                clip = false,
            )
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(ArticleHeader),
    ) {
        if (art != null) {
            // Like the Explore header: the artwork fills the right side of the panel, up under the
            // status bar, and fades into the panel towards the title and along the bottom edge.
            val fade = ArticleHeader
            Box(Modifier.matchParentSize(), contentAlignment = Alignment.TopEnd) {
                Box(Modifier.fillMaxWidth(0.64f).fillMaxHeight()) {
                    Image(
                        painter = painterResource(art),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.CenterEnd,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(
                                0f to fade,
                                0.35f to fade.copy(alpha = 0.7f),
                                0.75f to fade.copy(alpha = 0.15f),
                                1f to Color.Transparent,
                            ),
                        ),
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                0f to fade.copy(alpha = 0.25f),
                                0.55f to Color.Transparent,
                                1f to fade.copy(alpha = 0.9f),
                            ),
                        ),
                    )
                }
            }
        }
        Box(Modifier.statusBarsPadding()) { ArticleHeaderContent(title, subtitle, backDescription, onBack) }
    }
}

@Composable
private fun ArticleHeaderContent(
    title: String,
    subtitle: String,
    backDescription: String,
    onBack: (() -> Unit)?,
) {
    var titleLineCount by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, top = 6.dp, end = 18.dp, bottom = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            if (onBack != null) {
                CathopediaBackButton(
                    onClick = onBack,
                    contentDescription = backDescription,
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = ArticleCream,
                    fontFamily = FontFamily.Serif,
                    fontSize = 29.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Medium,
                    onTextLayout = { titleLineCount = it.lineCount },
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(if (titleLineCount <= 1) 4.dp else 10.dp))
                    Text(
                        text = subtitle.uppercase(),
                        color = ArticleGold,
                        fontSize = 10.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.3.sp,
                    )
                }
            }
            PageSaveButton()
        }
    }
}
