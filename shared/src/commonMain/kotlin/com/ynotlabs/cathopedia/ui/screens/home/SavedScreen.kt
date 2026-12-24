package com.ynotlabs.cathopedia.ui.screens.home

import com.ynotlabs.cathopedia.data.restoreSavedItem
import com.ynotlabs.cathopedia.ui.components.savedToast
import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.data.removeSavedItem
import com.ynotlabs.cathopedia.data.savedItems
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.model.ContentCategory
import com.ynotlabs.cathopedia.model.SavedItem
import com.ynotlabs.cathopedia.model.SavedKind
import com.ynotlabs.cathopedia.resources.nav_bible
import com.ynotlabs.cathopedia.resources.ic_readings
import com.ynotlabs.cathopedia.resources.prayer_category_favorites
import com.ynotlabs.cathopedia.ui.PrayerPortraits
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.ic_saved
import com.ynotlabs.cathopedia.ui.Portraits
import com.ynotlabs.cathopedia.ui.components.FilterChipsRow
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.singularLabel
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import org.jetbrains.compose.resources.painterResource

/** The sections of the page, in order; each is also a filter once it holds something. */
private enum class SavedGroup { PRAYERS, PEOPLE, ARTICLES, BIBLE, MORE }

private val SavedItem.group: SavedGroup
    get() = when (kind) {
        SavedKind.PRAYER -> SavedGroup.PRAYERS
        SavedKind.VERSE -> SavedGroup.BIBLE
        SavedKind.ARTICLE, SavedKind.SECTION -> SavedGroup.ARTICLES
        SavedKind.ENTITY ->
            if (type != null && ContentCategory.of(type) == ContentCategory.PEOPLE) SavedGroup.PEOPLE else SavedGroup.MORE
    }

/** Everything saved in the app, in one place. Stored on this device only — no account, no sync. */
@Composable
fun SavedScreen(
    repository: CathopediaRepository,
    language: String,
    onBack: () -> Unit,
    onItemSelected: (SavedItem) -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val s = LocalStrings.current
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    // Null until loaded, so the empty card does not flash first.
    var saved by remember { mutableStateOf<List<SavedItem>?>(null) }
    var filter by remember { mutableStateOf<SavedGroup?>(null) }

    val toast = LocalToast.current
    // Coming back to this page recomposes it, so this refetches on every visit without a key.
    LaunchedEffect(language, toast.undoCount) { saved = savedItems(repository, language) }

    val groups = saved.orEmpty().groupBy { it.group }
    // Removing the last item of a group falls back to the whole list.
    val shown = filter?.takeIf { it in groups }

    fun label(group: SavedGroup): String = when (group) {
        SavedGroup.PRAYERS -> s.prayersHomeTitle
        SavedGroup.PEOPLE -> s.categoryPeople
        SavedGroup.ARTICLES -> t["screen.saved.articles"]
        SavedGroup.BIBLE -> t["screen.saved.verses"]
        SavedGroup.MORE -> t["screen.saved.more"]
    }

    ArticleScaffold(
        title = s.savedTitle,
        subtitle = s.savedStoredOnDeviceOnly,
        backDescription = s.back,
        onBack = onBack,
        listState = listState,
    ) {
        if (saved == null) return@ArticleScaffold
        if (groups.isEmpty()) {
            item(key = "empty") { SavedEmpty(t["screen.saved.empty"]) }
            return@ArticleScaffold
        }
        if (groups.size > 1) {
            item(key = "filters") {
                FilterChipsRow(
                    options = listOf<Pair<String, SavedGroup?>>(s.all to null) +
                        SavedGroup.entries.filter { it in groups }.map { label(it) to it },
                    selected = shown,
                    onSelect = { filter = it },
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
                )
            }
        }
        SavedGroup.entries.filter { it in groups && (shown == null || it == shown) }.forEach { group ->
            val items = groups.getValue(group)
            item(key = "title-$group") {
                Text(
                    "${label(group)} · ${items.size}",
                    color = ArticleGold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 18.dp, start = 4.dp).semantics { heading() },
                )
            }
            items(items, key = { "${it.kind}${it.type?.tag.orEmpty()}${it.id}" }) { item ->
                SavedCard(
                    item = item,
                    // The group's title already says so, except in the mixed ones.
                    kind = item.type?.singularLabel(s),
                    removeLabel = s.detailRemoveFromFavorites,
                    onClick = { onItemSelected(item) },
                    onRemove = {
                        scope.launch {
                            removeSavedItem(repository, item)
                            toast.show(t[savedToast(false)]) { restoreSavedItem(repository, item) }
                            saved = savedItems(repository, language)
                        }
                    },
                )
            }
        }
    }
}

/** The gilded Saved medallion over the hint, in the bordered card every article uses. */
@Composable
private fun SavedEmpty(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        shape = RoundedCornerShape(22.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 30.dp),
        ) {
            Image(themedPainter(Res.drawable.ic_saved), contentDescription = null, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                message,
                color = ArticleCream,
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SavedCard(item: SavedItem, kind: String?, removeLabel: String, onClick: () -> Unit, onRemove: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(shape).clickable(onClick = onClick),
        shape = shape,
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            val portrait = when (item.kind) {
                SavedKind.ENTITY -> item.type?.let { Portraits.forEntity(it, item.id) }
                SavedKind.PRAYER -> PrayerPortraits.forPrayer(item.id)
                else -> null
            }
            if (portrait != null) {
                Image(
                    painter = painterResource(portrait),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 62.dp, height = 78.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ArticleGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                )
            } else {
                Image(
                    themedPainter(if (item.kind == SavedKind.VERSE) Res.drawable.nav_bible else Res.drawable.ic_readings),
                    contentDescription = null,
                    modifier = Modifier.size(46.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (kind != null) {
                    Text(
                        kind.uppercase(),
                        color = ArticleGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    item.name,
                    color = ArticleCream,
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.summary.isNotBlank()) {
                    Text(
                        item.summary,
                        color = ArticleMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(48.dp)) {
                Image(
                    themedPainter(Res.drawable.prayer_category_favorites),
                    contentDescription = removeLabel,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}
