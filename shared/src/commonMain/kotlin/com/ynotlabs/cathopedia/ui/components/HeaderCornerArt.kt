package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.explore_apostles
import com.ynotlabs.cathopedia.resources.explore_biblical
import com.ynotlabs.cathopedia.resources.explore_catechism
import com.ynotlabs.cathopedia.resources.explore_churches
import com.ynotlabs.cathopedia.resources.explore_eucharistic
import com.ynotlabs.cathopedia.resources.explore_feasts
import com.ynotlabs.cathopedia.resources.explore_holy_see
import com.ynotlabs.cathopedia.resources.explore_holymass
import com.ynotlabs.cathopedia.resources.explore_marian
import com.ynotlabs.cathopedia.resources.explore_popes
import com.ynotlabs.cathopedia.resources.explore_priesthood
import com.ynotlabs.cathopedia.resources.explore_religious_orders
import com.ynotlabs.cathopedia.resources.explore_sacred_symbols
import com.ynotlabs.cathopedia.resources.explore_saints
import com.ynotlabs.cathopedia.ui.theme.imageFade
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import org.jetbrains.compose.resources.DrawableResource

/** The artwork of a hub's Explore card, so the screen it opens carries the same picture. */
fun exploreArtForHub(hubId: String): DrawableResource? = when (hubId) {
    "holy_see" -> Res.drawable.explore_holy_see
    "catechism" -> Res.drawable.explore_catechism
    "symbols" -> Res.drawable.explore_sacred_symbols
    "mass" -> Res.drawable.explore_holymass
    "biblical" -> Res.drawable.explore_biblical
    "orders" -> Res.drawable.explore_religious_orders
    "priesthood" -> Res.drawable.explore_priesthood
    else -> null
}

/** The artwork of a list's Explore card. */
fun exploreArtForType(type: ContentType): DrawableResource = when (type) {
    ContentType.SAINT -> Res.drawable.explore_saints
    ContentType.POPE -> Res.drawable.explore_popes
    ContentType.APOSTLE -> Res.drawable.explore_apostles
    ContentType.CHURCH -> Res.drawable.explore_churches
    ContentType.APPARITION -> Res.drawable.explore_marian
    ContentType.MIRACLE -> Res.drawable.explore_eucharistic
    ContentType.FEAST -> Res.drawable.explore_feasts
    // Papal documents are reached through the Holy See hub, never an Explore card.
    ContentType.DOCUMENT -> Res.drawable.explore_holy_see
}

/**
 * The screen header after Home's: the card's artwork in the top-right corner, faded into [bg]
 * behind the back button and the title. Put it first in the header's Box so it draws underneath.
 */
@Composable
fun BoxScope.HeaderCornerArt(art: DrawableResource, bg: Color, widthFraction: Float = 0.62f) {
    Box(Modifier.matchParentSize()) {
        Image(
            painter = themedPainter(art),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopEnd,
            modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(widthFraction).fillMaxHeight(),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to bg, 0.42f to bg.imageFade(0.96f), 0.70f to bg.imageFade(0.40f), 1f to Color.Transparent,
                ),
            ),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, bg.imageFade(0.16f), bg)),
            ),
        )
    }
}
