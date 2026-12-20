package com.ynotlabs.cathopedia.ui.navigation

import com.ynotlabs.cathopedia.model.ContentType

sealed interface Destination {
    data object Splash : Destination
    data object LanguageStartup : Destination
    data object LanguageSettings : Destination
    data object Intro : Destination
    data object Home : Destination
    data object Explore : Destination
    data class Hub(val hubId: String) : Destination
    data class HubSection(val hubId: String, val sectionId: String) : Destination
    data class HubArticle(val hubId: String, val articleId: String) : Destination
    data class EntityList(val type: ContentType) : Destination
    /** One kind of papal document, e.g. every encyclical. */
    data class DocumentIndex(val kind: String) : Destination
    data class EntityDetail(val type: ContentType, val id: String) : Destination
    data object PrayersHome : Destination
    data class PrayerDetail(val slug: String) : Destination
    data object RosaryScreen : Destination
    data object Novenas : Destination
    data object Intentions : Destination
    data object StationsScreen : Destination
    data object SacramentsScreen : Destination
    data object ProcessionScreen : Destination
    data object CelebrateMass : Destination
    data object LiturgyOfHours : Destination
    data object Vestments : Destination
    data object FeastCalendar : Destination
    data object MassFinder : Destination
    data object Search : Destination
    data object Saved : Destination
    data object Settings : Destination
    data object Appearance : Destination
    data object Notifications : Destination
    data object About : Destination
    data object Feedback : Destination
    data object Profile : Destination
    data object BibleHome : Destination
    /** [verse] scrolls to and highlights that verse (from search or a bookmark). */
    data class BibleChapter(val code: String, val chapter: Int, val verse: Int? = null) : Destination
    data object BibleBookmarks : Destination
    data object BiblePlans : Destination
    data class BiblePlanDetail(val planId: String) : Destination
    data object GuidedConfession : Destination
    data object QuizHome : Destination
    data class Quiz(val topicId: String) : Destination
    data object Backup : Destination
    data object News : Destination
    data class NewsDetail(val id: String) : Destination
}

/**
 * The five bottom-bar destinations, in bar order, with Bible in the centre.
 * Saved lives inside Settings as its own card.
 */
enum class Tab(val label: String, val glyph: String, val destination: Destination) {
    HOME("Home", "✧", Destination.Home),
    EXPLORE("Explore", "☰", Destination.Explore),
    BIBLE("Holy Bible", "✝", Destination.BibleHome),
    PRAYERS("Prayers", "🕀", Destination.PrayersHome),
    SETTINGS("Settings", "⚙", Destination.Settings),
}

/** All reader pages belong to the Bible tab, including links opened from another tab. */
internal val Destination.isBibleDestination: Boolean
    get() = this == Destination.BibleHome ||
        this is Destination.BibleChapter || this == Destination.BibleBookmarks ||
        this == Destination.BiblePlans || this is Destination.BiblePlanDetail
