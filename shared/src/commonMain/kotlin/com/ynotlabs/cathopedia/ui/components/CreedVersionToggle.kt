package com.ynotlabs.cathopedia.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.data.PreferenceKeys
import com.ynotlabs.cathopedia.i18n.LocalScreenText

const val APOSTLES_CREED = "apostles-creed"

/** The reader's choice of English Apostles' Creed, shared by the prayer page and the Rosary. */
fun CathopediaRepository.prefersModernCreed(): Boolean = getPreference(PreferenceKeys.CREED_VERSION) != "traditional"

fun CathopediaRepository.setPrefersModernCreed(modern: Boolean) =
    setPreference(PreferenceKeys.CREED_VERSION, if (modern) "modern" else "traditional")

/** Modern | Traditional, for the Apostles' Creed. */
@Composable
fun CreedVersionToggle(
    modern: Boolean,
    onChange: (Boolean) -> Unit,
    accent: Color,
    selectedColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier,
) {
    val t = LocalScreenText.current
    val pill = RoundedCornerShape(24.dp)
    Row(
        modifier = modifier.fillMaxWidth().border(1.dp, accent.copy(alpha = 0.4f), pill).padding(3.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (option in listOf(true, false)) {
            val chosen = option == modern
            Box(
                modifier = Modifier.weight(1f).clip(pill)
                    .border(1.5.dp, if (chosen) accent else Color.Transparent, pill)
                    .selectable(selected = chosen, role = Role.RadioButton) { onChange(option) }
                    .heightIn(min = 44.dp).padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    t[if (option) "screen.creed.modern" else "screen.creed.traditional"],
                    color = if (chosen) selectedColor else mutedColor,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}
