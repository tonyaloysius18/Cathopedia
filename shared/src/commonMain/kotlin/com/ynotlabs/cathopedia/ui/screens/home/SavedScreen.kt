package com.ynotlabs.cathopedia.ui.screens.home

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.model.BookmarkItem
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

private enum class SavedFilter { ALL, NOTES }

/** Stored on this device only — no account, no sync. */
@Composable
fun SavedScreen(
    repository: CathopediaRepository,
    language: String,
    onBack: () -> Unit,
    onItemSelected: (BookmarkItem) -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val s = LocalStrings.current
    var bookmarks by remember { mutableStateOf<List<BookmarkItem>>(emptyList()) }
    var filter by remember { mutableStateOf(SavedFilter.ALL) }

    // Re-entering this branch of the nav `when` (e.g. switching back to the Saved
    // tab after bookmarking something on a detail page) disposes and recomposes
    // this composable, so this refetches on every visit without needing a key.
    LaunchedEffect(language) {
        bookmarks = repository.listBookmarks(language)
    }

    val visible = when (filter) {
        SavedFilter.ALL -> bookmarks
        SavedFilter.NOTES -> bookmarks.filter { it.note != null }
    }

    ArticleScaffold(
        title = s.savedTitle,
        subtitle = s.savedStoredOnDeviceOnly,
        backDescription = s.back,
        onBack = onBack,
        listState = listState,
    ) {
        item(key = "filters") {
            FilterChipsRow(
                options = listOf(s.all to SavedFilter.ALL, s.savedFilterNotes to SavedFilter.NOTES),
                selected = filter,
                onSelect = { filter = it },
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
            )
        }
        if (visible.isEmpty()) {
            item(key = "empty") { SavedEmpty(s.savedNothingSavedYet) }
        } else {
            items(visible, key = { it.type.tag + it.id }) { bookmark ->
                SavedCard(
                    bookmark = bookmark,
                    kind = bookmark.type.singularLabel(s),
                    status = if (bookmark.note != null) s.savedOneNote else s.savedBookmarked,
                    onClick = { onItemSelected(bookmark) },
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
private fun SavedCard(bookmark: BookmarkItem, kind: String, status: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(shape).clickable(onClick = onClick),
        shape = shape,
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            val portrait = Portraits.forEntity(bookmark.type, bookmark.id)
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
                Image(themedPainter(Res.drawable.ic_saved), contentDescription = null, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "$kind · $status".uppercase(),
                    color = ArticleGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    bookmark.name,
                    color = ArticleCream,
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val line = bookmark.note ?: bookmark.summary
                if (line.isNotBlank()) {
                    Text(
                        line,
                        color = ArticleMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontStyle = if (bookmark.note != null) FontStyle.Italic else FontStyle.Normal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = ArticleGold,
                modifier = Modifier.padding(start = 6.dp).size(26.dp),
            )
        }
    }
}
