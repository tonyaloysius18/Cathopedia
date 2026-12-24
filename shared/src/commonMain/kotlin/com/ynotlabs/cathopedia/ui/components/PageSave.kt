package com.ynotlabs.cathopedia.ui.components

import com.ynotlabs.cathopedia.i18n.LocalScreenText
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.model.SavedKind
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.prayer_category_favorites
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlinx.coroutines.launch

/** The message shown after something was put in Saved or taken out. */
fun savedToast(saved: Boolean) = if (saved) "screen.toast.saved" else "screen.toast.removed"

/** Whether the page on screen is saved, and how to change that. */
class PageSave(val isSaved: Boolean, val toggle: () -> Unit)

private val LocalPageSave = compositionLocalOf<PageSave?> { null }

/** Lets the [PageSaveButton] in [content]'s header keep this hub page in Saved. [id] is a SavedPageId. */
@Composable
fun SaveablePage(repository: CathopediaRepository, kind: SavedKind, id: String, content: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val toast = LocalToast.current
    val t = LocalScreenText.current
    var saved by remember(kind, id) { mutableStateOf(false) }
    LaunchedEffect(kind, id) { saved = repository.isPageSaved(kind, id) }
    val save = PageSave(saved) {
        saved = !saved
        toast.show(t[savedToast(saved)])
        scope.launch { repository.setPageSaved(kind, id, saved) }
    }
    CompositionLocalProvider(LocalPageSave provides save, content = content)
}

/** The heart at the end of an article's header; nothing on a page that cannot be saved. */
@Composable
fun PageSaveButton(modifier: Modifier = Modifier) {
    val save = LocalPageSave.current ?: return
    val s = LocalStrings.current
    IconButton(onClick = save.toggle, modifier = modifier.size(48.dp)) {
        Image(
            painter = themedPainter(Res.drawable.prayer_category_favorites),
            contentDescription = if (save.isSaved) s.detailRemoveFromFavorites else s.detailSaveToFavorites,
            modifier = Modifier.size(38.dp),
            alpha = if (save.isSaved) 1f else 0.4f,
        )
    }
}
