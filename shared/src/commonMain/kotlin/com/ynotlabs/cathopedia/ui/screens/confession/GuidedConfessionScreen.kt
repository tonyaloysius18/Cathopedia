package com.ynotlabs.cathopedia.ui.screens.confession

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.model.PrayerDetail
import com.ynotlabs.cathopedia.ui.components.PrayerBodyText
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCalloutCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSectionLabel
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.theme.CardBorder

/**
 * What the reader has marked. It lives in memory only, on purpose: an examination of conscience
 * is never written to the database, a backup or a log, and closing the app erases it. It outlasts
 * the screen so that looking up a prayer half-way does not lose it.
 */
internal object ConfessionSession {
    /** Keys are "commandment.question". */
    val marked = mutableStateMapOf<String, Unit>()
    var step by mutableIntStateOf(0)

    fun clear() {
        marked.clear()
        step = 0
    }
}

private const val COMMANDMENTS = 10
private const val QUESTIONS = 3

/** The steps of the catechism's confession guide that happen in the confessional itself. */
private val CONFESSIONAL_STEPS = listOf("conf.4", "conf.5", "conf.6", "conf.7")

private enum class Step(val key: String, val prayerId: String?) {
    PREPARE("prepare", "before-confession"),
    EXAMINE("examine", null),
    SORROW("sorrow", "act-of-contrition"),
    CONFESS("confess", null),
    THANKS("thanks", "after-confession"),
}

@Composable
fun GuidedConfessionScreen(repository: CathopediaRepository, language: String, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val s = LocalStrings.current
    val listState = rememberLazyListState()
    val step = Step.entries[ConfessionSession.step]
    var prayer by remember(step, language) { mutableStateOf<PrayerDetail?>(null) }
    var guide by remember(language) { mutableStateOf<Map<String, String>>(emptyMap()) }

    LaunchedEffect(step, language) {
        listState.scrollToItem(0)
        prayer = step.prayerId?.let { repository.prayerDetail(it, language) }
    }
    LaunchedEffect(language) {
        guide = repository.resolveHubStrings(CONFESSIONAL_STEPS.flatMap { listOf("$it.title", "$it.body") }, language)
    }

    ArticleScaffold(
        title = t["screen.confess.title"],
        subtitle = t["screen.confess.subtitle"],
        backDescription = s.back,
        onBack = onBack,
        listState = listState,
    ) {
        item(key = "progress") { StepProgress(step, t) }
        when (step) {
            Step.PREPARE -> {
                item(key = "privacy") { ArticleIntroCard(t["screen.confess.privacy"]) }
                prayerItem(prayer)
            }
            Step.EXAMINE -> examination(t)
            Step.SORROW -> prayerItem(prayer)
            Step.CONFESS -> {
                item(key = "marked") { MarkedList(t) }
                CONFESSIONAL_STEPS.forEach { id ->
                    item(key = id) {
                        ArticleCalloutCard(
                            title = guide["$id.title"],
                            body = guide["$id.body"].orEmpty(),
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
                item(key = "note") {
                    ArticleCalloutCard(
                        title = null,
                        body = t["screen.confess.priest_note"],
                        emphasised = true,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
            Step.THANKS -> prayerItem(prayer)
        }
        item(key = "buttons") {
            StepButtons(
                t = t,
                first = step == Step.entries.first(),
                last = step == Step.entries.last(),
                onNext = {
                    if (step == Step.entries.last()) {
                        ConfessionSession.clear()
                        onBack()
                    } else {
                        ConfessionSession.step++
                    }
                },
                onPrevious = { ConfessionSession.step-- },
            )
        }
    }
}

@Composable
private fun StepProgress(step: Step, t: ScreenText) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Step.entries.forEach {
                Box(
                    Modifier.weight(1f).height(4.dp).background(
                        if (it.ordinal <= step.ordinal) ArticleGold else ArticleGold.copy(alpha = 0.22f),
                        RoundedCornerShape(2.dp),
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "${step.ordinal + 1} / ${Step.entries.size}  ·  ${t["screen.confess.step.${step.key}"]}",
            color = ArticleGold,
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun LazyListScope.prayerItem(prayer: PrayerDetail?) {
    if (prayer == null) return
    item(key = "prayer") {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = ArticleSurface,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    prayer.title,
                    color = ArticleGold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                PrayerBodyText(prayer.bodyMd, color = ArticleCream)
            }
        }
    }
}

private fun LazyListScope.examination(t: ScreenText) {
    item(key = "hint") { ArticleIntroCard(t["screen.confess.examine_hint"], Modifier.padding(bottom = 18.dp)) }
    (1..COMMANDMENTS).forEach { commandment ->
        item(key = "c$commandment") {
            Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
                ArticleSectionLabel("$commandment · ${t["screen.catechism.commandments.title.$commandment"]}")
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ArticleSurface,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        (1..QUESTIONS).forEach { question ->
                            val id = "$commandment.$question"
                            QuestionRow(t["screen.confess.q.$id"], id in ConfessionSession.marked) { checked ->
                                if (checked) ConfessionSession.marked[id] = Unit else ConfessionSession.marked.remove(id)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            // The row is the control, so a screen reader announces the sentence with its state.
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = ArticleGold,
                uncheckedColor = ArticleGold.copy(alpha = 0.7f),
                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
        Spacer(Modifier.width(12.dp))
        Text(text, color = ArticleCream, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MarkedList(t: ScreenText) {
    val marked = (1..COMMANDMENTS).flatMap { c -> (1..QUESTIONS).map { "$c.$it" } }.filter { it in ConfessionSession.marked }
    ArticleCalloutCard(
        title = t["screen.confess.list_title"],
        body = if (marked.isEmpty()) {
            t["screen.confess.list_empty"]
        } else {
            marked.joinToString("\n") { "•  ${t["screen.confess.q.$it"]}" }
        },
    )
}

@Composable
private fun StepButtons(t: ScreenText, first: Boolean, last: Boolean, onNext: () -> Unit, onPrevious: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ArticleGold,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(t[if (last) "screen.confess.finish" else "screen.confess.next"], fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        if (!first) {
            OutlinedButton(
                onClick = onPrevious,
                border = BorderStroke(1.5.dp, ArticleGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).heightIn(min = 52.dp),
            ) {
                Text(t["screen.confess.previous"], color = ArticleGold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
