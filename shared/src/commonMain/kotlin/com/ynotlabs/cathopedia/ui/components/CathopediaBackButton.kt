package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.back_arrow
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
