package com.ynotlabs.cathopedia.ui.screens.prayers

import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.model.Intention
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.ui.screens.bible.PlanButton
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private const val MAX_LENGTH = 500

@OptIn(ExperimentalTime::class)
private fun dayOf(millis: Long) = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault()).date

/** The reader's own list of people and needs to pray for. It is kept on the phone and sent nowhere. */
@Composable
fun IntentionsScreen(repository: CathopediaRepository, onRemindersChanged: RefreshReminders, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val today = remember { LiturgicalCalendar.today() }
    var intentions by remember { mutableStateOf<List<Intention>?>(null) }
    var draft by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Intention?>(null) }
    var deleting by remember { mutableStateOf<Intention?>(null) }
    val reminder = rememberPrayerReminder(repository, PrayerReminder.INTENTIONS, onRemindersChanged)
    val toast = LocalToast.current
    LaunchedEffect(toast.undoCount) { intentions = repository.listIntentions() }

    /** Runs [action], shows the new list, and moves the reminders to match it. */
    fun change(action: suspend () -> Unit) {
        scope.launch {
            action()
            intentions = repository.listIntentions()
            reminder.update()
        }
    }

    ArticleScaffold(
        title = t["screen.intentions.title"],
        subtitle = t["screen.intentions.subtitle"],
        backDescription = s.back,
        onBack = onBack,
    ) {
        item(key = "intro") { ArticleIntroCard(t["screen.intentions.intro"]) }
        item(key = "new") {
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IntentionField(draft, t["screen.intentions.placeholder"]) { draft = it }
                PlanButton(t["screen.intentions.add"]) {
                    val body = draft.trim()
                    if (body.isNotEmpty()) {
                        draft = ""
                        focus.clearFocus()
                        change { repository.addIntention(body) }
                        toast.show(t["screen.toast.intention_added"])
                    }
                }
            }
        }
        val all = intentions ?: return@ArticleScaffold
        val (answered, open) = all.partition { it.answeredAt != null }
        if (open.isNotEmpty()) {
            item(key = "reminder") { PrayerReminderRow(reminder, Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)) }
        } else if (answered.isEmpty()) {
            item(key = "empty") {
                Text(t["screen.intentions.empty"], color = ArticleMuted, fontSize = 15.sp, modifier = Modifier.padding(top = 18.dp, start = 4.dp))
            }
        }
        items(open, key = { it.id }) { intention ->
            val prayedToday = intention.lastPrayedOn == today
            IntentionCard(
                intention = intention,
                status = listOfNotNull(
                    t["screen.intentions.added"].replace("{date}", t.date(dayOf(intention.createdAt))),
                    if (intention.timesPrayed > 0) t["screen.intentions.count"].replace("{n}", intention.timesPrayed.toString()) else null,
                ).joinToString(" · "),
                action = if (prayedToday) t["screen.intentions.prayed"] else t["screen.intentions.pray"],
                actionDone = prayedToday,
                onAction = { change { repository.setIntentionPrayed(intention, today, !prayedToday) } },
                menu = listOf(
                    t["screen.intentions.answered_mark"] to { change { repository.setIntentionAnswered(intention.id, true) } },
                    t["screen.intentions.edit"] to { editing = intention },
                    t["screen.intentions.delete"] to { deleting = intention },
                ),
                menuLabel = t["screen.intentions.options"],
            )
        }
        if (answered.isNotEmpty()) {
            item(key = "answered") {
                Text(
                    t["screen.intentions.answered"], color = ArticleGold, fontFamily = FontFamily.Serif, fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 22.dp, start = 4.dp).semantics { heading() },
                )
            }
            items(answered, key = { it.id }) { intention ->
                IntentionCard(
                    intention = intention,
                    status = t["screen.intentions.answered_on"].replace("{date}", t.date(dayOf(intention.answeredAt ?: 0))),
                    action = t["screen.intentions.reopen"],
                    actionDone = false,
                    onAction = { change { repository.setIntentionAnswered(intention.id, false) } },
                    menu = listOf(t["screen.intentions.delete"] to { deleting = intention }),
                    menuLabel = t["screen.intentions.options"],
                )
            }
        }
    }

    editing?.let { intention ->
        var body by remember(intention.id) { mutableStateOf(intention.body) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(t["screen.intentions.edit"]) },
            text = { IntentionField(body, t["screen.intentions.placeholder"]) { body = it } },
            confirmButton = {
                TextButton(enabled = body.isNotBlank(), onClick = {
                    editing = null
                    change { repository.editIntention(intention.id, body.trim()) }
                    toast.show(t["screen.toast.changes_saved"])
                }) { Text(t["screen.intentions.save"]) }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text(s.back) } },
        )
    }
    deleting?.let { intention ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(t["screen.intentions.delete"]) },
            text = { Text(t["screen.intentions.delete_confirm"]) },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    change { repository.deleteIntention(intention.id) }
                    toast.show(t["screen.toast.intention_deleted"]) {
                        repository.restoreIntention(intention)
                        reminder.update()
                    }
                }) { Text(t["screen.intentions.delete"]) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(s.back) } },
        )
    }
}

@Composable
private fun IntentionField(value: String, placeholder: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(MAX_LENGTH)) },
        placeholder = { Text(placeholder, color = ArticleMuted) },
        maxLines = 5,
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ArticleGold,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = ArticleCream,
            unfocusedTextColor = ArticleCream,
            cursorColor = ArticleGold,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun IntentionCard(
    intention: Intention,
    status: String,
    action: String,
    actionDone: Boolean,
    onAction: () -> Unit,
    menu: List<Pair<String, () -> Unit>>,
    menuLabel: String,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 8.dp, end = 6.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f).padding(top = 8.dp)) {
                    Text(intention.body, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 18.sp, lineHeight = 25.sp)
                    Text(status, color = ArticleMuted, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, menuLabel, tint = ArticleMuted) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        menu.forEach { (label, onClick) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { menuOpen = false; onClick() })
                        }
                    }
                }
            }
            TextButton(onClick = onAction, contentPadding = androidx.compose.foundation.layout.PaddingValues(end = 12.dp)) {
                if (actionDone) Icon(Icons.Filled.Check, null, tint = ArticleGold, modifier = Modifier.padding(end = 6.dp).size(18.dp))
                Text(action, color = ArticleGold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
