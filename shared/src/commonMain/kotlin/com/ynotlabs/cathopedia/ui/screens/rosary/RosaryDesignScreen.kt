package com.ynotlabs.cathopedia.ui.screens.rosary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.back_arrow_blue
import com.ynotlabs.cathopedia.rosary.BeadKind
import com.ynotlabs.cathopedia.rosary.HailMaryBead
import com.ynotlabs.cathopedia.rosary.OurFatherBead
import com.ynotlabs.cathopedia.rosary.ROSARY_PREVIEW_ASPECT
import com.ynotlabs.cathopedia.rosary.RosaryBead
import com.ynotlabs.cathopedia.rosary.RosaryChain
import com.ynotlabs.cathopedia.rosary.RosaryCrucifix
import com.ynotlabs.cathopedia.rosary.RosaryDesign
import com.ynotlabs.cathopedia.rosary.RosaryDesignPage
import com.ynotlabs.cathopedia.rosary.RosaryLanguages
import com.ynotlabs.cathopedia.rosary.RosaryMedal
import com.ynotlabs.cathopedia.rosary.RosaryPreset
import com.ynotlabs.cathopedia.rosary.rosaryDesignPages
import com.ynotlabs.cathopedia.rosary.rosaryPreviewLayout
import com.ynotlabs.cathopedia.rosary.rosaryPreviewLinks
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.components.DarkSystemBars
import com.ynotlabs.cathopedia.ui.components.LocalRosaryDesign
import com.ynotlabs.cathopedia.ui.components.RosaryComposition
import com.ynotlabs.cathopedia.ui.components.beadPainter
import com.ynotlabs.cathopedia.ui.components.drawRosaryChain
import com.ynotlabs.cathopedia.ui.components.rosaryChainLook
import com.ynotlabs.cathopedia.ui.theme.RosaryMarianCard
import com.ynotlabs.cathopedia.ui.theme.RosaryMarianPanel
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

internal object RosaryDesignStringKeys {
    const val Title = "rosary.design.title"
    const val Subtitle = "rosary.design.subtitle"
    const val Design = "rosary.design.tab.design"
    const val Reset = "rosary.design.reset"
    const val Languages = "rosary.design.languages"
    const val PrayerLanguage = "rosary.design.prayer_language"
    const val AppLanguage = "rosary.design.app_language"
    const val PerDecade = "rosary.design.per_decade"
    const val PerDecadeHint = "rosary.design.per_decade_hint"

    fun material(tag: String) = "rosary.design.material.$tag"

    val all: Set<String> = buildSet {
        addAll(listOf(Title, Subtitle, Design, Reset, Languages, PrayerLanguage, AppLanguage, PerDecade, PerDecadeHint))
        add(RosaryPrayingStringKeys.Decade)
        DesignPart.entries.forEach { add(it.nameKey); add(it.tabKey) }
        RosaryPreset.entries.forEach { add(it.nameKey) }
        HailMaryBead.entries.forEach { add(material(it.tag)) }
        OurFatherBead.entries.forEach { add(material(it.tag)) }
        RosaryCrucifix.entries.forEach { add(material(it.nameTag)) }
        RosaryMedal.entries.forEach { add(material(it.nameTag)) }
        RosaryChain.entries.forEach { add(material(it.tag)) }
    }
}

/** [tabKey] is the short name under the part's picture. */
internal enum class DesignPart(val kind: BeadKind?, val nameKey: String, val tabKey: String = nameKey) {
    HAIL_MARY(BeadKind.HAIL_MARY, "rosary.design.part.hail_mary", "rosary.design.tab.hail_mary"),
    OUR_FATHER(BeadKind.OUR_FATHER, "rosary.design.part.our_father", "rosary.design.tab.our_father"),
    MEDAL(BeadKind.CENTERPIECE, "rosary.design.part.medal"),
    CRUCIFIX(BeadKind.CROSS, "rosary.design.part.crucifix", "rosary.design.tab.crucifix"),
    CHAIN(null, "rosary.design.part.chain"),
}

/** One choice for a part of the Rosary: its material, and the whole design once it is chosen. */
private data class DesignChoice(val nameTag: String, val design: RosaryDesign)

private fun DesignPart.choices(design: RosaryDesign): List<DesignChoice> = when (this) {
    DesignPart.HAIL_MARY -> HailMaryBead.entries.map { DesignChoice(it.tag, design.copy(hailMary = it)) }
    DesignPart.OUR_FATHER -> OurFatherBead.entries.map { DesignChoice(it.tag, design.copy(ourFather = it)) }
    DesignPart.CRUCIFIX -> RosaryCrucifix.entries.map { DesignChoice(it.nameTag, design.copy(crucifix = it)) }
    DesignPart.MEDAL -> RosaryMedal.entries.map { DesignChoice(it.nameTag, design.copy(medal = it)) }
    DesignPart.CHAIN -> RosaryChain.entries.map { DesignChoice(it.tag, design.copy(chain = it)) }
}

/** One decade of the user's Rosary with its medal and crucifix. */
@Composable
internal fun RosaryPreview(modifier: Modifier = Modifier, design: RosaryDesign = LocalRosaryDesign.current) {
    CompositionLocalProvider(LocalRosaryDesign provides design) {
        RosaryComposition(modifier, rosaryPreviewLayout, aspectRatio = ROSARY_PREVIEW_ASPECT, links = rosaryPreviewLinks)
    }
}

/** Opens [RosaryDesignScreen] from the Rosary's first page. */
@Composable
internal fun MyRosaryCard(strings: Map<String, String>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, RosaryMarianCard.goldSoft.copy(alpha = 0.52f)),
    ) {
        Row(
            modifier = Modifier.background(RosaryMarianCard.gradient).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RosaryPreview(Modifier.width(44.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    strings[RosaryDesignStringKeys.Title].orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    color = RosaryMarianCard.gold,
                )
                Text(
                    strings[RosaryDesignStringKeys.Subtitle].orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RosaryMarianCard.cream.copy(alpha = 0.9f),
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = RosaryMarianCard.gold)
        }
    }
}

/**
 * My Rosary, in two tabs: the design (a carousel of the user's own and the ready-made Rosaries, over a
 * tray with the choices for the part tapped) and the languages to pray in.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
internal fun RosaryDesignScreen(
    strings: Map<String, String>,
    language: String,
    design: RosaryDesign,
    ownDesign: RosaryDesign?,
    languages: RosaryLanguages,
    /** A ready-made design, or the user's own again. */
    onDesignChange: (RosaryDesign) -> Unit,
    /** The user changed a part. */
    onOwnDesignChange: (RosaryDesign) -> Unit,
    onLanguagesChange: (RosaryLanguages) -> Unit,
    onBack: () -> Unit,
) {
    fun text(key: String) = strings[key].orEmpty()
    var part by remember { mutableStateOf(DesignPart.HAIL_MARY) }
    var showLanguages by remember { mutableStateOf(false) }
    BackHandler(enabled = true, onBack = onBack)
    DarkSystemBars()
    Scaffold(
        containerColor = RosaryMarianCard.night,
        contentColor = RosaryMarianCard.cream,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text(RosaryDesignStringKeys.Title),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        color = RosaryMarianCard.cream,
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = RosaryMarianCard.night),
                navigationIcon = {
                    CathopediaBackButton(
                        onClick = onBack,
                        contentDescription = text(RosaryStringKeys.Back),
                        icon = Res.drawable.back_arrow_blue,
                    )
                },
                actions = {
                    if (!showLanguages && design != RosaryDesign()) {
                        TextButton(onClick = { onDesignChange(RosaryDesign()) }) {
                            Text(text(RosaryDesignStringKeys.Reset), color = RosaryMarianCard.gold)
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTabs(text(RosaryDesignStringKeys.Design), text(RosaryDesignStringKeys.Languages), showLanguages) { showLanguages = it }
            if (!showLanguages) {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val carousel: @Composable (Modifier) -> Unit = {
                        DesignCarousel(strings, design, ownDesign, part, { part = it }, onDesignChange, it)
                    }
                    // Side by side where there is no height for the one above the other.
                    if (maxWidth > maxHeight) {
                        Row(Modifier.fillMaxSize()) {
                            carousel(Modifier.weight(1f).navigationBarsPadding())
                            PartTray(strings, design, part, { part = it }, onOwnDesignChange, Modifier.weight(1f).fillMaxHeight(), lowHeight = true)
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            carousel(Modifier.weight(1f))
                            PartTray(strings, design, part, { part = it }, onOwnDesignChange)
                        }
                    }
                }
            } else Column(
                Modifier.weight(1f).widthIn(max = 640.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(vertical = 18.dp),
            ) {
                RosaryMarianPanel(Modifier.padding(horizontal = 20.dp), padding = 0.dp) {
                    LanguageRow(text(RosaryDesignStringKeys.PrayerLanguage), languages.main, language, strings) {
                        onLanguagesChange(languages.copy(main = it))
                    }
                    RowLine()
                    Row(
                        Modifier.fillMaxWidth()
                            .toggleable(languages.perDecade, role = Role.Switch) { onLanguagesChange(languages.withPerDecade(it)) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text(RosaryDesignStringKeys.PerDecade),
                                style = MaterialTheme.typography.bodyLarge,
                                color = RosaryMarianCard.cream,
                            )
                            Text(
                                text(RosaryDesignStringKeys.PerDecadeHint),
                                style = MaterialTheme.typography.bodySmall,
                                color = RosaryMarianCard.muted,
                            )
                        }
                        Switch(
                            checked = languages.perDecade,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = RosaryMarianCard.deep,
                                checkedTrackColor = RosaryMarianCard.gold,
                                uncheckedThumbColor = RosaryMarianCard.muted,
                                uncheckedTrackColor = RosaryMarianCard.night,
                                uncheckedBorderColor = RosaryMarianCard.muted,
                            ),
                        )
                    }
                    languages.decades.forEachIndexed { index, chosen ->
                        RowLine()
                        LanguageRow(
                            text(RosaryPrayingStringKeys.Decade).replace("{ordinal}", (index + 1).toString()),
                            chosen, language, strings,
                        ) { onLanguagesChange(languages.withDecade(index + 1, it)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowLine() = HorizontalDivider(color = RosaryMarianCard.goldSoft.copy(alpha = 0.25f))

/** Design or languages. */
@Composable
private fun ScreenTabs(design: String, languages: String, showLanguages: Boolean, onShowLanguages: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
            .border(1.dp, RosaryMarianCard.gold.copy(alpha = 0.55f), shape).padding(3.dp)
            .selectableGroup(),
    ) {
        listOf(design to false, languages to true).forEach { (label, value) ->
            val selected = showLanguages == value
            Box(
                Modifier.weight(1f).clip(shape)
                    .background(if (selected) RosaryMarianCard.gold else Color.Transparent)
                    .selectable(selected, role = Role.Tab) { onShowLanguages(value) }
                    .heightIn(min = 42.dp).padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) RosaryMarianCard.deep else RosaryMarianCard.cream,
                )
            }
        }
    }
}

/**
 * The user's own design and the ready-made ones, side by side. The card it comes to rest on is the one in
 * use. Tapping a part of its Rosary opens that part in the tray.
 */
@Composable
private fun DesignCarousel(
    strings: Map<String, String>,
    design: RosaryDesign,
    ownDesign: RosaryDesign?,
    part: DesignPart,
    onPart: (DesignPart) -> Unit,
    onDesignChange: (RosaryDesign) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = remember(ownDesign) { rosaryDesignPages(ownDesign) }
    val pager = rememberPagerState(pages.indexOfFirst { it.design == design }.coerceAtLeast(0)) { pages.size }
    val latestPages by rememberUpdatedState(pages)
    val latestDesign by rememberUpdatedState(design)
    val latestOnChange by rememberUpdatedState(onDesignChange)
    val scope = rememberCoroutineScope()
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.drop(1).collect { index ->
            val resting = latestPages.getOrNull(index)?.design ?: return@collect
            if (resting != latestDesign) latestOnChange(resting)
        }
    }
    // A changed part makes the design the user's own, which has its own card; Reset goes to the original's.
    LaunchedEffect(design, pages) {
        if (pages.getOrNull(pager.settledPage)?.design != design) {
            pages.indexOfFirst { it.design == design }.takeIf { it >= 0 }?.let { pager.scrollToPage(it) }
        }
    }
    BoxWithConstraints(modifier) {
        val cardHeight = maxHeight - 62.dp
        // As wide as the Rosary needs, with the neighbours showing on both sides.
        val cardWidth = ((cardHeight - 28.dp) * ROSARY_PREVIEW_ASPECT + 44.dp).coerceIn(120.dp, maxWidth * 0.6f)
        Column(Modifier.fillMaxSize().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalPager(
                pager,
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = (this@BoxWithConstraints.maxWidth - cardWidth) / 2),
                pageSpacing = 4.dp,
                beyondViewportPageCount = 1,
            ) { index ->
                val page = pages[index]
                DesignCard(
                    page.design,
                    name = page.label(strings),
                    part = part.takeIf { index == pager.currentPage },
                    onTap = { tapped -> if (index == pager.currentPage) onPart(tapped) else scope.launch { pager.animateScrollToPage(index) } },
                    modifier = Modifier.graphicsLayer {
                        val offset = (pager.currentPage - index) + pager.currentPageOffsetFraction
                        val away = abs(offset).coerceAtMost(1f)
                        val scale = 1f - 0.16f * away
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - 0.35f * away
                        // Closes the gap that the smaller size leaves.
                        translationX = size.width * 0.08f * offset.coerceIn(-1f, 1f)
                    },
                )
            }
            Text(
                pages.getOrNull(pager.currentPage)?.label(strings).orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                color = RosaryMarianCard.gold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp).clearAndSetSemantics {},
            )
            Row(Modifier.padding(top = 7.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                pages.indices.forEach { index ->
                    val current = index == pager.currentPage
                    Box(
                        Modifier.size(width = if (current) 14.dp else 5.dp, height = 5.dp).clip(RoundedCornerShape(50))
                            .background(if (current) RosaryMarianCard.gold else RosaryMarianCard.cream.copy(alpha = 0.28f)),
                    )
                }
            }
        }
    }
}

private fun RosaryDesignPage.label(strings: Map<String, String>): String =
    strings[nameKey ?: RosaryDesignStringKeys.Title].orEmpty()

/** A whole design; the chosen [part] is ringed on the card in the middle. */
@Composable
private fun DesignCard(
    design: RosaryDesign,
    name: String,
    part: DesignPart?,
    onTap: (DesignPart) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val latestOnTap by rememberUpdatedState(onTap)
    Box(
        modifier.fillMaxSize().clip(shape)
            .background(RosaryMarianCard.verticalGradient)
            .border(
                if (part != null) 2.dp else 1.dp,
                if (part != null) RosaryMarianCard.gold else RosaryMarianCard.goldSoft.copy(alpha = 0.4f),
                shape,
            )
            .semantics { contentDescription = name }
            .padding(vertical = 14.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.aspectRatio(ROSARY_PREVIEW_ASPECT, matchHeightConstraintsFirst = true)
                .pointerInput(Unit) { detectTapGestures { latestOnTap(partAt(it.x / size.width, it.y / size.height)) } },
        ) {
            RosaryPreview(Modifier.fillMaxSize(), design)
            Canvas(Modifier.fillMaxSize()) {
                if (part?.kind == null) return@Canvas
                rosaryPreviewLayout.filter { it.kind == part.kind }.forEach { bead ->
                    drawCircle(
                        RosaryMarianCard.goldRim,
                        // Ten beads are ringed more closely than a single part.
                        radius = bead.radius * size.width + (if (bead.kind == BeadKind.HAIL_MARY) 0.5.dp else 3.dp).toPx(),
                        center = Offset(bead.x * size.width, bead.y * size.height),
                        style = Stroke(1.5.dp.toPx()),
                    )
                }
            }
        }
    }
}

/** The part of the preview at a point given in fractions of it: a bead close by, or else the chain. */
internal fun partAt(x: Float, y: Float): DesignPart {
    fun distance(bead: RosaryBead) = hypot(bead.x - x, (bead.y - y) / ROSARY_PREVIEW_ASPECT)
    val nearest = rosaryPreviewLayout.minBy { distance(it) - it.radius }
    return if (distance(nearest) <= nearest.radius + 0.02f) DesignPart.entries.first { it.kind == nearest.kind } else DesignPart.CHAIN
}

/** The choices for one part, and below them the parts. */
@Composable
private fun PartTray(
    strings: Map<String, String>,
    design: RosaryDesign,
    part: DesignPart,
    onPart: (DesignPart) -> Unit,
    onOwnDesignChange: (RosaryDesign) -> Unit,
    modifier: Modifier = Modifier,
    /** Leaves out the names under the parts; the heading has the chosen one. */
    lowHeight: Boolean = false,
) {
    fun text(key: String) = strings[key].orEmpty()
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val choices = part.choices(design)
    Column(
        modifier.fillMaxWidth().clip(shape).background(RosaryMarianCard.verticalGradient)
            .border(1.dp, RosaryMarianCard.gold.copy(alpha = 0.45f), shape)
            .navigationBarsPadding().padding(top = if (lowHeight) 10.dp else 16.dp, bottom = if (lowHeight) 4.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (lowHeight) 8.dp else 12.dp, Alignment.Bottom),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text(part.nameKey),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                color = RosaryMarianCard.gold,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Text("${choices.indexOfFirst { it.design == design } + 1} / ${choices.size}", style = MaterialTheme.typography.bodySmall, color = RosaryMarianCard.muted)
        }
        // Each part has its own row, opened with the chosen material as the second tile.
        key(part) {
            val chosen = choices.indexOfFirst { it.design == design }
            val row = rememberLazyListState((chosen - 1).coerceAtLeast(0))
            // Another design may have brought a material that is out of view.
            LaunchedEffect(chosen) {
                val seen = row.layoutInfo.visibleItemsInfo
                if (seen.isNotEmpty() && seen.none { it.index == chosen }) row.animateScrollToItem((chosen - 1).coerceAtLeast(0))
            }
            LazyRow(
                Modifier.fillMaxWidth(),
                state = row,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(choices) { choice ->
                    ChoiceTile(
                        label = text(RosaryDesignStringKeys.material(choice.nameTag)),
                        selected = choice.design == design,
                        onClick = { onOwnDesignChange(choice.design) },
                        modifier = Modifier.width(96.dp),
                    ) { PartArt(part, choice.design) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DesignPart.entries.forEach { PartTab(it, design, text(it.tabKey), it == part, !lowHeight, Modifier.weight(1f)) { onPart(it) } }
        }
    }
}

@Composable
private fun PartTab(
    part: DesignPart,
    design: RosaryDesign,
    label: String,
    selected: Boolean,
    showLabel: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.clip(shape)
            .background(if (selected) RosaryMarianCard.gold.copy(alpha = 0.2f) else Color.Transparent)
            .border(1.5.dp, if (selected) RosaryMarianCard.gold else Color.Transparent, shape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .then(if (showLabel) Modifier else Modifier.semantics { contentDescription = label })
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        PartArt(part, design, side = 32.dp)
        if (showLabel) Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) RosaryMarianCard.gold else RosaryMarianCard.cream,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ChoiceTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    art: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.clip(shape)
            .background(RosaryMarianCard.night.copy(alpha = 0.6f))
            .border(
                if (selected) 2.5.dp else 1.dp,
                if (selected) RosaryMarianCard.gold else RosaryMarianCard.goldSoft.copy(alpha = 0.4f),
                shape,
            )
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        art()
        // Two lines are always kept, so the tiles in a row are equally tall.
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) RosaryMarianCard.gold else RosaryMarianCard.cream,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The part on its own, in the material of [design]. */
@Composable
private fun PartArt(part: DesignPart, design: RosaryDesign, side: Dp = 56.dp) {
    val kind = part.kind
    Box(Modifier.size(side), contentAlignment = Alignment.Center) {
        if (kind == null) {
            val look = rosaryChainLook(silver = RosaryMarianCard.muted, chain = design.chain)
            Canvas(Modifier.fillMaxSize()) {
                drawRosaryChain(Offset(size.width * 0.08f, size.height * 0.78f), Offset(size.width * 0.92f, size.height * 0.22f), look)
            }
        } else {
            val bead = remember(kind) { RosaryBead(0, kind, null, null, spriteVariant = 1, x = 0f, y = 0f, radius = 0f) }
            Image(beadPainter(bead, design), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        }
    }
}

/** A language with its menu; null is the app's own language. */
@Composable
private fun LanguageRow(
    label: String,
    chosen: String?,
    appLanguage: String,
    strings: Map<String, String>,
    onChoose: (String?) -> Unit,
) {
    val s = LocalStrings.current
    var open by remember { mutableStateOf(false) }
    fun nameOf(code: String?): String = code?.let { AppLanguages.labelFor(it, s) }
        ?: "${strings[RosaryDesignStringKeys.AppLanguage].orEmpty()} (${AppLanguages.labelFor(appLanguage, s)})"
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.DropdownList) { open = true }
            .heightIn(min = 56.dp).padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = RosaryMarianCard.cream,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), Arrangement.End, Alignment.CenterVertically) {
                Text(
                    nameOf(chosen),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RosaryMarianCard.gold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = RosaryMarianCard.gold)
            }
            val codes = listOf(null) + AppLanguages.contentCodes
            val scroll = rememberScrollState()
            val rowHeight = with(LocalDensity.current) { 48.dp.roundToPx() }
            // Opens with the chosen language in view.
            LaunchedEffect(open) { if (open) scroll.scrollTo((codes.indexOf(chosen) - 2).coerceAtLeast(0) * rowHeight) }
            DropdownMenu(
                open,
                onDismissRequest = { open = false },
                // Five rows and half a name, which shows that there is more to scroll to.
                modifier = Modifier.heightIn(max = 282.dp),
                scrollState = scroll,
                shape = RoundedCornerShape(20.dp),
                containerColor = RosaryMarianCard.nightRaised,
                border = BorderStroke(1.dp, RosaryMarianCard.goldSoft.copy(alpha = 0.5f)),
            ) {
                codes.forEach { code ->
                    DropdownMenuItem(
                        text = { Text(nameOf(code), color = if (code == chosen) RosaryMarianCard.gold else RosaryMarianCard.cream) },
                        trailingIcon = if (code == chosen) {
                            { Icon(Icons.Filled.Check, contentDescription = null, tint = RosaryMarianCard.gold) }
                        } else null,
                        onClick = {
                            open = false
                            onChoose(code)
                        },
                    )
                }
            }
        }
    }
}
