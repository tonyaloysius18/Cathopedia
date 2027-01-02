package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import org.jetbrains.compose.resources.DrawableResource

/** Themed reading medallion; dimmed when disabled or not active. */
@Composable
fun MedallionButton(
    icon: DrawableResource,
    description: String,
    enabled: Boolean = true,
    active: Boolean = true,
    /** The medallion itself; the touch area stays 44 dp. */
    iconSize: Dp = 40.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = themedPainter(icon),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            alpha = if (enabled && active) 1f else 0.4f,
        )
    }
}
