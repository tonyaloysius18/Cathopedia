package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.model.PrayerCategory
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.ui.Portraits
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.screens.common.ArticleBackground
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.screens.common.fullScreenDialogProperties
import com.ynotlabs.cathopedia.ui.screens.prayers.date
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import com.ynotlabs.cathopedia.resources.nav_search
import com.ynotlabs.cathopedia.resources.Res

/** "12 May – 15 May 2027", or one date for a single day. */
internal fun ScreenText.datesOf(plan: Pilgrimage): String =
    if (plan.days == 1) "${date(plan.start)} ${plan.start.year}"
    else "${date(plan.start)}${if (plan.start.year != plan.end.year) " ${plan.start.year}" else ""} – ${date(plan.end)} ${plan.end.year}"

/** "In 12 days", "Tomorrow", "Day 2 of 4" or "Completed". */
internal fun ScreenText.statusOf(plan: Pilgrimage, today: LocalDate): String {
    val day = plan.dayOn(today)
    return when {
        day > plan.days -> get("screen.pilgrimage.over")
        day >= 1 -> get("screen.plans.day_of").replace("{n}", day.toString()).replace("{total}", plan.days.toString())
        day == 0 -> get("screen.news.tomorrow")
        else -> get("screen.news.in_days").replace("{n}", (1 - day).toString())
    }
}

@Composable
internal fun PlanField(
    value: String,
    label: String,
    max: Int,
    modifier: Modifier = Modifier,
    lines: Int = 1,
    supporting: String? = null,
    /** For a web address or an email: no capitals, the keyboard with @ and . at hand. */
    plain: Boolean = false,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(max)) },
        label = { Text(label) },
        supportingText = supporting?.let { { Text(it, color = ArticleMuted) } },
        singleLine = lines == 1,
        maxLines = lines,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = if (plain) KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, keyboardType = KeyboardType.Email)
        else KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        colors = planFieldColors(),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun planFieldColors(container: Color = Color.Transparent) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = container,
    unfocusedContainerColor = container,
    focusedBorderColor = ArticleGold,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = ArticleGold,
    unfocusedLabelColor = ArticleMuted,
    focusedTextColor = ArticleCream,
    unfocusedTextColor = ArticleCream,
    cursorColor = ArticleGold,
)

/** A bordered row that opens something: a date, a place, a page. */
@Composable
internal fun PlanRow(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.Center) {
            Text(label, color = ArticleMuted, fontSize = 12.sp, lineHeight = 16.sp)
            Text(value, color = ArticleCream, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
internal fun PlanHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text, color = ArticleGold, fontFamily = FontFamily.Serif, fontSize = 20.sp, lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold, modifier = modifier.padding(top = 26.dp, start = 4.dp).semantics { heading() },
    )
}

@Composable
internal fun PlaceThumbnail(link: PilgrimLink?, modifier: Modifier = Modifier) {
    val portrait = link?.place?.let { Portraits.forEntity(it, link.id) } ?: return
    Image(
        painterResource(portrait), null, contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(ArticleSurface),
    )
}

private data class Choice(val link: PilgrimLink, val detail: String)

/**
 * The holy places of the app and, with [prayers], its prayers, to choose one from. Places come first:
 * churches and shrines, then apparitions, then Eucharistic miracles.
 */
@Composable
internal fun LinkPicker(
    repository: CathopediaRepository,
    language: String,
    prayers: Boolean,
    onPick: (PilgrimLink) -> Unit,
    onDismiss: () -> Unit,
) {
    val t = LocalScreenText.current
    var query by remember { mutableStateOf("") }
    var choices by remember { mutableStateOf<List<Pair<String, List<Choice>>>?>(null) }
    LaunchedEffect(language, prayers) {
        val places = (repository.listChurches(language) + repository.listApparitions(language) + repository.listMiracles(language))
            .map { Choice(PilgrimLink(it.type.tag, it.id, it.name), it.summary) }
        val found = if (!prayers) emptyList() else {
            listOf(
                Choice(PilgrimLink(PilgrimLink.STATIONS, "", t["screen.pilgrimage.idea.stations"]), ""),
                Choice(PilgrimLink(PilgrimLink.CONFESSION, "", t["screen.pilgrimage.idea.confession"]), ""),
            ) + PrayerCategory.entries.flatMap { repository.listPrayers(it, language) }.distinctBy { it.id }
                .map { Choice(PilgrimLink(PilgrimLink.PRAYER, it.id, it.title), it.subtitle.orEmpty()) }
        }
        choices = listOf(t["screen.pilgrimage.prayers"] to found, t["screen.pilgrimage.places"] to places).filter { it.second.isNotEmpty() }
    }
    val shown = remember(choices, query) {
        val wanted = query.trim()
        choices.orEmpty().map { (title, items) ->
            title to if (wanted.isEmpty()) items else items.filter {
                it.link.name.contains(wanted, ignoreCase = true) || it.detail.contains(wanted, ignoreCase = true) ||
                    it.link.id.replace('-', ' ').contains(wanted, ignoreCase = true)
            }.sortedByDescending { it.link.name.contains(wanted, ignoreCase = true) }
        }.filter { it.second.isNotEmpty() }
    }
    Dialog(onDismissRequest = onDismiss, properties = fullScreenDialogProperties()) {
        val list = rememberKeyboardClosingListState()
        // A new search starts at its best match.
        LaunchedEffect(query) { list.scrollToItem(0) }
        var barHeightPx by remember { mutableIntStateOf(0) }
        Box(Modifier.fillMaxSize().background(ArticleBackground).imePadding()) {
            LazyColumn(
                Modifier.fillMaxSize(),
                state = list,
                contentPadding = PaddingValues(
                    start = 18.dp, end = 18.dp, bottom = 40.dp,
                    top = with(LocalDensity.current) { barHeightPx.toDp() },
                ),
            ) {
                shown.forEach { (title, items) ->
                    item(key = "title-$title") { PlanHeading(title, Modifier.padding(bottom = 8.dp)) }
                    items(items, key = { it.link.kind + "/" + it.link.id }) { ChoiceRow(it) { onPick(it.link) } }
                }
                if (choices != null && shown.isEmpty()) {
                    item(key = "none") {
                        Text(t["screen.pilgrimage.none_found"], color = ArticleMuted, fontSize = 15.sp, modifier = Modifier.padding(top = 24.dp))
                    }
                }
            }
            // The list passes under the search bar, fading out at its lower edge.
            Row(
                Modifier.fillMaxWidth().onSizeChanged { barHeightPx = it.height }
                    .background(Brush.verticalGradient(0f to ArticleBackground, 0.8f to ArticleBackground, 1f to ArticleBackground.copy(alpha = 0f)))
                    .statusBarsPadding().padding(start = 14.dp, end = 18.dp, top = 6.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CathopediaBackButton(onClick = onDismiss, contentDescription = LocalStrings.current.back)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(t["screen.massfinder.search"], color = ArticleMuted) },
                    leadingIcon = { Image(themedPainter(Res.drawable.nav_search), null, modifier = Modifier.size(24.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = planFieldColors(container = ArticleSurface.compositeOver(ArticleBackground)),
                    modifier = Modifier.weight(1f).padding(start = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun ChoiceRow(choice: Choice, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (choice.link.place != null) Box(Modifier.size(52.dp)) { PlaceThumbnail(choice.link, Modifier.size(52.dp)) }
        Column(Modifier.weight(1f)) {
            Text(choice.link.name, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 16.sp, lineHeight = 21.sp)
            if (choice.detail.isNotEmpty()) {
                Text(choice.detail, color = ArticleMuted, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
    }
}

/** Dragging the page closes the keyboard: the iPhone keyboard has no key for that in a field of several lines. */
@Composable
internal fun rememberKeyboardClosingListState(): LazyListState {
    val state = rememberLazyListState()
    val focus = LocalFocusManager.current
    val dragged by state.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragged) { if (dragged) focus.clearFocus() }
    return state
}

/** So does tapping an empty part of it. */
@Composable
internal fun Modifier.closesKeyboardOnTap(): Modifier {
    val focus = LocalFocusManager.current
    return pointerInput(focus) { detectTapGestures { focus.clearFocus() } }
}
