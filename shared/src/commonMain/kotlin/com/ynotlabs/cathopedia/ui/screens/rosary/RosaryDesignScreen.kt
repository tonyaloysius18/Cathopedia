package com.ynotlabs.cathopedia.ui.screens.rosary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.ynotlabs.cathopedia.rosary.RosaryCrucifix
import com.ynotlabs.cathopedia.rosary.RosaryDesign
import com.ynotlabs.cathopedia.rosary.RosaryLanguages
import com.ynotlabs.cathopedia.rosary.RosaryMetal
import com.ynotlabs.cathopedia.rosary.RosaryPreset
import com.ynotlabs.cathopedia.rosary.rosaryPreviewLayout
import com.ynotlabs.cathopedia.rosary.rosaryPreviewLinks
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.components.DarkSystemBars
import com.ynotlabs.cathopedia.ui.components.LocalRosaryDesign
import com.ynotlabs.cathopedia.ui.components.RosaryComposition
import com.ynotlabs.cathopedia.ui.components.beadPainter
import com.ynotlabs.cathopedia.ui.components.chainColor
import com.ynotlabs.cathopedia.ui.components.drawRosaryChain
import com.ynotlabs.cathopedia.ui.theme.RosaryMarianCard
import com.ynotlabs.cathopedia.ui.theme.RosaryMarianPanel

internal object RosaryDesignStringKeys {
    const val Title = "rosary.design.title"
    const val Subtitle = "rosary.design.subtitle"
    const val Ready = "rosary.design.ready"
    const val Own = "rosary.design.own"
    const val Reset = "rosary.design.reset"
    const val Languages = "rosary.design.languages"
    const val PrayerLanguage = "rosary.design.prayer_language"
    const val AppLanguage = "rosary.design.app_language"
    const val PerDecade = "rosary.design.per_decade"
    const val PerDecadeHint = "rosary.design.per_decade_hint"

    fun material(tag: String) = "rosary.design.material.$tag"

    val all: Set<String> = buildSet {
        addAll(listOf(Title, Subtitle, Ready, Own, Reset, Languages, PrayerLanguage, AppLanguage, PerDecade, PerDecadeHint))
        add(RosaryPrayingStringKeys.Decade)
        DesignPart.entries.forEach { add(it.nameKey) }
        RosaryPreset.entries.forEach { add(it.nameKey) }
        HailMaryBead.entries.forEach { add(material(it.tag)) }
        OurFatherBead.entries.forEach { add(material(it.tag)) }
        RosaryCrucifix.entries.forEach { add(material(it.tag)) }
        RosaryMetal.entries.forEach { add(material(it.tag)) }
    }
}

internal enum class DesignPart(val nameKey: String) {
    HAIL_MARY("rosary.design.part.hail_mary"),
    OUR_FATHER("rosary.design.part.our_father"),
    CRUCIFIX("rosary.design.part.crucifix"),
    MEDAL("rosary.design.part.medal"),
    CHAIN("rosary.design.part.chain"),
}

/** One choice for a part of the Rosary: its material, and the whole design once it is chosen. */
private data class DesignChoice(val tag: String, val design: RosaryDesign)

private fun DesignPart.choices(design: RosaryDesign): List<DesignChoice> = when (this) {
    DesignPart.HAIL_MARY -> HailMaryBead.entries.map { DesignChoice(it.tag, design.copy(hailMary = it)) }
    DesignPart.OUR_FATHER -> OurFatherBead.entries.map { DesignChoice(it.tag, design.copy(ourFather = it)) }
    DesignPart.CRUCIFIX -> RosaryCrucifix.entries.map { DesignChoice(it.tag, design.copy(crucifix = it)) }
    DesignPart.MEDAL -> RosaryMetal.entries.map { DesignChoice(it.tag, design.copy(medal = it)) }
    DesignPart.CHAIN -> RosaryMetal.entries.map { DesignChoice(it.tag, design.copy(chain = it)) }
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

/** My Rosary: choose the beads, with the result shown as it changes, and the languages to pray in. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
internal fun RosaryDesignScreen(
    strings: Map<String, String>,
    language: String,
    design: RosaryDesign,
    languages: RosaryLanguages,
    onDesignChange: (RosaryDesign) -> Unit,
    onLanguagesChange: (RosaryLanguages) -> Unit,
    onBack: () -> Unit,
) {
    fun text(key: String) = strings[key].orEmpty()
    var part by remember { mutableStateOf(DesignPart.HAIL_MARY) }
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
                    if (design != RosaryDesign()) {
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
            // Stays in view while the choices below it scroll.
            RosaryPreview(Modifier.padding(vertical = 6.dp).height(250.dp), design)
            HorizontalDivider(color = RosaryMarianCard.goldSoft.copy(alpha = 0.25f))
            Column(
                Modifier.weight(1f).widthIn(max = 640.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SectionTitle(text(RosaryDesignStringKeys.Ready))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RosaryPreset.entries.forEach { preset ->
                        ChoiceTile(
                            label = text(preset.nameKey),
                            selected = preset.design == design,
                            onClick = { onDesignChange(preset.design) },
                            modifier = Modifier.width(96.dp),
                        ) { RosaryPreview(Modifier.height(84.dp), preset.design) }
                    }
                }

                SectionTitle(text(RosaryDesignStringKeys.Own), Modifier.padding(top = 8.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DesignPart.entries.forEach { PartTab(text(it.nameKey), it == part) { part = it } }
                }
                // Each part has its own row, opened with the chosen material in view.
                key(part) { Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(chosenTileOffset(part, design)))
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    part.choices(design).forEach { choice ->
                        ChoiceTile(
                            label = text(RosaryDesignStringKeys.material(choice.tag)),
                            selected = choice.design == design,
                            onClick = { onDesignChange(choice.design) },
                            modifier = Modifier.width(96.dp),
                        ) { PartArt(part, choice.design) }
                    }
                } }

                SectionTitle(text(RosaryDesignStringKeys.Languages), Modifier.padding(top = 8.dp))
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

/** How far to scroll so that the chosen material is the second tile shown (tiles are 96 dp, 10 dp apart). */
@Composable
private fun chosenTileOffset(part: DesignPart, design: RosaryDesign): Int {
    val index = part.choices(design).indexOfFirst { it.design == design }
    return with(LocalDensity.current) { ((index - 1).coerceAtLeast(0) * 106).dp.roundToPx() }
}

@Composable
private fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        color = RosaryMarianCard.gold,
        modifier = modifier.padding(horizontal = 20.dp).semantics { heading() },
    )
}

@Composable
private fun RowLine() = HorizontalDivider(color = RosaryMarianCard.goldSoft.copy(alpha = 0.25f))

@Composable
private fun PartTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier.clip(shape)
            .background(if (selected) RosaryMarianCard.gold else Color.Transparent)
            .border(1.dp, RosaryMarianCard.gold.copy(alpha = 0.7f), shape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 44.dp).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) RosaryMarianCard.deep else RosaryMarianCard.cream,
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
            .background(RosaryMarianCard.verticalGradient)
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
private fun PartArt(part: DesignPart, design: RosaryDesign) {
    val kind = when (part) {
        DesignPart.HAIL_MARY -> BeadKind.HAIL_MARY
        DesignPart.OUR_FATHER -> BeadKind.OUR_FATHER
        DesignPart.CRUCIFIX -> BeadKind.CROSS
        DesignPart.MEDAL -> BeadKind.CENTERPIECE
        DesignPart.CHAIN -> null
    }
    Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
        if (kind == null) {
            val metal = design.chain.chainColor(silver = RosaryMarianCard.muted)
            Canvas(Modifier.fillMaxSize()) {
                drawRosaryChain(Offset(size.width * 0.08f, size.height * 0.78f), Offset(size.width * 0.92f, size.height * 0.22f), metal)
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
            DropdownMenu(open, onDismissRequest = { open = false }, containerColor = RosaryMarianCard.nightRaised) {
                (listOf(null) + AppLanguages.contentCodes).forEach { code ->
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
