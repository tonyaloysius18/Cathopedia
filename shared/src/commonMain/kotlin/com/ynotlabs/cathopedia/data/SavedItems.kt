package com.ynotlabs.cathopedia.data

import com.ynotlabs.cathopedia.bible.Bible
import com.ynotlabs.cathopedia.bible.BibleRef
import com.ynotlabs.cathopedia.bible.BibleStore
import com.ynotlabs.cathopedia.liturgical.bookNameAt
import com.ynotlabs.cathopedia.model.SavedItem
import com.ynotlabs.cathopedia.model.SavedKind

/**
 * Everything the reader has saved, wherever it is kept: favourite prayers (PrayerUserState),
 * marked Bible verses (preferences), and saints, places and articles (Bookmark).
 */
suspend fun savedItems(repository: CathopediaRepository, language: String): List<SavedItem> {
    val prayers = repository.listFavoritePrayers(language).map {
        SavedItem(SavedKind.PRAYER, it.id, it.title, it.subtitle.orEmpty())
    }
    val marks = BibleStore(repository).bookmarks()
    val books = if (marks.isEmpty()) emptyList() else Bible.index().books
    val verses = marks.map { ref ->
        val position = books.indexOfFirst { it.code == ref.book }
        val book = bookNameAt(position, language) ?: books.getOrNull(position)?.name ?: ref.book
        val text = Bible.chapter(ref.book, ref.chapter).find { it.number == ref.verse }?.text.orEmpty()
        SavedItem(SavedKind.VERSE, ref.key(), "$book ${ref.chapter}:${ref.verse}", text)
    }
    return prayers + verses + repository.listBookmarks(language)
}

suspend fun removeSavedItem(repository: CathopediaRepository, item: SavedItem) {
    when (item.kind) {
        SavedKind.PRAYER -> if (repository.isPrayerFavorite(item.id)) repository.togglePrayerFavorite(item.id)
        SavedKind.VERSE -> BibleRef.parse(item.id)?.let { ref ->
            val store = BibleStore(repository)
            if (store.isBookmarked(ref)) store.toggleBookmark(ref)
        }
        SavedKind.ARTICLE, SavedKind.SECTION -> repository.setPageSaved(item.kind, item.id, false)
        SavedKind.ENTITY -> item.type?.let {
            if (repository.isBookmarked(it, item.id)) repository.toggleBookmark(it, item.id, item.name, item.summary)
        }
    }
}

/** Puts back what [removeSavedItem] took away. */
suspend fun restoreSavedItem(repository: CathopediaRepository, item: SavedItem) {
    when (item.kind) {
        SavedKind.PRAYER -> if (!repository.isPrayerFavorite(item.id)) repository.togglePrayerFavorite(item.id)
        SavedKind.VERSE -> BibleRef.parse(item.id)?.let { ref ->
            val store = BibleStore(repository)
            if (!store.isBookmarked(ref)) store.toggleBookmark(ref)
        }
        SavedKind.ARTICLE, SavedKind.SECTION -> repository.setPageSaved(item.kind, item.id, true)
        SavedKind.ENTITY -> item.type?.let {
            if (!repository.isBookmarked(it, item.id)) repository.toggleBookmark(it, item.id, item.name, item.summary)
        }
    }
}

/** A saved hub page is stored with its hub, which it needs to be opened again. */
object SavedPageId {
    fun of(hubId: String, pageId: String) = "$hubId|$pageId"

    fun parse(id: String): Pair<String, String> = id.substringBefore('|') to id.substringAfter('|')
}
