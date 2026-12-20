package com.ynotlabs.cathopedia.model

/** What a saved item is, and so where it is kept: see SavedItems. */
enum class SavedKind { PRAYER, VERSE, ARTICLE, SECTION, ENTITY }

/** One row of the Saved page. [type] is set for [SavedKind.ENTITY] only. */
data class SavedItem(
    val kind: SavedKind,
    val id: String,
    val name: String,
    val summary: String,
    val type: ContentType? = null,
)
