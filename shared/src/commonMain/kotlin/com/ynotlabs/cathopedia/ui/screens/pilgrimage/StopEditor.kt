package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.PilgrimStop
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.prayers.HOLY_ROSARY_ID

/** Ready-made things to do, each with the page it opens if the app has one. */
private val IDEAS = listOf(
    "mass" to null,
    "rosary" to PilgrimLink(PilgrimLink.PRAYER, HOLY_ROSARY_ID, ""),
    "stations" to PilgrimLink(PilgrimLink.STATIONS, "", ""),
    "confession" to PilgrimLink(PilgrimLink.CONFESSION, "", ""),
    "adoration" to null,
    "visit" to null,
    "travel" to null,
    "meal" to null,
)

/** Adds or changes one thing on the programme. [onDelete] is null for a new one. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun StopEditor(
    stop: PilgrimStop,
    days: Int,
    repository: CathopediaRepository,
    language: String,
    onSave: (PilgrimStop) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val t = LocalScreenText.current
    val s = LocalStrings.current
    var draft by remember(stop.id) { mutableStateOf(stop) }
    var pickingTime by remember { mutableStateOf(false) }
    var pickingLink by remember { mutableStateOf(false) }

    if (pickingLink) {
        LinkPicker(repository, language, prayers = true, onDismiss = { pickingLink = false }, onPick = {
            draft = draft.copy(link = it, title = draft.title.ifBlank { it.name }.take(Pilgrimage.MAX_NAME))
            pickingLink = false
        })
        return
    }
    if (pickingTime) {
        val (hour, minute) = (draft.time ?: "09:00").split(':').map { it.toInt() }
        val clock = rememberTimePickerState(hour, minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pickingTime = false },
            text = { TimePicker(clock) },
            confirmButton = {
                TextButton(onClick = {
                    draft = draft.copy(time = "${clock.hour.toString().padStart(2, '0')}:${clock.minute.toString().padStart(2, '0')}")
                    pickingTime = false
                }) { Text(t["screen.profile.ok"]) }
            },
            dismissButton = { TextButton(onClick = { pickingTime = false }) { Text(t["screen.profile.cancel"]) } },
        )
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t["screen.pilgrimage.add_stop"].takeIf { onDelete == null } ?: t["screen.intentions.edit"]) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (draft.title.isBlank()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IDEAS.forEach { (idea, link) ->
                            val name = t["screen.pilgrimage.idea.$idea"]
                            SuggestionChip(
                                onClick = { draft = draft.copy(title = name, link = draft.link ?: link?.copy(name = name)) },
                                label = { Text(name, color = ArticleCream) },
                            )
                        }
                    }
                }
                PlanField(draft.title, t["screen.pilgrimage.stop_title"], Pilgrimage.MAX_NAME) { draft = draft.copy(title = it) }
                PlanRow(t["screen.pilgrimage.time"], draft.time ?: t["screen.pilgrimage.no_time"]) { pickingTime = true }
                if (draft.time != null) {
                    TextButton(onClick = { draft = draft.copy(time = null) }) { Text(t["screen.pilgrimage.remove_time"], color = ArticleGold) }
                }
                PlanRow(t["screen.pilgrimage.attach"], draft.link?.name ?: t["screen.pilgrimage.attach_choose"]) { pickingLink = true }
                if (draft.link != null) {
                    TextButton(onClick = { draft = draft.copy(link = null) }) { Text(t["screen.pilgrimage.remove_link"], color = ArticleGold) }
                }
                PlanField(draft.note, t["screen.pilgrimage.note"], Pilgrimage.MAX_NOTE, lines = 4) { draft = draft.copy(note = it) }
                if (days > 1) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..days).forEach { day ->
                            FilterChip(
                                selected = day == draft.day,
                                onClick = { draft = draft.copy(day = day) },
                                label = { Text(t["screen.plans.day"].replace("{n}", day.toString())) },
                                colors = FilterChipDefaults.filterChipColors(
                                    labelColor = ArticleCream,
                                    selectedContainerColor = ArticleGold,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                    }
                }
                if (onDelete != null) {
                    TextButton(onClick = onDelete, modifier = Modifier.padding(top = 4.dp)) {
                        Text(t["screen.pilgrimage.remove_stop"], color = ArticleGold, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = draft.title.isNotBlank(),
                onClick = { onSave(draft.copy(title = draft.title.trim(), note = draft.note.trim())) },
            ) { Text(t["screen.intentions.save"]) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.back) } },
    )
}
