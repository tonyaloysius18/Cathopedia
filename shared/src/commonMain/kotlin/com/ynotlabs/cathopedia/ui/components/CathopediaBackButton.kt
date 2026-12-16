package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.back_arrow
import com.ynotlabs.cathopedia.resources.back_arrow_blue
import com.ynotlabs.cathopedia.resources.back_arrow_light_blue
import com.ynotlabs.cathopedia.resources.back_arrow_light_red
import com.ynotlabs.cathopedia.resources.back_arrow_red
import com.ynotlabs.cathopedia.ui.theme.LocalIsDarkTheme
import com.ynotlabs.cathopedia.ui.theme.LocalMarianTheme
import com.ynotlabs.cathopedia.ui.theme.LocalMiracleTheme
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * The gilded back arrow. It follows the day's liturgical colour, unless a screen with its
 * own palette passes a fixed [icon] (the Rosary uses Res.drawable.back_arrow_blue).
 */
@Composable
fun CathopediaBackButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
    ) {
        Image(
            painter = icon?.let { painterResource(it) } ?: themedPainter(Res.drawable.back_arrow),
            contentDescription = contentDescription,
            modifier = Modifier.size(38.dp)
        )
    }
}

/** Marian blue back arrow (Rosary, Marian apparitions), pale in the light theme. */
@Composable
fun marianBackArrow(): DrawableResource =
    if (LocalIsDarkTheme.current) Res.drawable.back_arrow_blue else Res.drawable.back_arrow_light_blue

/** Passion red back arrow (Way of the Cross, Eucharistic miracles), pale in the light theme. */
@Composable
fun passionBackArrow(): DrawableResource =
    if (LocalIsDarkTheme.current) Res.drawable.back_arrow_red else Res.drawable.back_arrow_light_red

/**
 * Back arrow for the entity list/detail pages: blue for Marian apparitions, red for Eucharistic
 * miracles (the same arrows as the Rosary and the Way of the Cross); every other page returns
 * null, so the arrow follows the day's liturgical colour.
 */
@Composable
fun entityBackArrow(): DrawableResource? = when {
    LocalMarianTheme.current -> marianBackArrow()
    LocalMiracleTheme.current -> passionBackArrow()
    else -> null
}
