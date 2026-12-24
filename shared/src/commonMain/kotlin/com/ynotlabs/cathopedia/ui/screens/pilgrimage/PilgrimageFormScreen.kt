package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.pilgrimage.PackingItem
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.alignNovena
import com.ynotlabs.cathopedia.prayer.NovenaStore
import com.ynotlabs.cathopedia.ui.screens.bible.PlanButton
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.WheelDateDialog
import com.ynotlabs.cathopedia.ui.screens.prayers.RefreshReminders
import com.ynotlabs.cathopedia.ui.screens.prayers.date
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private const val PACKING_IDEAS = 10

/** Where, when and what to call it. Makes a pilgrimage, or changes the one called [id]. */
@Composable
fun PilgrimageFormScreen(
    id: String?,
    startPlace: PilgrimLink?,
    repository: CathopediaRepository,
    language: String,
    onSaved: (String) -> Unit,
    onRemindersChanged: RefreshReminders,
    onBack: () -> Unit,
) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val toast = LocalToast.current
    val today = remember { LiturgicalCalendar.today() }
    var editing by remember { mutableStateOf<Pilgrimage?>(null) }
    var place by remember { mutableStateOf(startPlace) }
    var name by remember { mutableStateOf(startPlace?.name.orEmpty()) }
    var town by remember { mutableStateOf("") }
    var start by remember { mutableStateOf(today.plus(DatePeriod(months = 1))) }
    var end by remember { mutableStateOf(start) }
    var picking by remember { mutableStateOf(false) }
    /** True for the first day, false for the last, null when no date is being chosen. */
    var choosingStart by remember { mutableStateOf<Boolean?>(null) }
    var saving by remember { mutableStateOf(false) }
    LaunchedEffect(id) {
        val plan = id?.let { repository.pilgrimage(it) } ?: return@LaunchedEffect
        editing = plan
        place = plan.place
        name = plan.name
        town = plan.town
        start = plan.start
        end = plan.end
    }
    val length = (end.toEpochDays() - start.toEpochDays()).toInt() + 1

    fun save() {
        if (saving) return
        saving = true
        scope.launch {
            val base = editing ?: Pilgrimage(
                id = repository.newId(), name = "", start = start, days = 1,
                packing = (1..PACKING_IDEAS).map { PackingItem("idea-$it", t["screen.pilgrimage.pack.$it"]) },
            )
            val plan = base.copy(name = name.trim(), place = place, town = town.trim()).withDates(start, length)
            NovenaStore(repository).alignNovena(plan, today)
            repository.savePilgrimage(plan)
            onRemindersChanged {}
            toast.show(t["screen.toast.changes_saved"])
            onSaved(plan.id)
        }
    }

    ArticleScaffold(
        title = t[if (id == null) "screen.pilgrimage.new" else "screen.pilgrimage.edit_title"],
        subtitle = "",
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        modifier = Modifier.closesKeyboardOnTap(),
        listState = rememberKeyboardClosingListState(),
    ) {
        item(key = "form") {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PlanRow(t["screen.pilgrimage.where"], place?.name ?: t["screen.pilgrimage.choose_place"]) { picking = true }
                if (place != null) {
                    TextButton(onClick = { place = null }) { Text(t["screen.pilgrimage.other_place"], color = ArticleGold) }
                } else {
                    PlanField(town, t["screen.pilgrimage.town"], Pilgrimage.MAX_NAME, supporting = t["screen.pilgrimage.town_hint"]) {
                        // The name follows the town until the reader writes their own.
                        if (name == town) name = it
                        town = it
                    }
                }
                PlanField(name, t["screen.pilgrimage.name"], Pilgrimage.MAX_NAME) { name = it }
                PlanRow(t["screen.pilgrimage.first_day"], "${t.date(start)} ${start.year}") { choosingStart = true }
                PlanRow(t["screen.pilgrimage.last_day"], "${t.date(end)} ${end.year}") { choosingStart = false }
                if (name.isNotBlank() && !(id != null && editing == null)) {
                    PlanButton(t["screen.intentions.save"], Modifier.padding(top = 6.dp), onClick = ::save)
                }
            }
        }
    }

    if (picking) {
        LinkPicker(repository, language, prayers = false, onDismiss = { picking = false }, onPick = {
            if (name.isBlank() || name == place?.name || name == town) name = it.name
            place = it
            town = ""
            picking = false
        })
    }
    choosingStart?.let { first ->
        val latest = if (first) LocalDate(today.year + 10, 12, 31) else start.plus(DatePeriod(days = Pilgrimage.MAX_DAYS - 1))
        WheelDateDialog(
            initial = if (first) start else end,
            minYear = minOf(today.year, start.year),
            maxDate = latest,
            monthName = { t["screen.saints.month.$it"] },
            title = t[if (first) "screen.pilgrimage.first_day" else "screen.pilgrimage.last_day"],
            confirmLabel = t["screen.profile.ok"],
            cancelLabel = t["screen.profile.cancel"],
            onDismiss = { choosingStart = null },
            onConfirm = { date ->
                if (first) {
                    start = date
                    end = date.plus(DatePeriod(days = length - 1))
                } else {
                    end = maxOf(date, start)
                }
                choosingStart = null
            },
        )
    }
}
