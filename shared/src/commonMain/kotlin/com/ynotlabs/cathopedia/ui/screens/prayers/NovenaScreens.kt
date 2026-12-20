package com.ynotlabs.cathopedia.ui.screens.prayers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.prayer.Novena
import com.ynotlabs.cathopedia.prayer.NovenaProgress
import com.ynotlabs.cathopedia.prayer.NovenaStore
import com.ynotlabs.cathopedia.prayer.PrayerReminder
import com.ynotlabs.cathopedia.ui.PrayerPortraits
import com.ynotlabs.cathopedia.ui.screens.bible.PlanButton
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlinx.datetime.LocalDate

internal fun ScreenText.date(date: LocalDate): String = monthDay("${date.month.ordinal + 1}-${date.day}")

private fun ScreenText.filled(key: String, vararg pairs: Pair<String, Any>): String =
    pairs.fold(this[key]) { text, (name, value) -> text.replace("{$name}", value.toString()) }

/** "Day 3 of 9", "Begins on 19 October", or the closing line once it is over. */
internal fun ScreenText.novenaStatus(progress: NovenaProgress, today: LocalDate): String {
    val day = progress.dayOn(today)
    return when {
        day < 1 -> filled("screen.novena.begins", "date" to date(progress.start))
        progress.isOver(today) -> this["screen.novena.finished"]
        else -> filled("screen.plans.day_of", "n" to day, "total" to progress.novena.days)
    }
}

private fun ScreenText.traditionalDates(novena: Novena, today: LocalDate): String {
    val start = novena.traditionalStart(today)
    return filled("screen.novena.dates", "start" to date(start), "end" to date(novena.lastDay(start)))
}

/** Every novena in the app: those under way first, then by which comes next in the year. */
@Composable
fun NovenasScreen(repository: CathopediaRepository, language: String, onOpenPrayer: (String) -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val today = remember { LiturgicalCalendar.today() }
    val store = remember(repository) { NovenaStore(repository) }
    val active = remember { store.active() }
    val others = remember {
        (Novena.all - active.map { it.novena }.toSet()).sortedBy { it.traditionalStart(today) }
    }
    var titles by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(language) {
        titles = Novena.all.associate { it.id to repository.prayerDetail(it.id, language)?.title.orEmpty() }
    }
    ArticleScaffold(
        title = t["screen.novena.title"],
        subtitle = t["screen.novena.subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
    ) {
        if (titles.isEmpty()) return@ArticleScaffold
        if (active.isNotEmpty()) {
            item(key = "active") { NovenaListTitle(t["screen.novena.active"]) }
            items(active, key = { it.novena.id }) {
                NovenaRow(it.novena, titles[it.novena.id].orEmpty(), t.novenaStatus(it, today), true) { onOpenPrayer(it.novena.id) }
            }
            item(key = "all") { NovenaListTitle(t["screen.novena.others"]) }
        }
        items(others, key = { it.id }) {
            NovenaRow(it, titles[it.id].orEmpty(), t.traditionalDates(it, today), false) { onOpenPrayer(it.id) }
        }
    }
}

@Composable
private fun NovenaListTitle(text: String) {
    Text(
        text, color = ArticleGold, fontFamily = FontFamily.Serif, fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 18.dp, start = 4.dp).semantics { heading() },
    )
}

@Composable
private fun NovenaRow(novena: Novena, title: String, status: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = if (active) BorderStroke(1.5.dp, ArticleGold.copy(alpha = 0.7f)) else BorderStroke(1.dp, CardBorder),
    ) {
        Row(Modifier.clickable(role = Role.Button, onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PrayerPortraits.forPrayer(novena.id)?.let {
                Image(
                    themedPainter(it), contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.size(width = 54.dp, height = 68.dp).clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ArticleGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold)
                Text(status, color = if (active) ArticleGold else ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = ArticleMuted)
        }
    }
}

/** On a novena's own page, above the prayer: begin it, see which day it is, and tick the days. */
@Composable
fun NovenaTracker(novena: Novena, repository: CathopediaRepository, onRemindersChanged: RefreshReminders, modifier: Modifier = Modifier) {
    val t = LocalScreenText.current
    val s = LocalStrings.current
    val today = remember { LiturgicalCalendar.today() }
    val store = remember(repository) { NovenaStore(repository) }
    var progress by remember(novena) { mutableStateOf(store.progress(novena)) }
    val reminder = rememberPrayerReminder(repository, PrayerReminder.NOVENA, onRemindersChanged)
    var confirmStop by remember { mutableStateOf(false) }

    fun begin(on: LocalDate) {
        store.start(novena, on)
        progress = store.progress(novena)
        reminder.turnOnIfUndecided()
    }

    fun stop() {
        store.stop(novena)
        progress = null
        reminder.update()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ArticleSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, ArticleGold.copy(alpha = 0.7f)),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val current = progress
            if (current == null) {
                NovenaStart(novena, today, t, ::begin)
            } else {
                val day = current.dayOn(today)
                val over = current.isOver(today)
                Text(
                    t.novenaStatus(current, today), color = ArticleCream, fontFamily = FontFamily.Serif,
                    fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.SemiBold,
                )
                if (day >= 1) {
                    NovenaDays(current, day, t) { picked, prayed ->
                        store.setPrayed(current, picked, prayed)
                        progress = store.progress(novena)
                        reminder.update()
                    }
                }
                if (day in 1..novena.days && day !in current.prayed) {
                    PlanButton(t["screen.novena.prayed"]) {
                        store.setPrayed(current, day, true)
                        progress = store.progress(novena)
                        reminder.update()
                    }
                }
                // Someone who joined late has missed nothing until a first day is ticked.
                if (current.prayed.isNotEmpty() && (current.prayed.min()..minOf(day - 1, novena.days)).any { it !in current.prayed }) {
                    Text(t["screen.novena.missed"], color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
                }
                if (over) {
                    PlanButton(t["screen.novena.close"]) { stop() }
                } else {
                    PrayerReminderRow(reminder)
                    TextButton(onClick = { confirmStop = true }) { Text(t["screen.novena.stop"], color = ArticleMuted) }
                }
            }
        }
    }

    if (confirmStop) {
        AlertDialog(
            onDismissRequest = { confirmStop = false },
            title = { Text(t["screen.novena.stop"]) },
            text = { Text(t["screen.novena.stop_confirm"]) },
            confirmButton = { TextButton(onClick = { confirmStop = false; stop() }) { Text(t["screen.novena.stop"]) } },
            dismissButton = { TextButton(onClick = { confirmStop = false }) { Text(s.back) } },
        )
    }
}

@Composable
private fun NovenaStart(novena: Novena, today: LocalDate, t: ScreenText, onStart: (LocalDate) -> Unit) {
    val traditional = novena.traditionalStart(today)
    Text(
        t["screen.novena.card"], color = ArticleCream, fontFamily = FontFamily.Serif,
        fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold,
    )
    Text(t.traditionalDates(novena, today), color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
    val joinDay = (today.toEpochDays() - traditional.toEpochDays()).toInt() + 1
    if (novena.canStartAnyDay || joinDay == 1) PlanButton(t["screen.novena.start_today"]) { onStart(today) }
    if (joinDay != 1) {
        val label = if (joinDay > 1) t.filled("screen.novena.join", "n" to joinDay) else t.filled("screen.novena.start_on", "date" to t.date(traditional))
        OutlinedButton(
            onClick = { onStart(traditional) },
            border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text(label, color = ArticleGold) }
    }
}

/** One circle per day; today's has a ring, and any day up to today can be ticked. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NovenaDays(progress: NovenaProgress, today: Int, t: ScreenText, onChange: (Int, Boolean) -> Unit) {
    FlowRow {
        (1..progress.novena.days).forEach { day ->
            val prayed = day in progress.prayed
            val label = t.filled("screen.plans.day", "n" to day)
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .toggleable(value = prayed, enabled = day <= today, role = Role.Checkbox) { onChange(day, it) }
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape)
                        .background(if (prayed) ArticleGold else Color.Transparent)
                        .border(if (day == today) 2.5.dp else 1.dp, ArticleGold.copy(alpha = if (day <= today) 1f else 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (prayed) {
                        Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                    } else {
                        Text("$day", color = if (day <= today) ArticleCream else ArticleMuted, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
