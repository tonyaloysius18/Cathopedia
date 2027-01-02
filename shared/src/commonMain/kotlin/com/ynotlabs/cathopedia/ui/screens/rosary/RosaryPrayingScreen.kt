package com.ynotlabs.cathopedia.ui.screens.rosary

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.border
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.rosary.RosaryLanguages
import com.ynotlabs.cathopedia.ui.theme.RosaryMarianPanel
import com.ynotlabs.cathopedia.ui.theme.RosaryMarianCard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.data.RosarySessionRepository
import com.ynotlabs.cathopedia.liturgical.IcelTexts
import com.ynotlabs.cathopedia.liturgical.ModernCreed
import com.ynotlabs.cathopedia.model.MysteryDetail
import com.ynotlabs.cathopedia.model.MysterySet
import com.ynotlabs.cathopedia.model.PrayerDetail
import com.ynotlabs.cathopedia.model.RosarySessionState
import com.ynotlabs.cathopedia.rosary.RosarySequence
import com.ynotlabs.cathopedia.rosary.RosaryState
import com.ynotlabs.cathopedia.ui.components.APOSTLES_CREED
import com.ynotlabs.cathopedia.ui.components.CreedVersionToggle
import com.ynotlabs.cathopedia.ui.components.DarkSystemBars
import com.ynotlabs.cathopedia.ui.components.PrayerBodyText
import com.ynotlabs.cathopedia.ui.components.isDebugBuild
import com.ynotlabs.cathopedia.ui.components.prefersModernCreed
import com.ynotlabs.cathopedia.ui.components.setPrefersModernCreed
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.launch

internal object RosaryPrayingStringKeys {
    const val Next = "rosary.praying.next"
    const val Previous = "rosary.praying.previous"
    const val Finish = "rosary.praying.finish"
    const val SwipeHint = "rosary.praying.swipe_hint"
    const val Loading = "rosary.praying.loading"
    const val ViewRosary = "rosary.praying.view_rosary"
    const val BeadProgress = "rosary.praying.bead_progress"
    const val Close = "rosary.praying.close"
    const val Progress = "rosary.praying.progress"
    const val Decade = "rosary.praying.decade"
    const val DecadeProgress = "rosary.praying.decade_progress"
    const val TapHint = "rosary.praying.tap_hint"
    const val BackHint = "rosary.praying.back_hint"
    const val TextUnavailable = "rosary.praying.text_unavailable"
    const val MysteryFruit = "rosary.praying.mystery_fruit"
    const val CarouselDescription = "rosary.praying.carousel_description"
    const val BeadCross = "rosary.praying.bead.cross"
    const val BeadOurFather = "rosary.praying.bead.our_father"
    const val BeadHailMary = "rosary.praying.bead.hail_mary"
    const val BeadCenterpiece = "rosary.praying.bead.centerpiece"
    const val OverviewCurrentPrayer = "rosary.overview.current_prayer"
    const val OverviewReturnToPrayer = "rosary.overview.return_to_prayer"

    val all = setOf(
        Next,
        Previous,
        Finish,
        SwipeHint,
        Loading,
        ViewRosary,
        BeadProgress,
        RosaryStringKeys.Title,
        Close,
        Progress,
        Decade,
        DecadeProgress,
        TapHint,
        BackHint,
        TextUnavailable,
        MysteryFruit,
        CarouselDescription,
        BeadCross,
        BeadOurFather,
        BeadHailMary,
        BeadCenterpiece,
        OverviewCurrentPrayer,
        OverviewReturnToPrayer,
        "rosary.mysteries.set.joyful",
        "rosary.mysteries.set.sorrowful",
        "rosary.mysteries.set.glorious",
        "rosary.mysteries.set.luminous",
        RosaryStringKeys.DiagramDescription,
    )
}

private data class ResolvedRosaryPrayer(
    val stepIndex: Int,
    /** One per prayer on the page, in order; several where they share a bead. */
    val prayers: List<PrayerDetail?>,
    val mystery: MysteryDetail?,
    /** The Missal's Creed, where it may be shown, on the page with the Apostles' Creed. */
    val modernCreed: ModernCreed? = null,
    /** The language of these prayers, and the words "Fruit of the mystery" in it. */
    val language: String,
    val fruitLabel: String,
)

@OptIn(ExperimentalTime::class)
@Composable
internal fun RosaryPrayingScreen(
    repository: CathopediaRepository,
    sessionRepository: RosarySessionRepository,
    language: String,
    languages: RosaryLanguages,
    session: RosarySessionState,
    carouselOnLeft: Boolean,
    onClose: () -> Unit,
    onCompleted: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val debugBuild = isDebugBuild()
    val sequence = remember(session.mysterySet) { RosarySequence(session.mysterySet) }
    var state by remember(session.id) {
        mutableStateOf(
            RosaryState(
                sessionId = session.id,
                mysterySet = session.mysterySet,
                currentStepIndex = session.currentStepIndex.coerceIn(0, sequence.steps.lastIndex),
                steps = sequence.steps,
            ),
        )
    }
    var strings by remember(language) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var resolved by remember(session.id, language) { mutableStateOf<ResolvedRosaryPrayer?>(null) }
    var completing by remember(session.id) { mutableStateOf(false) }
    var showOverview by remember(session.id) { mutableStateOf(false) }
    var useModernCreed by remember { mutableStateOf(repository.prefersModernCreed()) }
    val currentContent = resolved?.takeIf { it.stepIndex == state.currentStepIndex }

    LaunchedEffect(language) {
        strings = repository.resolveHubStrings(
            RosaryPrayingStringKeys.all + MysterySet.entries.map { "rosary.mystery.${it.tag}" },
            language,
        )
    }
    // The set's five mysteries, loaded once, so the header can show the decade's
    // mystery the moment the bead changes instead of flashing the set's name while
    // each step loads.
    val mysteries = remember(session.id, language) { mutableStateMapOf<String, MysteryDetail>() }
    LaunchedEffect(state.mysterySet, language, languages) {
        for (decade in 1..5) {
            val id = "${state.mysterySet.tag}-$decade"
            val spoken = mysteryLanguage(languages.forDecade(decade, language), language)
            if (id !in mysteries) repository.mysteryDetail(id, spoken)?.let { mysteries[id] = it }
        }
    }
    LaunchedEffect(state.currentStepIndex, language) {
        resolved = null
        val current = state
        val spoken = languages.forDecade(current.currentDecade, language)
        val mysterySpoken = mysteryLanguage(spoken, language)
        val prayers = current.currentBeadPrayerSteps.map { step ->
            val slug = current.steps[step].prayerSlug
            if (slug == RosarySequence.ANNOUNCE_MYSTERY) null else repository.prayerDetail(slug, spoken)
        }
        val mystery = current.mysteryId()?.let { id -> mysteries[id] ?: repository.mysteryDetail(id, mysterySpoken) }
        val modernCreed = if (prayers.any { it?.id == APOSTLES_CREED }) IcelTexts.modernApostlesCreed(spoken, debugBuild) else null
        val fruitLabel = repository.resolveHubStrings(listOf(RosaryPrayingStringKeys.MysteryFruit), mysterySpoken)
            .values.firstOrNull().orEmpty()
        resolved = ResolvedRosaryPrayer(current.currentStepIndex, prayers, mystery, modernCreed, spoken, fruitLabel)
    }
    LaunchedEffect(state.currentStepIndex) {
        val elapsed = ((Clock.System.now().toEpochMilliseconds() - session.startedAt) / 1000).coerceAtLeast(0)
        sessionRepository.saveProgress(
            id = state.sessionId,
            currentStepIndex = state.currentStepIndex,
            decadesCompleted = state.decadesCompleted,
            durationSeconds = elapsed,
        )
    }

    fun advance() {
        if (completing) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        val next = state.advance()
        if (next != null) {
            state = next
        } else {
            completing = true
            scope.launch {
                try {
                    val elapsed = ((Clock.System.now().toEpochMilliseconds() - session.startedAt) / 1000).coerceAtLeast(0)
                    sessionRepository.complete(
                        id = state.sessionId,
                        currentStepIndex = state.steps.size,
                        decadesCompleted = 5,
                        durationSeconds = elapsed,
                    )
                    repository.recordPrayerRecited("holy-rosary")
                    onCompleted()
                } finally {
                    completing = false
                }
            }
        }
    }

    DarkSystemBars()
    // The Marian night palette of the Prayers screen's Rosary card, scoped to this screen.
    // The bead carousel reads background for its edge fades, so it follows automatically.
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = RosaryMarianCard.night,
            onBackground = RosaryMarianCard.cream,
            surface = RosaryMarianCard.night,
            onSurface = RosaryMarianCard.cream,
            onSurfaceVariant = RosaryMarianCard.muted,
            primary = RosaryMarianCard.gold,
            onPrimary = RosaryMarianCard.deep,
        ),
    ) {
    Scaffold(
        containerColor = RosaryMarianCard.night,
        topBar = {
            RosaryPrayingHeader(
                strings,
                state,
                state.mysteryId()?.let { mysteries[it] } ?: currentContent?.mystery,
                onClose = { if (!completing) onClose() },
            )
        },
        bottomBar = {
            RosaryPrayerControls(
                strings = strings,
                first = state.currentBeadPrayerSteps.first == 0,
                last = state.currentBeadPrayerSteps.last == state.steps.lastIndex,
                enabled = !completing,
                onAdvance = ::advance,
                onViewRosary = { showOverview = true },
                onBack = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    state = state.back()
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LinearProgressIndicator(
                progress = { (state.currentStepIndex + 1f) / state.steps.size },
                color = RosaryMarianCard.gold,
                trackColor = RosaryMarianCard.goldSoft.copy(alpha = 0.22f),
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(3.dp).clip(CircleShape),
            )
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                val rail: @Composable () -> Unit = {
                    RosaryBeadCarousel(
                        state = state,
                        strings = strings,
                        enabled = !completing,
                        onStateSelected = { selected ->
                            if (!completing && selected.currentStepIndex != state.currentStepIndex) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                state = selected
                            }
                        },
                        modifier = Modifier.width(92.dp).fillMaxHeight(),
                    )
                }
                if (carouselOnLeft) rail()
                PrayerPane(
                    content = PrayerPaneContent(state, currentContent),
                    appLanguage = language,
                    strings = strings,
                    useModernCreed = useModernCreed,
                    onCreedVersion = {
                        useModernCreed = it
                        repository.setPrefersModernCreed(it)
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                if (!carouselOnLeft) rail()
            }
        }
    }
    if (showOverview) {
        RosaryOverview(
            state = state,
            strings = strings,
            currentPrayerTitle = currentContent?.prayers?.firstOrNull()?.title ?: strings[RosaryPrayingStringKeys.Loading].orEmpty(),
            onClose = { showOverview = false },
        )
    }
    }
}

/** The mysteries have no Latin text, so a Latin decade names its mystery in the app's language. */
private fun mysteryLanguage(spoken: String, appLanguage: String): String = if (spoken == "la") appLanguage else spoken

/** The mystery the current step belongs to, or null before the first decade. */
private fun RosaryState.mysteryId(): String? =
    currentStep.mysteryId ?: currentDecade?.let { "${mysterySet.tag}-$it" }

@Composable
private fun RosaryPrayingHeader(
    strings: Map<String, String>,
    state: RosaryState,
    mystery: MysteryDetail?,
    onClose: () -> Unit,
) {
    val decade = state.currentDecade
    val detail = strings[if (decade != null) RosaryPrayingStringKeys.DecadeProgress else RosaryPrayingStringKeys.Progress]
        .orEmpty()
        .replace("{ordinal}", decade?.toString().orEmpty())
        .replace("{current}", (state.currentStepIndex + 1).toString())
        .replace("{total}", state.steps.size.toString())
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = RosaryMarianCard.night),
        title = {
            Column {
                Text(
                    mystery?.title ?: mysterySetName(state.mysterySet, strings),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    color = RosaryMarianCard.gold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(detail, style = MaterialTheme.typography.labelMedium, color = RosaryMarianCard.muted)
            }
        },
        actions = {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = strings[RosaryPrayingStringKeys.Close].orEmpty(),
                    tint = RosaryMarianCard.cream,
                )
            }
        },
    )
}

private data class PrayerPaneContent(val state: RosaryState, val resolved: ResolvedRosaryPrayer?)

@Composable
private fun PrayerPane(
    content: PrayerPaneContent,
    appLanguage: String,
    strings: Map<String, String>,
    useModernCreed: Boolean,
    onCreedVersion: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = content,
        label = "rosaryPrayer",
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) { page ->
        key(page.state.currentStepIndex) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 16.dp),
            ) {
              RosaryMarianPanel(padding = 20.dp) {
               Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val mystery = page.resolved?.mystery
                val announcing = page.state.currentStep.prayerSlug == RosarySequence.ANNOUNCE_MYSTERY
                // The announcement has no Latin text: see mysteryLanguage.
                val shownLanguage = page.resolved?.language?.let { if (announcing) mysteryLanguage(it, appLanguage) else it }
                shownLanguage?.takeIf { it != appLanguage }?.let { spoken ->
                    Text(
                        AppLanguages.labelFor(spoken, LocalStrings.current),
                        style = MaterialTheme.typography.labelMedium,
                        color = RosaryMarianCard.muted,
                    )
                }
                val beadNumber = page.state.currentNode?.indexInDecade
                if (beadNumber != null) {
                    Text(
                        strings[RosaryPrayingStringKeys.BeadProgress].orEmpty()
                            .replace("{current}", beadNumber.toString()).replace("{total}", "10"),
                        style = MaterialTheme.typography.labelLarge,
                        color = RosaryMarianCard.gold,
                    )
                }
                if (!announcing && page.state.currentStep.mysteryId != null && mystery != null) {
                    RosaryMysteryPrayerHeader(
                        mystery = mystery,
                        fruitLabel = page.resolved.fruitLabel,
                    )
                }
                when {
                    announcing && page.resolved != null -> {
                        // The medal at the start of the loop: announce the first mystery.
                        Text(
                            strings[RosaryPrayingStringKeys.Decade].orEmpty()
                                .replace("{ordinal}", page.state.currentDecade?.toString().orEmpty()),
                            style = MaterialTheme.typography.labelLarge,
                            color = RosaryMarianCard.gold,
                        )
                        Text(
                            mystery?.title.orEmpty(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold,
                            color = RosaryMarianCard.cream,
                        )
                        Box(
                            Modifier.width(40.dp).height(2.dp).clip(CircleShape)
                                .background(RosaryMarianCard.gold.copy(alpha = 0.7f)),
                        )
                        mystery?.scriptureRef?.let {
                            Text(it, style = MaterialTheme.typography.titleSmall, color = RosaryMarianCard.muted)
                        }
                        mystery?.let {
                            Text(
                                page.resolved.fruitLabel.replace("{fruit}", it.fruit),
                                style = MaterialTheme.typography.bodyLarge,
                                color = RosaryMarianCard.gold,
                            )
                        }
                        mystery?.meditation?.takeIf { it.isNotBlank() }?.let {
                            PrayerBodyText(bodyMd = it, color = RosaryMarianCard.cream)
                        }
                    }
                    page.resolved == null -> {
                        Text(
                            strings[RosaryPrayingStringKeys.Loading].orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    else -> page.resolved.prayers.forEachIndexed { index, prayer ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = RosaryMarianCard.goldSoft.copy(alpha = 0.3f),
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                        RosaryPrayerText(
                            prayer = prayer,
                            strings = strings,
                            modernCreed = page.resolved.modernCreed.takeIf { prayer?.id == APOSTLES_CREED },
                            useModernCreed = useModernCreed,
                            onCreedVersion = onCreedVersion,
                        )
                    }
                }
               }
              }
            }
        }
    }
}

/** One prayer's title and text; laid out by the enclosing column. */
@Composable
private fun RosaryPrayerText(
    prayer: PrayerDetail?,
    strings: Map<String, String>,
    modernCreed: ModernCreed?,
    useModernCreed: Boolean,
    onCreedVersion: (Boolean) -> Unit,
) {
    Text(
        prayer?.title.orEmpty(),
        style = MaterialTheme.typography.headlineSmall,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        color = RosaryMarianCard.cream,
    )
    Box(
        Modifier.width(40.dp).height(2.dp).clip(CircleShape)
            .background(RosaryMarianCard.gold.copy(alpha = 0.7f)),
    )
    if (modernCreed != null) {
        CreedVersionToggle(
            modern = useModernCreed,
            onChange = onCreedVersion,
            accent = RosaryMarianCard.gold,
            selectedColor = RosaryMarianCard.cream,
            mutedColor = RosaryMarianCard.muted,
        )
    }
    val shownCreed = modernCreed?.takeIf { useModernCreed }
    val body = shownCreed?.body ?: prayer?.bodyMd
    if (!body.isNullOrBlank()) {
        PrayerBodyText(bodyMd = body, color = RosaryMarianCard.cream)
        shownCreed?.let {
            Text(it.credit, style = MaterialTheme.typography.labelSmall, color = RosaryMarianCard.muted)
        }
    } else {
        Text(
            strings[RosaryPrayingStringKeys.TextUnavailable].orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RosaryPrayerControls(
    strings: Map<String, String>,
    first: Boolean,
    last: Boolean,
    enabled: Boolean,
    onAdvance: () -> Unit,
    onBack: () -> Unit,
    onViewRosary: () -> Unit,
) {
    Surface(color = RosaryMarianCard.nightRaised) {
        Column(
            Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    strings[RosaryPrayingStringKeys.SwipeHint].orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = RosaryMarianCard.muted,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onViewRosary,
                    enabled = enabled,
                    colors = ButtonDefaults.textButtonColors(contentColor = RosaryMarianCard.gold),
                ) {
                    Text(strings[RosaryPrayingStringKeys.ViewRosary].orEmpty())
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onBack,
                    enabled = enabled && !first,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(
                        1.5.dp,
                        RosaryMarianCard.goldSoft.copy(alpha = if (enabled && !first) 0.8f else 0.3f),
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = RosaryMarianCard.cream,
                        disabledContentColor = RosaryMarianCard.cream.copy(alpha = 0.35f),
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Text(strings[RosaryPrayingStringKeys.Previous].orEmpty())
                }
                val pill = RoundedCornerShape(26.dp)
                Button(
                    onClick = onAdvance,
                    enabled = enabled,
                    shape = pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = RosaryMarianCard.deep,
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = RosaryMarianCard.deep.copy(alpha = 0.6f),
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1.5f)
                        .clip(pill)
                        .background(RosaryMarianCard.goldMetal)
                        .border(1.dp, RosaryMarianCard.goldRim.copy(alpha = 0.7f), pill)
                        .heightIn(min = 52.dp),
                ) {
                    Text(strings[if (last) RosaryPrayingStringKeys.Finish else RosaryPrayingStringKeys.Next].orEmpty())
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}
