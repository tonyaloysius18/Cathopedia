package com.ynotlabs.cathopedia.ui.screens.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.quiz.MonthlyQuizSet
import com.ynotlabs.cathopedia.quiz.MonthlyQuizzes
import com.ynotlabs.cathopedia.quiz.QuizBuilder
import com.ynotlabs.cathopedia.quiz.QuizQuestion
import com.ynotlabs.cathopedia.quiz.QuizScores
import com.ynotlabs.cathopedia.quiz.QuizTopic
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.LocalIsDarkTheme
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlin.random.Random

private fun ScreenText.filled(key: String, vararg pairs: Pair<String, Any>): String =
    pairs.fold(this[key]) { text, (name, value) -> text.replace("{$name}", value.toString()) }

// Right and wrong keep their own colours whatever the day's liturgical accent, and always come
// with an icon and words, so colour is never the only sign.
private val Right: Color @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF7FD6A0) else Color(0xFF1E6B3C)
private val Wrong: Color @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFF2A199) else Color(0xFFA32A20)

@Composable
fun QuizHomeScreen(
    repository: CathopediaRepository,
    language: String,
    onOpenTopic: (QuizTopic) -> Unit,
    onOpenMonthly: (String) -> Unit,
    onBack: () -> Unit,
) {
    val t = LocalScreenText.current
    val scores = remember(repository) { QuizScores(repository) }
    LaunchedEffect(Unit) { MonthlyQuizzes.load(repository) }
    val monthly = MonthlyQuizzes.sets(language)
    ArticleScaffold(
        title = t["screen.quiz.title"],
        subtitle = t["screen.quiz.subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
    ) {
        items(QuizTopic.entries, key = { it.id }) { topic ->
            TopicCard(
                title = t["screen.quiz.topic.${topic.id}"],
                detail = null,
                best = scores.best(topic),
                total = QuizBuilder.QUESTIONS,
                onClick = { onOpenTopic(topic) },
            )
        }
        if (monthly.isNotEmpty()) {
            item(key = "monthly_header") {
                Text(
                    t["screen.quiz.monthly.header"].uppercase(), color = ArticleGold, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 28.dp, bottom = 2.dp).semantics { heading() },
                )
            }
            items(monthly, key = { "monthly-" + it.id }) { set ->
                val routeId = MonthlyQuizzes.ROUTE_PREFIX + set.id
                TopicCard(
                    title = monthlyTitle(set, language, t),
                    detail = set.source(language).ifBlank { null },
                    best = scores.best(routeId),
                    total = set.playable(language).size,
                    onClick = { onOpenMonthly(routeId) },
                )
            }
        }
    }
}

/** The set's own title, or "January 2027". */
private fun monthlyTitle(set: MonthlyQuizSet, language: String, t: ScreenText): String =
    set.title(language).ifBlank {
        val m = set.monthNumber
        if (m == null) set.month else "${t["screen.saints.month.$m"]} ${set.year ?: ""}".trim()
    }

@Composable
private fun TopicCard(title: String, detail: String?, best: Int?, total: Int, onClick: () -> Unit) {
    val t = LocalScreenText.current
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(
            Modifier.clickable(role = Role.Button, onClick = onClick).heightIn(min = 76.dp).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title, color = ArticleCream, fontFamily = FontFamily.Serif,
                    fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold,
                )
                if (detail != null) {
                    Text(detail, color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp, fontStyle = FontStyle.Italic)
                }
                Text(
                    if (best == null) t.filled("screen.quiz.new", "total" to total)
                    else t.filled("screen.quiz.best", "n" to best, "total" to total),
                    color = if (best == null) ArticleMuted else ArticleGold, fontSize = 13.sp,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = ArticleMuted)
        }
    }
}

@Composable
fun QuizScreen(topicId: String, repository: CathopediaRepository, language: String, onBack: () -> Unit) {
    val topic = QuizTopic.byId(topicId)
    val setId = topicId.removePrefix(MonthlyQuizzes.ROUTE_PREFIX).takeIf { topicId.startsWith(MonthlyQuizzes.ROUTE_PREFIX) }
    if (topic == null && setId == null) return
    val t = LocalScreenText.current
    val s = LocalStrings.current
    val listState = rememberLazyListState()
    var round by remember { mutableIntStateOf(0) }
    var questions by remember(round) { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var position by remember(round) { mutableIntStateOf(0) }
    var score by remember(round) { mutableIntStateOf(0) }
    var picked by remember(round, position) { mutableStateOf<Int?>(null) }
    LaunchedEffect(round, language) {
        questions = if (topic != null) QuizBuilder(repository, language, t).build(topic)
        else {
            MonthlyQuizzes.load(repository)
            MonthlyQuizzes.set(setId!!)?.playable(language).orEmpty().map { it.toQuestion(language, Random.Default) }
        }
    }
    LaunchedEffect(round, position) { listState.scrollToItem(0) }

    val title = if (topic != null) t["screen.quiz.topic.${topic.id}"]
    else MonthlyQuizzes.set(setId!!)?.let { monthlyTitle(it, language, t) } ?: t["screen.quiz.monthly.header"]
    val question = questions.getOrNull(position)
    val finished = questions.isNotEmpty() && position == questions.size
    LaunchedEffect(finished) { if (finished) QuizScores(repository).record(topicId, score) }

    ArticleScaffold(
        title = title,
        subtitle = if (question == null) t["screen.quiz.title"]
        else t.filled("screen.quiz.question_of", "n" to position + 1, "total" to questions.size),
        backDescription = s.back,
        onBack = onBack,
        listState = listState,
    ) {
        if (finished) {
            item(key = "score") { Score(score, questions.size, t, onAgain = { round++ }, onOther = onBack) }
            return@ArticleScaffold
        }
        if (question == null) return@ArticleScaffold
        item(key = "progress") { StepBar(position, questions.size) }
        item(key = "question") { QuestionCard(question) }
        itemsIndexed(question.options, key = { i, _ -> "$position-$i" }) { i, option ->
            OptionRow(
                text = option,
                state = when {
                    picked == null -> null
                    i == question.answer -> true
                    i == picked -> false
                    else -> null
                },
                enabled = picked == null,
                rightLabel = t["screen.quiz.correct"],
                wrongLabel = t.filled("screen.quiz.wrong", "answer" to question.options[question.answer]),
            ) {
                picked = i
                if (i == question.answer) score++
            }
        }
        if (picked != null) {
            item(key = "verdict") {
                FactBanner(
                    right = picked == question.answer,
                    verdict = if (picked == question.answer) t["screen.quiz.correct"]
                    else t.filled("screen.quiz.wrong", "answer" to question.options[question.answer]),
                    fact = question.fact,
                )
                QuizButton(
                    t[if (position == questions.lastIndex) "screen.quiz.results" else "screen.quiz.next"],
                    Modifier.padding(top = 14.dp),
                ) { position++ }
            }
        }
    }
}

/** One segment per question: gold for those answered and the one on screen. */
@Composable
private fun StepBar(position: Int, total: Int) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(total) { i ->
            Box(
                Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                    .background(if (i <= position) ArticleGold else ArticleGold.copy(alpha = 0.2f)),
            )
        }
    }
}

/** A round-headed frame, like a church window. */
private val ArchShape = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 6, bottomEndPercent = 6)

@Composable
private fun QuestionCard(question: QuizQuestion) {
    Column(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val painter = question.image?.let { themedPainter(it) } ?: question.asset?.let { com.ynotlabs.cathopedia.ui.hubAssetPainter(it) }
        if (painter != null) {
            Box(
                Modifier.width(200.dp).aspectRatio(0.8f)
                    .border(BorderStroke(2.dp, ArticleGold), ArchShape)
                    .padding(5.dp)
                    .border(BorderStroke(1.dp, ArticleGold.copy(alpha = 0.45f)), ArchShape)
                    .clip(ArchShape)
                    .background(ArticleSurface),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Image(
                    painter = painter,
                    // Names nothing: the name is the question.
                    contentDescription = null,
                    contentScale = if (question.asset != null) ContentScale.Fit else ContentScale.Crop,
                    alignment = if (question.asset != null) Alignment.Center else Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize().padding(if (question.asset != null) 22.dp else 0.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        Text(
            question.text, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 22.sp, lineHeight = 29.sp,
            fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
        )
    }
}

/** What the reader got, with a line from the app about the answer when there is one. */
@Composable
private fun FactBanner(right: Boolean, verdict: String, fact: String?) {
    val accent = if (right) Right else Wrong
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Icon(if (right) Icons.Default.Check else Icons.Default.Close, null, tint = accent, modifier = Modifier.padding(top = 1.dp).size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(verdict, color = accent, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold)
                if (fact != null) {
                    Text(fact, color = ArticleCream, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

/** [state]: true for the right answer, false for a wrong pick, null for neither. */
@Composable
private fun OptionRow(text: String, state: Boolean?, enabled: Boolean, rightLabel: String, wrongLabel: String, onClick: () -> Unit) {
    val accent = when (state) {
        true -> Right
        false -> Wrong
        null -> CardBorder
    }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        shape = RoundedCornerShape(percent = 50),
        color = if (state == null) ArticleSurface else accent.copy(alpha = 0.16f),
        border = if (state == null) BorderStroke(1.dp, ArticleGold.copy(alpha = 0.55f)) else BorderStroke(2.dp, accent),
    ) {
        Row(
            Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick).heightIn(min = 56.dp)
                .padding(start = 24.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, color = ArticleCream, fontSize = 17.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
            if (state != null) {
                Spacer(Modifier.width(10.dp))
                Icon(
                    if (state) Icons.Default.Check else Icons.Default.Close, null, tint = accent,
                    modifier = Modifier.semantics { contentDescription = if (state) rightLabel else wrongLabel },
                )
            }
        }
    }
}

@Composable
private fun Score(score: Int, total: Int, t: ScreenText, onAgain: () -> Unit, onOther: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            t.filled("screen.quiz.score", "n" to score, "total" to total), color = ArticleGold,
            fontFamily = FontFamily.Serif, fontSize = 44.sp, lineHeight = 52.sp, fontWeight = FontWeight.SemiBold,
        )
        Text(
            t["screen.quiz.score." + when {
                score * 10 >= total * 8 -> "high"
                score * 10 >= total * 5 -> "mid"
                else -> "low"
            }],
            color = ArticleCream, fontSize = 17.sp, lineHeight = 24.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp, bottom = 26.dp),
        )
        QuizButton(t["screen.quiz.again"], onClick = onAgain)
        TextButton(onClick = onOther, modifier = Modifier.padding(top = 6.dp).heightIn(min = 48.dp)) {
            Text(t["screen.quiz.other"], color = ArticleGold)
        }
    }
}

@Composable
private fun QuizButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ArticleGold, contentColor = MaterialTheme.colorScheme.onPrimary),
    ) { Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
}
