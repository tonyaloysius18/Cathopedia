package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.layout.height
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.massfinder.GeoPoint
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.pilgrimage.PackingItem
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.PilgrimStop
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.PilgrimagePlans
import com.ynotlabs.cathopedia.pilgrimage.novenaStart
import com.ynotlabs.cathopedia.pilgrimage.novenasInTime
import com.ynotlabs.cathopedia.prayer.Novena
import com.ynotlabs.cathopedia.prayer.NovenaStore
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.prayer.anyReminderOn
import com.ynotlabs.cathopedia.share.rememberPlanSharer
import com.ynotlabs.cathopedia.ui.navigation.MassFinderPlace
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.screens.prayers.PrayerReminderRow
import com.ynotlabs.cathopedia.ui.screens.prayers.RefreshReminders
import com.ynotlabs.cathopedia.ui.screens.prayers.date
import com.ynotlabs.cathopedia.ui.screens.prayers.rememberPrayerReminder
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.ynotlabs.cathopedia.resources.ic_edit
import com.ynotlabs.cathopedia.resources.ic_find_mass
import com.ynotlabs.cathopedia.resources.ic_share
import com.ynotlabs.cathopedia.resources.Res
import org.jetbrains.compose.resources.DrawableResource

private const val TRAVEL_PRAYER = "for-travel"

/** Dark enough for white text in both themes. */
private val DeleteRed = Color(0xFFB3261E)

/** One pilgrimage: its programme day by day, what to pack, how to prepare, and the reader's notes. */
@Composable
fun PilgrimageScreen(
    id: String,
    repository: CathopediaRepository,
    language: String,
    onEdit: () -> Unit,
    onMakeGroup: () -> Unit,
    onOpenGroup: (String) -> Unit,
    onOpenLink: (PilgrimLink) -> Unit,
    onFindMass: (MassFinderPlace) -> Unit,
    onRemindersChanged: RefreshReminders,
    onBack: () -> Unit,
) {
    val t = LocalScreenText.current
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val sharer = rememberPlanSharer()
    val today = remember { LiturgicalCalendar.today() }
    var plan by remember(id) { mutableStateOf<Pilgrimage?>(null) }
    var missing by remember(id) { mutableStateOf(false) }
    var stopEditing by remember { mutableStateOf<PilgrimStop?>(null) }
    var sharing by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var choosingNovena by remember { mutableStateOf(false) }
    var novenaTitles by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var travelPrayer by remember { mutableStateOf<PilgrimLink?>(null) }
    val reminder = rememberPrayerReminder(repository, PrayerReminder.PILGRIMAGE, onRemindersChanged)
    val toast = LocalToast.current
    val writes = remember { Mutex() }
    LaunchedEffect(id) {
        plan = repository.pilgrimage(id)
        missing = plan == null
    }
    LaunchedEffect(language) {
        novenaTitles = Novena.all.mapNotNull { n -> repository.prayerDetail(n.id, language)?.let { n.id to it.title } }.toMap()
        travelPrayer = repository.prayerDetail(TRAVEL_PRAYER, language)?.let { PilgrimLink(PilgrimLink.PRAYER, it.id, it.title) }
    }

    /** Shows the change at once and saves it. Saves queue up, so a quick second change cannot be overwritten by the first. */
    fun change(reminders: Boolean = false, edit: (Pilgrimage) -> Pilgrimage) {
        plan = plan?.let(edit)
        scope.launch {
            writes.withLock { plan?.let { repository.savePilgrimage(it) } }
            // Any reminder: a novena begun here may have its own turned on.
            if (reminders && anyReminderOn(repository)) onRemindersChanged {}
        }
    }

    val shown = plan
    ArticleScaffold(
        title = shown?.name ?: t["screen.pilgrimage.title"],
        subtitle = shown?.let { t.datesOf(it) }.orEmpty(),
        backDescription = s.back,
        onBack = onBack,
        modifier = Modifier.closesKeyboardOnTap(),
        listState = rememberKeyboardClosingListState(),
    ) {
        if (shown == null) {
            if (missing) item { Text(t["screen.pilgrimage.empty"], color = ArticleMuted, modifier = Modifier.padding(top = 18.dp)) }
            return@ArticleScaffold
        }
        item(key = "top") {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlaceCard(shown, t.statusOf(shown, today), onOpenLink)
                val here = shown.place?.name ?: shown.town
                if (here.isNotEmpty()) {
                    ActionButton(Res.drawable.ic_find_mass, t["screen.massfinder.title"], Modifier.fillMaxWidth()) {
                        scope.launch { onFindMass(repository.massPlace(shown, language)) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(Res.drawable.ic_share, t["screen.pilgrimage.share"], Modifier.weight(1f)) { sharing = true }
                    ActionButton(Res.drawable.ic_edit, t["screen.intentions.edit"], Modifier.weight(1f), onEdit)
                }
                GroupRowFor(shown, onMakeGroup, onOpenGroup)
            }
        }

        item(key = "programme") { PlanHeading(t["screen.pilgrimage.programme"]) }
        (1..shown.days).forEach { day ->
            item(key = "day-$day") {
                DayHeader(
                    title = t["screen.plans.day"].replace("{n}", day.toString()),
                    date = t.date(shown.dateOf(day)),
                    isToday = shown.dateOf(day) == today,
                    addLabel = t["screen.pilgrimage.add_stop"],
                    onAdd = { stopEditing = PilgrimStop(id = repository.newId(), day = day, title = "") },
                )
            }
            items(shown.programme(day), key = { "stop-${it.id}" }) { stop ->
                StopCard(stop, onEdit = { stopEditing = stop }, onOpenLink = onOpenLink)
            }
        }

        if (!shown.isOver(today)) {
            item(key = "reminder") { PrayerReminderRow(reminder, Modifier.padding(top = 18.dp, start = 4.dp, end = 4.dp)) }
            item(key = "prepare") {
                val novena = shown.novena?.let(Novena::byId)
                val progress = novena?.let { NovenaStore(repository).progress(it) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlanHeading(t["screen.pilgrimage.prepare"])
                    if (novena != null && progress != null) {
                        PlanRow(t["screen.novena.begins"].replace("{date}", t.date(progress.start)), novenaTitles[novena.id].orEmpty()) {
                            onOpenLink(PilgrimLink(PilgrimLink.PRAYER, novena.id, ""))
                        }
                    } else if (shown.novenasInTime(today).isNotEmpty()) {
                        PlanRow(t["screen.pilgrimage.novena_desc"], t["screen.pilgrimage.novena"]) { choosingNovena = true }
                    }
                    travelPrayer?.let { prayer -> PlanRow(t["screen.pilgrimage.journey_prayer"], prayer.name) { onOpenLink(prayer) } }
                }
            }
        }

        item(key = "packing") {
            Column {
                PlanHeading(t["screen.pilgrimage.packing"])
                if (shown.packing.isNotEmpty()) PackingMeter(shown.packing.count { it.packed }, shown.packing.size)
            }
        }
        items(shown.packing, key = { "pack-${it.id}" }) { item ->
            PackingRow(
                item,
                onChange = { packed -> change { p -> p.copy(packing = p.packing.map { if (it.id == item.id) it.copy(packed = packed) else it }) } },
                onRemove = { change { p -> p.copy(packing = p.packing.filterNot { it.id == item.id }) } },
            )
        }
        item(key = "pack-add") {
            NewPackingItem { name -> change { it.copy(packing = it.packing + PackingItem(repository.newId(), name)) } }
        }

        item(key = "notes") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanHeading(t["screen.pilgrimage.notes"])
                PlanField(shown.notes, t["screen.pilgrimage.notes_hint"], Pilgrimage.MAX_NOTES, lines = 10,
                    supporting = t["screen.pilgrimage.notes_private"]) { notes -> change { it.copy(notes = notes) } }
            }
        }
        item(key = "delete") {
            Button(
                onClick = { deleting = true },
                colors = ButtonDefaults.buttonColors(containerColor = DeleteRed, contentColor = Color.White),
                modifier = Modifier.padding(top = 28.dp).fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Text(t["screen.pilgrimage.delete"], fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    stopEditing?.let { stop ->
        val known = plan?.stops.orEmpty().any { it.id == stop.id }
        StopEditor(
            stop = stop,
            days = plan?.days ?: 1,
            repository = repository,
            language = language,
            onSave = { changed -> stopEditing = null; change(reminders = true) { it.withStop(changed) } },
            onDelete = if (!known) null else {
                { stopEditing = null; change(reminders = true) { p -> p.copy(stops = p.stops.filterNot { it.id == stop.id }) } }
            },
            onDismiss = { stopEditing = null },
        )
    }
    if (sharing && shown != null) {
        AlertDialog(
            onDismissRequest = { sharing = false },
            title = { Text(t["screen.pilgrimage.share"]) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlanRow(t["screen.pilgrimage.share_text_desc"], t["screen.pilgrimage.share_text"]) {
                        sharing = false
                        sharer.text(t.messageOf(shown))
                    }
                    PlanRow(t["screen.pilgrimage.share_file_desc"], t["screen.pilgrimage.share_file"]) {
                        sharing = false
                        sharer.file(PilgrimagePlans.toShare(shown))
                    }
                    Text(t["screen.pilgrimage.share_private"], fontSize = 13.sp, lineHeight = 18.sp)
                }
            },
            confirmButton = { TextButton(onClick = { sharing = false }) { Text(s.back) } },
        )
    }
    if (choosingNovena && shown != null) {
        AlertDialog(
            onDismissRequest = { choosingNovena = false },
            title = { Text(t["screen.pilgrimage.novena"]) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(shown.novenasInTime(today)) { novena ->
                        PlanRow(
                            t["screen.novena.begins"].replace("{date}", t.date(shown.novenaStart(novena))),
                            novenaTitles[novena.id].orEmpty(),
                        ) {
                            choosingNovena = false
                            // A novena the reader is already praying keeps its own dates.
                            val store = NovenaStore(repository)
                            if (store.progress(novena) == null) store.start(novena, shown.novenaStart(novena))
                            change(reminders = true) { it.copy(novena = novena.id) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingNovena = false }) { Text(s.back) } },
        )
    }
    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text(t["screen.pilgrimage.delete"]) },
            text = { Text(t["screen.pilgrimage.delete_confirm"]) },
            confirmButton = {
                TextButton(onClick = {
                    deleting = false
                    val deleted = plan
                    scope.launch {
                        writes.withLock { repository.deletePilgrimage(id) }
                        if (anyReminderOn(repository)) onRemindersChanged {}
                        if (deleted != null) toast.show(t["screen.toast.pilgrimage_deleted"]) {
                            repository.savePilgrimage(deleted)
                            if (anyReminderOn(repository)) onRemindersChanged {}
                        }
                        onBack()
                    }
                }) { Text(t["screen.intentions.delete"]) }
            },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text(s.back) } },
        )
    }
}

/** Where to look for a Mass: the church's own position, the town of an apparition or miracle, or what the reader typed. */
private suspend fun CathopediaRepository.massPlace(plan: Pilgrimage, language: String): MassFinderPlace {
    val place = plan.place ?: return MassFinderPlace(plan.town)
    return when (place.place) {
        ContentType.CHURCH -> churchDetail(place.id, language)?.let { church ->
            val (latitude, longitude) = (church.latitude ?: return@let null) to (church.longitude ?: return@let null)
            MassFinderPlace(church.name, GeoPoint(latitude, longitude))
        }
        ContentType.APPARITION -> apparitionDetail(place.id, language)?.location?.let { MassFinderPlace(it) }
        ContentType.MIRACLE -> miracleDetail(place.id, language)?.location?.let { MassFinderPlace(it) }
        else -> null
    } ?: MassFinderPlace(place.name)
}

/** The programme as a message anyone can read, without the private notes. */
private fun ScreenText.messageOf(plan: Pilgrimage): String = buildString {
    appendLine(plan.name)
    appendLine(datesOf(plan))
    (1..plan.days).forEach { day ->
        val stops = plan.programme(day)
        if (stops.isEmpty()) return@forEach
        appendLine()
        appendLine("${get("screen.plans.day").replace("{n}", day.toString())} · ${date(plan.dateOf(day))}")
        stops.forEach { stop ->
            appendLine("• " + listOfNotNull(stop.time, stop.title).joinToString(" "))
            stop.link?.name?.takeIf { it.isNotEmpty() && it != stop.title }?.let { appendLine("  $it") }
            if (stop.note.isNotBlank()) appendLine("  ${stop.note}")
        }
    }
    if (plan.packing.isNotEmpty()) {
        appendLine()
        appendLine(get("screen.pilgrimage.packing"))
        plan.packing.forEach { appendLine("• ${it.name}") }
    }
    appendLine()
    append(get("screen.pilgrimage.message_footer"))
}

/** "Make it a group" for a plan of one's own, or, once it is one, open the group and send it the latest changes. */
@Composable
private fun GroupRowFor(plan: Pilgrimage, onMakeGroup: () -> Unit, onOpenGroup: (String) -> Unit) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    var sent by remember(plan.id) { mutableStateOf<String?>(null) }
    val groupId = plan.groupId
    if (groupId == null) {
        PlanRow(t["screen.group.make_group_desc"], t["screen.group.make_group"], onClick = onMakeGroup)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PlanRow(t["screen.group.title"], t["screen.group.open_group"]) { onOpenGroup(groupId) }
        TextButton(onClick = {
            scope.launch {
                sent = runCatching { com.ynotlabs.cathopedia.groups.Groups.updatePlan(groupId, plan) }
                    .fold({ t["screen.group.plan_sent"] }, { t["screen.group.error"] })
            }
        }) { Text(t["screen.group.update_plan"], color = ArticleGold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
        sent?.let { Text(it, color = ArticleMuted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp)) }
    }
}

@Composable
internal fun PlaceCard(plan: Pilgrimage, status: String, onOpenLink: (PilgrimLink) -> Unit, dates: String? = null) {
    val place = plan.place
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .then(if (place != null) Modifier.clickable(role = Role.Button) { onOpenLink(place) } else Modifier),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            PlaceThumbnail(place, Modifier.size(84.dp))
            Column(Modifier.weight(1f)) {
                Text(status, color = ArticleGold, fontFamily = FontFamily.Serif, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
                val where = place?.name ?: plan.town
                if (where.isNotEmpty()) Text(where, color = ArticleCream, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 2.dp))
                if (dates != null) Text(dates, color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
internal fun ActionButton(icon: DrawableResource, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Image(themedPainter(icon), null, modifier = Modifier.size(24.dp))
        Text(label, color = ArticleGold, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
    }
}

/** A day of the programme. [onAdd] is null where the reader cannot change it (a group they do not lead). */
@Composable
internal fun DayHeader(title: String, date: String, isToday: Boolean, addLabel: String, onAdd: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$title · $date", color = if (isToday) ArticleGold else ArticleCream, fontSize = 15.sp, lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
        )
        if (onAdd != null) IconButton(onClick = onAdd) { Icon(Icons.Default.Add, "$addLabel: $title", tint = ArticleGold) }
    }
}

@Composable
internal fun StopCard(stop: PilgrimStop, onEdit: (() -> Unit)?, onOpenLink: (PilgrimLink) -> Unit) {
    Surface(
        modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .then(if (onEdit != null) Modifier.clickable(role = Role.Button, onClick = onEdit) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            stop.time?.let { Text(it, color = ArticleGold, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold) }
            Column(Modifier.weight(1f)) {
                Text(stop.title, color = ArticleCream, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
                if (stop.note.isNotBlank()) Text(stop.note, color = ArticleMuted, fontSize = 13.sp, lineHeight = 19.sp)
                stop.link?.let { link ->
                    TextButton(onClick = { onOpenLink(link) }, contentPadding = PaddingValues(end = 10.dp)) {
                        Text("${link.name} ›", color = ArticleGold, fontSize = 14.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}

/** "3 of 10 packed", and a line that fills as things are ticked. */
@Composable
private fun PackingMeter(packed: Int, total: Int) {
    val filled by animateFloatAsState(packed.toFloat() / total, tween(400))
    Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            LocalScreenText.current["screen.pilgrimage.packed"].replace("{n}", packed.toString()).replace("{total}", total.toString()),
            color = if (packed == total) ArticleGold else ArticleMuted, fontSize = 13.sp,
        )
        LinearProgressIndicator(
            progress = { filled },
            color = ArticleGold,
            trackColor = ArticleGold.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier.fillMaxWidth().height(6.dp).clearAndSetSemantics {},
        )
    }
}

@Composable
private fun PackingRow(item: PackingItem, onChange: (Boolean) -> Unit, onRemove: () -> Unit) {
    val t = LocalScreenText.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                .toggleable(value = item.packed, role = Role.Checkbox, onValueChange = onChange),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Checkbox(
                checked = item.packed, onCheckedChange = null, modifier = Modifier.padding(start = 6.dp),
                colors = CheckboxDefaults.colors(checkedColor = ArticleGold, checkmarkColor = MaterialTheme.colorScheme.onPrimary),
            )
            Text(item.name, color = if (item.packed) ArticleMuted else ArticleCream, fontSize = 16.sp, lineHeight = 21.sp)
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, "${t["screen.intentions.delete"]}: ${item.name}", tint = ArticleMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun NewPackingItem(onAdd: (String) -> Unit) {
    val t = LocalScreenText.current
    var name by remember { mutableStateOf("") }
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        PlanField(name, t["screen.pilgrimage.pack_add"], Pilgrimage.MAX_NAME, Modifier.weight(1f)) { name = it }
        IconButton(enabled = name.isNotBlank(), onClick = { onAdd(name.trim()); name = "" }) {
            Icon(Icons.Default.Add, t["screen.intentions.add"], tint = if (name.isBlank()) ArticleMuted else ArticleGold)
        }
    }
}
