package com.ynotlabs.cathopedia.ui.screens.bible

import com.ynotlabs.cathopedia.ui.screens.prayers.reminderToast
import com.ynotlabs.cathopedia.bible.BIBLE_REMINDER_HOUR
import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.bible.Bible
import com.ynotlabs.cathopedia.bible.BibleBook
import com.ynotlabs.cathopedia.bible.BiblePlan
import com.ynotlabs.cathopedia.bible.BiblePlanStore
import com.ynotlabs.cathopedia.bible.BiblePlans
import com.ynotlabs.cathopedia.bible.BibleRef
import com.ynotlabs.cathopedia.bible.lentPlanDate
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCalloutCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import kotlinx.datetime.LocalDate

private fun ScreenText.filled(key: String, vararg pairs: Pair<String, Any>): String =
    pairs.fold(this[key]) { text, (name, value) -> text.replace("{$name}", value.toString()) }

private fun ScreenText.dayMonth(date: LocalDate): String = "${date.day} ${this["screen.saints.month.${date.month.ordinal + 1}"]}"

@Composable
fun BiblePlansScreen(repository: CathopediaRepository, onOpenPlan: (BiblePlan) -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val store = remember(repository) { BiblePlanStore(repository) }
    ArticleScaffold(
        title = t["screen.plans.title"],
        subtitle = t["screen.plans.subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
    ) {
        items(BiblePlan.entries, key = { it.id }) { plan ->
            val read = remember { store.done(plan).size }
            PlanCard(plan, if (store.isActive(plan)) read else null, t) { onOpenPlan(plan) }
        }
    }
}

/** [read] is the number of days done, or null when the plan has not been started. */
@Composable
private fun PlanCard(plan: BiblePlan, read: Int?, t: ScreenText, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(Modifier.clickable(role = Role.Button, onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    t["screen.plans.${plan.id}.title"], color = ArticleCream, fontFamily = FontFamily.Serif,
                    fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold,
                )
                Text(t["screen.plans.${plan.id}.desc"], color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(8.dp))
                val length = t.filled("screen.plans.days", "n" to plan.days)
                val ash = if (plan == BiblePlan.LENT) " · ${t.dayMonth(BiblePlans.lentStart(LiturgicalCalendar.today()))}" else ""
                Text(
                    if (read == null) length + ash else "$read / ${plan.days}",
                    color = ArticleGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                )
                if (read != null) PlanProgress(read, plan.days)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = ArticleMuted)
        }
    }
}

@Composable
private fun PlanProgress(read: Int, days: Int) {
    LinearProgressIndicator(
        progress = { read / days.toFloat() },
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(5.dp),
        color = ArticleGold,
        trackColor = ArticleGold.copy(alpha = 0.2f),
        drawStopIndicator = {},
    )
}

@Composable
fun BiblePlanScreen(
    planId: String,
    repository: CathopediaRepository,
    language: String,
    onOpenChapter: (BibleRef) -> Unit,
    /** Re-schedules notifications; reports whether the phone allows them. */
    onReminderChanged: (onResult: (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val plan = BiblePlan.byId(planId) ?: return
    val t = LocalScreenText.current
    val s = LocalStrings.current
    val store = remember(repository) { BiblePlanStore(repository) }
    val today = remember { LiturgicalCalendar.today() }
    var books by remember { mutableStateOf<List<BibleBook>>(emptyList()) }
    var active by remember { mutableStateOf(store.isActive(plan)) }
    var done by remember { mutableStateOf(store.done(plan)) }
    val toast = LocalToast.current
    var reminder by remember { mutableStateOf(store.reminder) }
    var denied by remember { mutableStateOf(false) }
    var confirmStop by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { books = Bible.index().books }

    val schedule = remember(books) { if (books.isEmpty()) emptyList() else BiblePlans.schedule(plan, books) }
    val next = (0 until plan.days).firstOrNull { it !in done }

    fun mark(day: Int, isDone: Boolean) {
        store.setDone(plan, day, isDone)
        done = store.done(plan)
        // A finished plan has nothing left to be reminded of.
        if (reminder && store.nextDay(plan) == null) onReminderChanged {}
    }

    ArticleScaffold(
        title = t["screen.plans.${plan.id}.title"],
        subtitle = t.filled("screen.plans.days", "n" to plan.days),
        backDescription = s.back,
        onBack = onBack,
    ) {
        item(key = "intro") {
            Column {
                ArticleIntroCard(t["screen.plans.${plan.id}.desc"])
                if (plan == BiblePlan.LENT) {
                    Text(
                        t["screen.plans.lent_note"], color = ArticleMuted, fontSize = 12.sp, lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
                    )
                }
            }
        }
        if (schedule.isEmpty()) return@ArticleScaffold

        if (!active) {
            item(key = "start") {
                PlanButton(t["screen.plans.start"], Modifier.padding(vertical = 16.dp)) {
                    store.start(plan)
                    active = true
                    if (reminder) onReminderChanged {}
                }
            }
        } else {
            item(key = "next") {
                if (next == null) {
                    ArticleCalloutCard(null, t["screen.plans.finished"], emphasised = true, modifier = Modifier.padding(top = 14.dp))
                    PlanButton(t["screen.plans.again"], Modifier.padding(top = 12.dp)) {
                        store.start(plan)
                        done = emptySet()
                    }
                } else {
                    val lentToday = plan == BiblePlan.LENT && lentPlanDate(next, today) == today
                    NextReading(
                        label = if (lentToday) t["screen.plans.today"] else t["screen.plans.next"],
                        day = t.filled("screen.plans.day_of", "n" to next + 1, "total" to plan.days) +
                            if (plan == BiblePlan.LENT) " · ${t.dayMonth(lentPlanDate(next, today))}" else "",
                        refs = schedule[next],
                        read = done.size,
                        days = plan.days,
                        books = books,
                        language = language,
                        t = t,
                        onOpen = onOpenChapter,
                        onMark = { mark(next, true) },
                    )
                }
            }
            item(key = "reminder") {
                ReminderRow(reminder, denied, t) { on ->
                    reminder = on
                    denied = false
                    store.reminder = on
                    onReminderChanged { granted ->
                        if (on && !granted) {
                            denied = true
                            reminder = false
                            store.reminder = false
                        } else {
                            toast.show(t.reminderToast(if (on) BIBLE_REMINDER_HOUR else null))
                        }
                    }
                }
            }
        }

        items(schedule.indices.toList(), key = { "day-$it" }) { day ->
            DayRow(
                title = t.filled("screen.plans.day", "n" to day + 1) +
                    if (plan == BiblePlan.LENT) " · ${t.dayMonth(lentPlanDate(day, today))}" else "",
                passage = BiblePlans.passage(schedule[day], books, language),
                checked = day in done,
                enabled = active,
                onChange = { mark(day, it) },
            )
        }
        if (active) {
            item(key = "stop") {
                Button(
                    onClick = { confirmStop = true },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StopRed, contentColor = Color.White),
                ) {
                    Text(t["screen.plans.stop"], fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (confirmStop) {
        AlertDialog(
            onDismissRequest = { confirmStop = false },
            title = { Text(t["screen.plans.stop"]) },
            text = { Text(t["screen.plans.stop_confirm"]) },
            confirmButton = {
                TextButton(onClick = {
                    confirmStop = false
                    store.stop(plan)
                    active = false
                    done = emptySet()
                    if (reminder) onReminderChanged {}
                }) { Text(t["screen.plans.stop"]) }
            },
            dismissButton = { TextButton(onClick = { confirmStop = false }) { Text(s.back) } },
        )
    }
}

@Composable
private fun NextReading(
    label: String,
    day: String,
    refs: List<BibleRef>,
    read: Int,
    days: Int,
    books: List<BibleBook>,
    language: String,
    t: ScreenText,
    onOpen: (BibleRef) -> Unit,
    onMark: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        shape = RoundedCornerShape(20.dp),
        color = ArticleSurface,
        border = BorderStroke(1.5.dp, ArticleGold.copy(alpha = 0.7f)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(label.uppercase(), color = ArticleGold, fontSize = 11.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            Text(day, color = ArticleMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
            PlanProgress(read, days)
            Spacer(Modifier.height(12.dp))
            // One button per run of chapters, so a day with two books opens each at its place.
            runs(refs).forEach { run ->
                PlanButton(
                    t.filled("screen.plans.read", "passage" to BiblePlans.passage(run, books, language)),
                    Modifier.padding(bottom = 8.dp),
                ) { onOpen(run.first()) }
            }
            OutlinedButton(
                onClick = onMark,
                border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(t["screen.plans.mark"], color = ArticleGold) }
            Text(
                t["screen.plans.no_rush"], color = ArticleMuted, fontSize = 12.sp, lineHeight = 17.sp,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}

private fun runs(refs: List<BibleRef>): List<List<BibleRef>> {
    val out = mutableListOf<MutableList<BibleRef>>()
    refs.forEach { ref ->
        val last = out.lastOrNull()?.last()
        if (last != null && last.book == ref.book && last.chapter + 1 == ref.chapter) out.last() += ref
        else out += mutableListOf(ref)
    }
    return out
}

@Composable
private fun ReminderRow(on: Boolean, denied: Boolean, t: ScreenText, onChange: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .toggleable(value = on, role = Role.Switch, onValueChange = onChange).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(t["screen.plans.reminder"], color = ArticleCream, fontSize = 16.sp)
                Text(t["screen.plans.reminder_desc"], color = ArticleMuted, fontSize = 13.sp)
            }
            Switch(
                checked = on,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(checkedTrackColor = ArticleGold, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
            )
        }
        if (denied) Text(t["screen.plans.reminder_denied"], color = ArticleGold, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 6.dp))
    }
}

@Composable
private fun DayRow(title: String, passage: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onChange)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (enabled) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = ArticleGold,
                    uncheckedColor = ArticleGold.copy(alpha = 0.6f),
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = ArticleMuted, fontSize = 12.sp)
            Text(passage, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 16.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
internal fun PlanButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ArticleGold, contentColor = MaterialTheme.colorScheme.onPrimary),
    ) { Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

/** Liturgical red, deep enough for white text in both themes. */
internal val StopRed = Color(0xFFB02E3A)
