package com.ynotlabs.cathopedia.ui.navigation

import com.ynotlabs.cathopedia.massfinder.GeoPoint
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink

/** Where to look for a Mass: by its position when the app knows it, or else by name. */
data class MassFinderPlace(val name: String, val point: GeoPoint? = null)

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
    /** [place] is searched for straight away. */
    data class MassFinder(val place: MassFinderPlace? = null) : Destination
    data object Pilgrimages : Destination
    data class PilgrimagePlan(val id: String) : Destination
    /** Makes a pilgrimage, to [place] when it was opened from that place's page, or changes the one called [id]. */
    data class PilgrimageForm(val id: String? = null, val place: PilgrimLink? = null) : Destination
    /** Sign-in and consent for pilgrimage groups; goes on to [next] once the reader has an account and agreed. */
    data class GroupSignIn(val next: Destination) : Destination
    data class Group(val id: String) : Destination
    /** Makes a group from the reader's plan called [planId]. */
    data class CreateGroup(val planId: String) : Destination
    data class JoinGroup(val code: String? = null) : Destination
    data object GroupAccount : Destination
    data object PublicPilgrimages : Destination
    data class ListingForm(val groupId: String) : Destination
    data object ListingReview : Destination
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

/** Pages that need a group account, left behind when the account is deleted. */
internal val Destination.isGroupPage: Boolean
    get() = this is Destination.Group || this is Destination.GroupAccount || this is Destination.ListingForm ||
        this == Destination.ListingReview || this is Destination.GroupSignIn || this is Destination.JoinGroup ||
        this is Destination.CreateGroup
