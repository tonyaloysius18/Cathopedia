package com.ynotlabs.cathopedia

import com.ynotlabs.cathopedia.ui.components.ToastState
import com.ynotlabs.cathopedia.ui.components.ToastHost
import com.ynotlabs.cathopedia.ui.components.LocalToast
import com.ynotlabs.cathopedia.ui.screens.home.HomeMemory
import com.ynotlabs.cathopedia.ui.screens.news.NewsFilter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.ynotlabs.cathopedia.ui.tour.LocalTourState
import com.ynotlabs.cathopedia.ui.tour.TourOverlay
import com.ynotlabs.cathopedia.ui.tour.TourState
import com.ynotlabs.cathopedia.ui.navigation.Tab
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.ynotlabs.cathopedia.data.PreferenceKeys
import com.ynotlabs.cathopedia.di.AppContainer
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.stringsFor
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.ui.theme.LiturgicalTint
import androidx.compose.runtime.SideEffect
import com.ynotlabs.cathopedia.liturgical.OrdoProfile
import com.ynotlabs.cathopedia.liturgical.LiturgicalColorOfDay
import kotlinx.coroutines.delay
import androidx.compose.runtime.produceState
import com.ynotlabs.cathopedia.data.SavedPageId
import com.ynotlabs.cathopedia.ui.screens.prayers.HOLY_ROSARY_ID
import com.ynotlabs.cathopedia.model.SavedItem
import com.ynotlabs.cathopedia.model.SavedKind
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.prayer.anyReminderOn
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.CreateGroupScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.GroupAccountScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.GroupScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.GroupSignInScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.JoinGroupScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.ListingFormScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.ListingReviewScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.PilgrimageFormScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.PublicPilgrimagesScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.PilgrimageScreen
import com.ynotlabs.cathopedia.ui.screens.pilgrimage.PilgrimagesScreen
import com.ynotlabs.cathopedia.ui.components.SaveablePage
import com.ynotlabs.cathopedia.ui.screens.prayers.IntentionsScreen
import com.ynotlabs.cathopedia.ui.screens.prayers.NovenasScreen
import com.ynotlabs.cathopedia.model.ContentSummary
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.model.PrayerCategory
import com.ynotlabs.cathopedia.model.PrayerSummary
import com.ynotlabs.cathopedia.model.RelatedItem
import com.ynotlabs.cathopedia.notifications.FeastNotificationScheduler
import com.ynotlabs.cathopedia.notifications.scheduledNotifications
import com.ynotlabs.cathopedia.content.model.EntityRef
import com.ynotlabs.cathopedia.content.model.EntityType
import com.ynotlabs.cathopedia.ui.navigation.AppNavController
import com.ynotlabs.cathopedia.ui.navigation.NavDirection
import com.ynotlabs.cathopedia.ui.navigation.BottomNavBar
import com.ynotlabs.cathopedia.ui.navigation.destination
import com.ynotlabs.cathopedia.ui.navigation.Destination
import com.ynotlabs.cathopedia.ui.navigation.isGroupPage
import com.ynotlabs.cathopedia.widget.LaunchLink
import com.ynotlabs.cathopedia.widget.WidgetPublisher
import com.ynotlabs.cathopedia.ui.navigation.isBibleDestination
import com.ynotlabs.cathopedia.ui.navigation.FloatingSearchButton
import com.ynotlabs.cathopedia.ui.navigation.rememberAppNavController
import com.ynotlabs.cathopedia.ui.screens.settings.AboutScreen
import com.ynotlabs.cathopedia.ui.screens.settings.AppearanceScreen
import com.ynotlabs.cathopedia.ui.screens.common.EntityDetailScreen
import com.ynotlabs.cathopedia.ui.screens.common.EntityListScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.DocumentIndexScreen
import com.ynotlabs.cathopedia.ui.screens.home.ExploreData
import com.ynotlabs.cathopedia.ui.screens.home.ExploreScreen
import com.ynotlabs.cathopedia.ui.screens.confession.GuidedConfessionScreen
import com.ynotlabs.cathopedia.ui.screens.feasts.FeastCalendarScreen
import com.ynotlabs.cathopedia.ui.screens.massfinder.MassFinderScreen
import com.ynotlabs.cathopedia.ui.screens.quiz.QuizHomeScreen
import com.ynotlabs.cathopedia.ui.screens.quiz.QuizScreen
import com.ynotlabs.cathopedia.ui.screens.settings.BackupScreen
import com.ynotlabs.cathopedia.ui.screens.home.loadExploreData
import com.ynotlabs.cathopedia.ui.screens.settings.FeedbackScreen
import com.ynotlabs.cathopedia.ui.screens.news.NewsDetailScreen
import com.ynotlabs.cathopedia.ui.screens.news.NewsScreen
import com.ynotlabs.cathopedia.ui.screens.home.HomeScreen
import com.ynotlabs.cathopedia.ui.screens.common.HubArticleScreen
import com.ynotlabs.cathopedia.ui.screens.common.HubScreen
import com.ynotlabs.cathopedia.ui.screens.common.HubSectionScreen
import com.ynotlabs.cathopedia.ui.screens.startup.IntroScreen
import com.ynotlabs.cathopedia.ui.screens.settings.LanguageScreen
import com.ynotlabs.cathopedia.ui.screens.startup.LanguageScreenStartup
import com.ynotlabs.cathopedia.ui.screens.settings.NotificationsScreen
import com.ynotlabs.cathopedia.ui.screens.prayers.PrayerDetailScreen
import com.ynotlabs.cathopedia.ui.screens.prayers.PrayerQuickSection
import com.ynotlabs.cathopedia.ui.screens.prayers.PrayersHomeScreen
import com.ynotlabs.cathopedia.ui.screens.rosary.RosaryScreen
import com.ynotlabs.cathopedia.ui.screens.home.SavedScreen
import com.ynotlabs.cathopedia.ui.screens.home.SearchScreen
import com.ynotlabs.cathopedia.ui.screens.settings.SettingsScreen
import com.ynotlabs.cathopedia.ui.screens.settings.ProfileScreen
import com.ynotlabs.cathopedia.profile.ProfileStore
import com.ynotlabs.cathopedia.ui.screens.startup.SplashScreen
import com.ynotlabs.cathopedia.ui.screens.startup.StartupIntro
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlin.time.Clock
import com.ynotlabs.cathopedia.ui.screens.holymass.CelebrateMassScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.LiturgyOfHoursScreen
import com.ynotlabs.cathopedia.bible.BibleRef
import com.ynotlabs.cathopedia.bible.LocalOpenBible
import com.ynotlabs.cathopedia.ui.screens.bible.BibleBookmarksScreen
import com.ynotlabs.cathopedia.ui.screens.bible.BibleChapterScreen
import com.ynotlabs.cathopedia.ui.screens.bible.BibleHomeScreen
import com.ynotlabs.cathopedia.ui.screens.bible.BiblePlanScreen
import com.ynotlabs.cathopedia.ui.screens.bible.BiblePlansScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.ProcessionScreen
import com.ynotlabs.cathopedia.ui.screens.sacraments.SacramentsScreen
import com.ynotlabs.cathopedia.ui.screens.stations.StationsScreen
import com.ynotlabs.cathopedia.ui.screens.vestments.VestmentsScreen
import com.ynotlabs.cathopedia.ui.theme.CathopediaTheme
import com.ynotlabs.cathopedia.ui.theme.ThemeMode
import kotlinx.coroutines.launch

private val TAB_DESTINATIONS = setOf(
    Destination.Home,
    Destination.Explore,
    Destination.PrayersHome,
    Destination.Search,
    Destination.Settings,
)

/** A moment to see Home before the first-time tour dims it. */
private const val TOUR_START_DELAY_MS = 900L

/** Lets the first screen draw before the widget feed is worked out. */
private const val WIDGET_REFRESH_DELAY_MS = 1_500L

/** Root composable, shared verbatim between the Android and iOS entry points. */
@OptIn(ExperimentalComposeUiApi::class, kotlin.time.ExperimentalTime::class)
@Composable
fun App(container: AppContainer, notificationScheduler: FeastNotificationScheduler) {
    val repository = container.repository
    var language by remember {
        mutableStateOf(repository.getPreference(PreferenceKeys.LANGUAGE) ?: "en")
    }
    val onboardingComplete = remember {
        repository.getPreference(PreferenceKeys.ONBOARDING_COMPLETE) == "true"
    }
    val playIntro = remember {
        StartupIntro.shouldPlay(
            isFirstRun = !onboardingComplete,
            lastBackgroundedAt = repository.getPreference(PreferenceKeys.LAST_BACKGROUNDED_AT)?.toLongOrNull(),
            now = Clock.System.now().toEpochMilliseconds(),
        )
    }
    // Remember when the app was left, so a quick return skips the startup animation.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        repository.setPreference(PreferenceKeys.LAST_BACKGROUNDED_AT, Clock.System.now().toEpochMilliseconds().toString())
    }
    var widgetRefresh by remember { mutableStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { widgetRefresh++ }
    var themeMode by remember {
        mutableStateOf(ThemeMode.fromStorageKey(repository.getPreference(PreferenceKeys.THEME_MODE)))
    }
    var notificationsEnabled by remember {
        mutableStateOf(repository.getPreference(PreferenceKeys.NOTIFICATIONS_ENABLED) == "true")
    }
    var notificationsPermissionDenied by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val toast = remember { ToastState(coroutineScope) }

    fun refreshFeastNotifications(onResult: (Boolean) -> Unit = {}) {
        coroutineScope.launch {
            // A new version may still be writing its texts when the app opens.
            repository.ensureContentLoaded()
            notificationScheduler.requestPermissionAndSchedule(
                scheduledNotifications(repository, language, feasts = true),
            ) { granted ->
                notificationsEnabled = granted
                notificationsPermissionDenied = !granted
                repository.setPreference(PreferenceKeys.NOTIFICATIONS_ENABLED, granted.toString())
                onResult(granted)
            }
        }
    }

    /** Re-schedules after a Bible, novena or intention reminder changed, leaving the feast setting as it is. */
    fun refreshReminders(onResult: (Boolean) -> Unit = {}) {
        coroutineScope.launch {
            repository.ensureContentLoaded()
            val items = scheduledNotifications(repository, language, feasts = notificationsEnabled)
            if (items.isEmpty() && !anyReminderOn(repository)) {
                notificationScheduler.cancelAll()
                onResult(true)
            }
            else notificationScheduler.requestPermissionAndSchedule(items, onResult)
        }
    }

    val nav = rememberAppNavController(Destination.Splash)
    val tour = remember { TourState() }

    // Tab-level scroll states, hoisted so they persist across tab switches.
    val homeScrollState = rememberScrollState()
    val homeMemory = remember { HomeMemory() }
    val newsListState = rememberLazyListState()
    var newsFilter by remember { mutableStateOf(NewsFilter.LATEST) }
    val exploreScrollState = rememberLazyListState()
    val prayersHomeScrollState = rememberLazyListState()
    val prayersQuickSectionScrollState = rememberLazyListState()
    val searchLandingScrollState = rememberLazyListState()
    val searchResultsScrollState = rememberLazyListState()
    val savedScrollState = rememberLazyListState()
    val vestmentsScrollState = rememberLazyListState()
    val sacramentsScrollState = rememberLazyListState()
    val processionScrollState = rememberLazyListState()
    val stationsScrollState = rememberLazyListState()

    // Hub-level scroll states and data caches, indexed by content IDs.
    val hubScrollStates = remember { mutableStateMapOf<String, LazyListState>() }
    val hubDetails = remember { mutableStateMapOf<String, com.ynotlabs.cathopedia.model.HubDetail>() }
    val hubStringsCache = remember { mutableStateMapOf<String, Map<String, String>>() }
    val hubHeaderHeights = remember { mutableStateMapOf<String, Int>() }

    val hubSectionScrollStates = remember { mutableStateMapOf<String, LazyListState>() }
    val hubSectionArticles = remember { mutableStateMapOf<String, List<com.ynotlabs.cathopedia.model.HubArticleSummary>>() }
    val hubSectionStringsCache = remember { mutableStateMapOf<String, Map<String, String>>() }
    val hubSectionHeaderHeights = remember { mutableStateMapOf<String, Int>() }

    val hubArticleScrollStates = remember { mutableStateMapOf<String, LazyListState>() }
    val hubArticleDetails = remember { mutableStateMapOf<String, com.ynotlabs.cathopedia.model.HubArticleDetail>() }
    val hubArticleStringsCache = remember { mutableStateMapOf<String, Map<String, String>>() }
    val hubArticleHeaderHeights = remember { mutableStateMapOf<String, Int>() }

    // EntityListScreen is torn down and recreated by the `when` router below.
    // Retain both its position and the data that determines what that position
    // means, otherwise a filtered Popes list briefly rebuilds as the full list.
    val entityListScrollStates = remember { mutableStateMapOf<Pair<ContentType, String>, LazyListState>() }
    val documentIndexScrollStates = remember { mutableStateMapOf<String, LazyListState>() }
    val entityListItemCaches = remember { mutableStateMapOf<Pair<ContentType, String>, List<ContentSummary>>() }
    // Explore's hub cards and tile counts, kept across visits to the tab.
    var exploreData by remember { mutableStateOf<ExploreData?>(null) }
    // Text for the self-contained Kotlin screens (Altar, Sacraments, Stations…), per language.
    var screenText by remember { mutableStateOf(ScreenText.Empty) }
    // Warm Explore while the splash is still showing. Loading it on first open cost ~170ms of
    // visible delay before the topic hubs appeared; by the time the tab can be tapped this is done.
    LaunchedEffect(language) {
        // Wait for the seed: on a version bump the splash is still writing new content, and a
        // prefetch that raced it would cache the old hub list for the whole session.
        repository.ensureContentLoaded()
        exploreData = loadExploreData(repository, language)
        screenText = ScreenText(repository.resolveHubStringsWithPrefix(ScreenText.PREFIX, language))
    }
    // Keep the home screen widgets filled: on every open, at midnight, and when the language changes.
    // Leaving the app refreshes them too, which picks up a calendar changed on the Mass page.
    LaunchedEffect(language, widgetRefresh) {
        delay(WIDGET_REFRESH_DELAY_MS)
        WidgetPublisher.refresh(repository, language)
    }
    val launchLink by LaunchLink.pending.collectAsState()
    LaunchedEffect(launchLink, nav.current) {
        val starting = nav.current is Destination.Splash || nav.current is Destination.LanguageStartup ||
            nav.current is Destination.Intro
        if (launchLink == null || starting) return@LaunchedEffect
        val target = when (val link = launchLink) {
            LaunchLink.MASS -> Destination.CelebrateMass
            LaunchLink.INTENTIONS -> Destination.Intentions
            LaunchLink.ROSARY -> Destination.RosaryScreen
            LaunchLink.STATIONS -> Destination.StationsScreen
            LaunchLink.BIBLE_PLANS -> Destination.BiblePlans
            else -> link?.let(LaunchLink::prayerSlug)?.let(Destination::PrayerDetail)
                ?: link?.let(LaunchLink::feastId)?.let { Destination.EntityDetail(ContentType.FEAST, it) }
                ?: link?.let(LaunchLink::pilgrimageId)?.let(Destination::PilgrimagePlan)
                ?: link?.let(LaunchLink::joinCode)?.let { Destination.GroupSignIn(Destination.JoinGroup(it)) }
        }
        if (target != null && nav.current != target) nav.navigate(target)
        LaunchLink.pending.value = null
    }
    val entityListSelectedCenturies = remember { mutableStateMapOf<Pair<ContentType, String>, String>() }
    val entityListHeaderHeights = remember { mutableStateMapOf<Pair<ContentType, String>, Int>() }

    // Retain PrayersHome state across detail-page visits.
    var prayersQuickSection by remember { mutableStateOf(PrayerQuickSection.EVERYDAY) }
    // The loaded prayer lists are hoisted here so returning from a prayer detail
    // finds the list already populated — otherwise it re-loads from empty and the
    // scroll position snaps back to the top.
    var prayersFavorites by remember { mutableStateOf<List<PrayerSummary>>(emptyList()) }
    var prayersByCategory by remember { mutableStateOf<Map<PrayerCategory, List<PrayerSummary>>>(emptyMap()) }

    // Scroll-to-shrink for the bottom pill bar, ported from Itinera's App.kt: the
    // bar shrinks while a screen scrolls down and springs back on scroll up.
    var barScale by remember { mutableStateOf(1f) }
    val animatedBarScale by animateFloatAsState(
        targetValue = barScale,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "barScale",
    )
    val navBarScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -5) {
                    barScale = 0.85f
                } else if (available.y > 5) {
                    barScale = 1f
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(nav.current) {
        barScale = 1f
    }

    // The accent follows the colour of the day's Mass. The date is re-checked every minute, so an
    // app left open overnight (or brought back the next morning) switches without a restart.
    var liturgicalToday by remember { mutableStateOf(LiturgicalCalendar.today()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            val now = LiturgicalCalendar.today()
            if (now != liturgicalToday) {
                liturgicalToday = now
                widgetRefresh++
            }
        }
    }
    // Re-schedules on every app open, on each new day and after a language change, so the rolling
    // notification horizon keeps moving forward and the texts stay in the reader's language.
    LaunchedEffect(liturgicalToday, language) {
        if (notificationsEnabled) refreshFeastNotifications()
        else if (anyReminderOn(repository)) refreshReminders()
    }
    val liturgicalColor by produceState(LiturgicalCalendar.liturgicalDayFor(liturgicalToday).color, liturgicalToday, language) {
        val profile = OrdoProfile.fromPreference(repository.getPreference("ordo_profile"), language)
        value = LiturgicalColorOfDay.forDate(liturgicalToday, profile)
    }
    // Tint the whole app's green base into the day's colour (see LiturgicalTint).
    SideEffect { LiturgicalTint.color = liturgicalColor }

    CathopediaTheme(themeMode = themeMode, liturgicalColor = liturgicalColor) {
    // Shrinks every sp in the app for scripts that run larger than Latin at the same size (Tamil).
    val baseDensity = LocalDensity.current
    val textScale = AppLanguages.forCode(language).textScale
    val scaledDensity = remember(baseDensity, textScale) {
        Density(baseDensity.density, baseDensity.fontScale * textScale)
    }
    CompositionLocalProvider(
        LocalStrings provides stringsFor(language),
        LocalScreenText provides screenText,
        LocalToast provides toast,
        LocalDensity provides scaledDensity,
        LocalOpenBible provides { ref -> nav.navigate(Destination.BibleChapter(ref.book, ref.chapter, ref.verse)) },
    ) {
        // System back (Android button/gesture, iOS edge swipe) pops the in-app stack; at the root
        // it falls through to the platform, which leaves the app. The common BackHandler is
        // deprecated for NavigationEventHandler, which has no common Compose artifact here yet.
        @Suppress("DEPRECATION")
        BackHandler(enabled = nav.canGoBack) { nav.back() }

        val destination = nav.current
        val navDirection = nav.lastDirection
        // The Bible reader is full-screen reading: no bottom bar on the chapter page itself.
        val showBottomBar = destination in TAB_DESTINATIONS ||
            (destination.isBibleDestination && destination !is Destination.BibleChapter)

        // The bar waits for the splash to finish fading into Home, then fades in itself. Shown at
        // once, it sat over the green splash while Home was still drawing its first frame.
        val navTransition = updateTransition(destination, label = "screenNavigation")
        val handingOffFromSplash = navTransition.currentState is Destination.Splash
        val barAlpha by animateFloatAsState(
            targetValue = if (handingOffFromSplash) 0f else 1f,
            animationSpec = tween(durationMillis = 250),
            label = "barAlpha",
        )

        // The tour opens by itself once, as soon as Home has settled after the splash or the intro.
        val homeSettled = navTransition.currentState == Destination.Home && destination == Destination.Home
        LaunchedEffect(homeSettled, launchLink) {
            if (!homeSettled || launchLink != null || tour.isActive) return@LaunchedEffect
            if (repository.getPreference(PreferenceKeys.TOUR_SEEN) == "true") return@LaunchedEffect
            delay(TOUR_START_DELAY_MS)
            tour.start()
        }
        // While the tour explains the app, screen readers should only meet the tour's own card.
        val behindTour = if (tour.isActive) Modifier.clearAndSetSemantics { } else Modifier

        CompositionLocalProvider(LocalTourState provides tour) {
        Box(modifier = Modifier.fillMaxSize().nestedScroll(navBarScrollConnection)) {
            navTransition.AnimatedContent(
                modifier = Modifier.fillMaxSize().then(behindTour),
                transitionSpec = {
                    // One rule for the whole app rather than a list of screen pairs: any push
                    // (a card with a chevron, a list row, a hub section) brings the new page in
                    // from the right over the old one, which drifts a quarter-width left; a back
                    // reverses it. Tab changes and the splash handoff have no direction and so
                    // no slide.
                    val push = tween<IntOffset>(durationMillis = 260, easing = LinearOutSlowInEasing)
                    val pop = tween<IntOffset>(durationMillis = 240, easing = FastOutSlowInEasing)
                    when {
                        initialState is Destination.Splash ->
                            fadeIn(tween(durationMillis = 350))
                                .togetherWith(fadeOut(tween(durationMillis = 350))) using null

                        navDirection == NavDirection.PUSH ->
                            slideInHorizontally(push) { fullWidth -> fullWidth }
                                .togetherWith(
                                    slideOutHorizontally(push) { fullWidth -> -fullWidth / 4 },
                                )
                                .also { it.targetContentZIndex = 1f } using null

                        navDirection == NavDirection.POP ->
                            slideInHorizontally(pop) { fullWidth -> -fullWidth / 4 }
                                .togetherWith(
                                    slideOutHorizontally(pop) { fullWidth -> fullWidth },
                                )
                                // Keep the page being uncovered underneath the one sliding away.
                                .also { it.targetContentZIndex = -1f } using null

                        else -> (EnterTransition.None togetherWith ExitTransition.None) using null
                    }
                },
            ) { animatedDestination ->
            when (val current = animatedDestination) {
                is Destination.Splash -> SplashScreen(
                    isFirstRun = !onboardingComplete,
                    repository = repository,
                    playIntro = playIntro,
                ) { firstRun ->
                    StartupIntro.shownThisProcess = true
                    nav.resetTo(if (firstRun) Destination.LanguageStartup else Destination.Home)
                }

                is Destination.LanguageStartup -> LanguageScreenStartup(currentLanguage = language) { code ->
                    language = code
                    repository.setPreference(PreferenceKeys.LANGUAGE, code)
                    nav.navigate(Destination.Intro)
                }

                is Destination.LanguageSettings -> LanguageScreen(
                    currentLanguage = language,
                    onSelect = { code ->
                        language = code
                        repository.setPreference(PreferenceKeys.LANGUAGE, code)
                    },
                    onBack = nav::back,
                )

                is Destination.Intro -> IntroScreen {
                    repository.setPreference(PreferenceKeys.ONBOARDING_COMPLETE, "true")
                    nav.resetTo(Destination.Home)
                }

                is Destination.Home -> HomeScreen(
                    repository = repository,
                    language = language,
                    onItemSelected = { item: ContentSummary -> nav.navigate(Destination.EntityDetail(item.type, item.id)) },
                    onOpenPrayer = { slug -> nav.navigate(Destination.PrayerDetail(slug)) },
                    onOpenRosary = { nav.navigate(Destination.RosaryScreen) },
                    onOpenMass = { nav.navigate(Destination.CelebrateMass) },
                    onOpenHours = { nav.navigate(Destination.LiturgyOfHours) },
                    onOpenFeastCalendar = { nav.navigate(Destination.FeastCalendar) },
                    onOpenMassFinder = { nav.navigate(Destination.MassFinder()) },
                    onOpenPilgrimage = { id -> nav.navigate(Destination.PilgrimagePlan(id)) },
                    onOpenNews = {
                        // "See all" starts at the top; coming back from an item keeps the place.
                        newsFilter = NewsFilter.LATEST
                        newsListState.requestScrollToItem(0)
                        nav.navigate(Destination.News)
                    },
                    onOpenNewsItem = { id -> nav.navigate(Destination.NewsDetail(id)) },
                    scrollState = homeScrollState,
                    memory = homeMemory,
                )

                is Destination.Explore -> ExploreScreen(
                    repository = repository,
                    language = language,
                    onCategorySelected = { type -> nav.navigate(Destination.EntityList(type)) },
                    onVestmentsSelected = { nav.navigate(Destination.Vestments) },
                    onFeastCalendarSelected = { nav.navigate(Destination.FeastCalendar) },
                    onQuizSelected = { nav.navigate(Destination.QuizHome) },
                    onPilgrimagesSelected = { nav.navigate(Destination.Pilgrimages) },
                    onHubSelected = { hub -> nav.navigate(Destination.Hub(hub.id)) },
                    listState = exploreScrollState,
                    initialData = exploreData,
                    onDataLoaded = { exploreData = it },
                )

                is Destination.FeastCalendar -> FeastCalendarScreen(
                    language = language,
                    profile = OrdoProfile.fromPreference(repository.getPreference("ordo_profile"), language),
                    onBack = nav::back,
                )

                is Destination.MassFinder -> MassFinderScreen(language = language, start = current.place, onBack = nav::back)

                is Destination.Pilgrimages -> PilgrimagesScreen(
                    repository = repository,
                    language = language,
                    onNew = { nav.navigate(Destination.PilgrimageForm()) },
                    onOpen = { id -> nav.navigate(Destination.PilgrimagePlan(id)) },
                    onOpenGroup = { gid -> nav.navigate(Destination.GroupSignIn(Destination.Group(gid))) },
                    onJoin = { nav.navigate(Destination.GroupSignIn(Destination.JoinGroup())) },
                    onPublic = { nav.navigate(Destination.PublicPilgrimages) },
                    onReview = { nav.navigate(Destination.ListingReview) },
                    onAccount = { nav.navigate(Destination.GroupSignIn(Destination.GroupAccount)) },
                    onRemindersChanged = { done -> if (anyReminderOn(repository)) refreshReminders(done) },
                    onBack = nav::back,
                )

                is Destination.PilgrimagePlan -> PilgrimageScreen(
                    id = current.id,
                    repository = repository,
                    language = language,
                    onEdit = { nav.navigate(Destination.PilgrimageForm(id = current.id)) },
                    onMakeGroup = { nav.navigate(Destination.GroupSignIn(Destination.CreateGroup(current.id))) },
                    onOpenGroup = { gid -> nav.navigate(Destination.GroupSignIn(Destination.Group(gid))) },
                    onOpenLink = { link -> link.destination()?.let(nav::navigate) },
                    onFindMass = { place -> nav.navigate(Destination.MassFinder(place)) },
                    onRemindersChanged = ::refreshReminders,
                    onBack = nav::back,
                )

                is Destination.GroupSignIn -> GroupSignInScreen(
                    language = language,
                    onReady = { nav.replace(current.next) },
                    onBack = nav::back,
                )

                is Destination.Group -> GroupScreen(
                    id = current.id,
                    repository = repository,
                    language = language,
                    onOpenLink = { link -> link.destination()?.let(nav::navigate) },
                    onFindMass = { place -> nav.navigate(Destination.MassFinder(place)) },
                    onOpenPlan = { id -> nav.navigate(Destination.PilgrimagePlan(id)) },
                    onListing = { nav.navigate(Destination.ListingForm(current.id)) },
                    onAccount = { nav.navigate(Destination.GroupAccount) },
                    onGone = nav::back,
                    onBack = nav::back,
                )

                is Destination.CreateGroup -> CreateGroupScreen(
                    planId = current.planId,
                    repository = repository,
                    onCreated = { gid -> nav.replace(Destination.Group(gid)) },
                    onBack = nav::back,
                )

                is Destination.JoinGroup -> JoinGroupScreen(
                    code = current.code,
                    onJoined = { gid -> nav.replace(Destination.Group(gid)) },
                    onBack = nav::back,
                )

                is Destination.GroupAccount -> GroupAccountScreen(
                    language = language,
                    onDeleted = { while (nav.canGoBack && nav.current.isGroupPage) nav.back() },
                    onBack = nav::back,
                )

                is Destination.PublicPilgrimages -> PublicPilgrimagesScreen(
                    language = language,
                    onSignIn = { nav.navigate(Destination.GroupSignIn(Destination.PublicPilgrimages)) },
                    onBack = nav::back,
                )

                is Destination.ListingForm -> ListingFormScreen(groupId = current.groupId, language = language, onBack = nav::back)

                is Destination.ListingReview -> ListingReviewScreen(onBack = nav::back)

                is Destination.PilgrimageForm -> PilgrimageFormScreen(
                    id = current.id,
                    startPlace = current.place,
                    repository = repository,
                    language = language,
                    onSaved = { id ->
                        // Back leads to where the form was opened from, not to the form.
                        nav.back()
                        if (current.id == null) nav.navigate(Destination.PilgrimagePlan(id))
                    },
                    onRemindersChanged = { done -> if (anyReminderOn(repository)) refreshReminders(done) },
                    onBack = nav::back,
                )

                is Destination.Vestments -> VestmentsScreen(
                    onBackClick = nav::back,
                    listState = vestmentsScrollState,
                )

                is Destination.Hub -> {
                    HubScreen(
                        hubId = current.hubId,
                        repository = repository,
                        language = language,
                        onBack = nav::back,
                        onSectionSelected = { section ->
                            when (section.id) {
                                "cat.sacraments" -> nav.navigate(Destination.SacramentsScreen)
                                "mass.procession" -> nav.navigate(Destination.ProcessionScreen)
                                else -> nav.navigate(Destination.HubSection(current.hubId, section.id))
                            }
                        },
                        onArticleSelected = { articleId -> nav.navigate(Destination.HubArticle(current.hubId, articleId)) },
                        listState = hubScrollStates.getOrPut(current.hubId) { LazyListState() },
                        initialDetail = hubDetails[current.hubId],
                        initialStrings = hubStringsCache[current.hubId],
                        initialHeaderHeightPx = hubHeaderHeights[current.hubId] ?: 0,
                        onDetailLoaded = { hubDetails[current.hubId] = it },
                        onStringsLoaded = { hubStringsCache[current.hubId] = it },
                        onHeaderHeightChanged = { hubHeaderHeights[current.hubId] = it },
                    )
                }

                is Destination.HubSection -> {
                    SaveablePage(repository, SavedKind.SECTION, SavedPageId.of(current.hubId, current.sectionId)) {
                        HubSectionScreen(
                            hubId = current.hubId,
                            sectionId = current.sectionId,
                            repository = repository,
                            language = language,
                            onBack = nav::back,
                            onArticleSelected = { article -> nav.navigate(Destination.HubArticle(current.hubId, article.id)) },
                            onEntityRefSelected = { ref -> navigateToHubEntityRef(nav, current.hubId, ref) },
                            listState = hubSectionScrollStates.getOrPut(current.sectionId) { LazyListState() },
                            initialArticles = hubSectionArticles[current.sectionId],
                            initialStrings = hubSectionStringsCache[current.sectionId],
                            initialHeaderHeightPx = hubSectionHeaderHeights[current.sectionId] ?: 0,
                            onArticlesLoaded = { hubSectionArticles[current.sectionId] = it },
                            onStringsLoaded = { hubSectionStringsCache[current.sectionId] = it },
                            onHeaderHeightChanged = { hubSectionHeaderHeights[current.sectionId] = it },
                        )
                    }
                }

                is Destination.HubArticle -> {
                    SaveablePage(repository, SavedKind.ARTICLE, SavedPageId.of(current.hubId, current.articleId)) {
                        HubArticleScreen(
                            articleId = current.articleId,
                            repository = repository,
                            language = language,
                            onBack = nav::back,
                            onEntityRefSelected = { ref -> navigateToHubEntityRef(nav, current.hubId, ref) },
                            onDocumentKindSelected = { kind -> nav.navigate(Destination.DocumentIndex(kind)) },
                            listState = hubArticleScrollStates.getOrPut(current.articleId) { LazyListState() },
                            initialArticle = hubArticleDetails[current.articleId],
                            initialStrings = hubArticleStringsCache[current.articleId],
                            initialHeaderHeightPx = hubArticleHeaderHeights[current.articleId] ?: 0,
                            onArticleLoaded = { hubArticleDetails[current.articleId] = it },
                            onStringsLoaded = { hubArticleStringsCache[current.articleId] = it },
                            onHeaderHeightChanged = { hubArticleHeaderHeights[current.articleId] = it },
                        )
                    }
                }

                is Destination.DocumentIndex -> {
                    DocumentIndexScreen(
                        kind = current.kind,
                        repository = repository,
                        language = language,
                        onBack = nav::back,
                        onDocumentSelected = { item: ContentSummary ->
                            nav.navigate(Destination.EntityDetail(item.type, item.id))
                        },
                        listState = documentIndexScrollStates.getOrPut(current.kind) { LazyListState() },
                    )
                }

                is Destination.EntityList -> {
                    val listKey = current.type to language
                    EntityListScreen(
                        type = current.type,
                        repository = repository,
                        language = language,
                        onBack = nav::back,
                        onItemSelected = { item: ContentSummary -> nav.navigate(Destination.EntityDetail(item.type, item.id)) },
                        listState = entityListScrollStates.getOrPut(listKey) { LazyListState() },
                        initialItems = entityListItemCaches[listKey],
                        initialSelectedCentury = entityListSelectedCenturies[listKey],
                        initialHeaderHeightPx = entityListHeaderHeights[listKey] ?: 0,
                        onItemsLoaded = { entityListItemCaches[listKey] = it },
                        onCenturySelectionChanged = { century ->
                            if (century == null) {
                                entityListSelectedCenturies.remove(listKey)
                            } else {
                                entityListSelectedCenturies[listKey] = century
                            }
                        },
                        onHeaderHeightChanged = { entityListHeaderHeights[listKey] = it },
                    )
                }

                is Destination.EntityDetail -> EntityDetailScreen(
                    type = current.type,
                    id = current.id,
                    repository = repository,
                    language = language,
                    onBack = nav::back,
                    onRelatedSelected = { related: RelatedItem -> nav.navigate(Destination.EntityDetail(related.type, related.id)) },
                    onPlanPilgrimage = { place -> nav.navigate(Destination.PilgrimageForm(place = place)) },
                )

                is Destination.PrayersHome -> PrayersHomeScreen(
                    repository = repository,
                    language = language,
                    favorites = prayersFavorites,
                    byCategory = prayersByCategory,
                    onDataLoaded = { favorites, byCategory ->
                        prayersFavorites = favorites
                        prayersByCategory = byCategory
                    },
                    onOpenPrayer = { slug -> nav.navigate(Destination.PrayerDetail(slug)) },
                    onOpenRosary = { nav.navigate(Destination.RosaryScreen) },
                    onOpenStations = { nav.navigate(Destination.StationsScreen) },
                    onOpenConfession = { nav.navigate(Destination.GuidedConfession) },
                    onOpenNovenas = { nav.navigate(Destination.Novenas) },
                    onOpenIntentions = { nav.navigate(Destination.Intentions) },
                    quickSection = prayersQuickSection,
                    onQuickSectionChange = { prayersQuickSection = it },
                    quickSectionState = prayersQuickSectionScrollState,
                    scrollState = prayersHomeScrollState,
                )

                is Destination.PrayerDetail -> PrayerDetailScreen(
                    slug = current.slug,
                    repository = repository,
                    language = language,
                    onRemindersChanged = ::refreshReminders,
                    onBack = nav::back,
                )

                is Destination.Novenas -> NovenasScreen(
                    repository = repository,
                    language = language,
                    onOpenPrayer = { slug -> nav.navigate(Destination.PrayerDetail(slug)) },
                    onBack = nav::back,
                )

                is Destination.Intentions -> IntentionsScreen(
                    repository = repository,
                    onRemindersChanged = ::refreshReminders,
                    onBack = nav::back,
                )

                is Destination.RosaryScreen -> RosaryScreen(
                    repository = repository,
                    sessionRepository = container.rosarySessionRepository,
                    carouselOnLeft = false,
                    language = language,
                    onBack = nav::back,
                )

                is Destination.StationsScreen -> StationsScreen(
                    language = language,
                    onBack = nav::back,
                    listState = stationsScrollState,
                )

                is Destination.SacramentsScreen -> SacramentsScreen(
                    language = language,
                    onBack = nav::back,
                    listState = sacramentsScrollState,
                )

                is Destination.CelebrateMass -> CelebrateMassScreen(
                    repository = repository,
                    language = language,
                    onBack = nav::back,
                )

                is Destination.LiturgyOfHours -> LiturgyOfHoursScreen(onBack = nav::back)

                is Destination.BibleHome -> BibleHomeScreen(
                    repository = repository,
                    onBack = if (nav.canGoBack) nav::back else null,
                    onOpenChapter = { ref -> nav.navigate(Destination.BibleChapter(ref.book, ref.chapter, ref.verse)) },
                    onOpenBookmarks = { nav.navigate(Destination.BibleBookmarks) },
                    onOpenPlans = { nav.navigate(Destination.BiblePlans) },
                    language = language,
                )

                is Destination.BiblePlans -> BiblePlansScreen(
                    repository = repository,
                    onOpenPlan = { plan -> nav.navigate(Destination.BiblePlanDetail(plan.id)) },
                    onBack = nav::back,
                )

                is Destination.BiblePlanDetail -> BiblePlanScreen(
                    planId = current.planId,
                    repository = repository,
                    language = language,
                    onOpenChapter = { ref -> nav.navigate(Destination.BibleChapter(ref.book, ref.chapter)) },
                    onReminderChanged = ::refreshReminders,
                    onBack = nav::back,
                )

                is Destination.GuidedConfession -> GuidedConfessionScreen(
                    repository = repository,
                    language = language,
                    onBack = nav::back,
                )

                is Destination.QuizHome -> QuizHomeScreen(
                    repository = repository,
                    language = language,
                    onOpenTopic = { topic -> nav.navigate(Destination.Quiz(topic.id)) },
                    onOpenMonthly = { id -> nav.navigate(Destination.Quiz(id)) },
                    onBack = nav::back,
                )

                is Destination.Quiz -> QuizScreen(
                    topicId = current.topicId,
                    repository = repository,
                    language = language,
                    onBack = nav::back,
                )

                is Destination.Backup -> BackupScreen(
                    database = container.database,
                    onRestored = {
                        language = repository.getPreference(PreferenceKeys.LANGUAGE) ?: language
                        themeMode = ThemeMode.fromStorageKey(repository.getPreference(PreferenceKeys.THEME_MODE))
                        if (anyReminderOn(repository) || notificationsEnabled) refreshReminders()
                    },
                    onBack = nav::back,
                )

                is Destination.BibleChapter -> BibleChapterScreen(
                    repository = repository,
                    start = BibleRef(current.code, current.chapter, current.verse),
                    onBack = nav::back,
                )

                is Destination.BibleBookmarks -> BibleBookmarksScreen(
                    repository = repository,
                    onBack = nav::back,
                    onOpenChapter = { ref -> nav.navigate(Destination.BibleChapter(ref.book, ref.chapter, ref.verse)) },
                )

                is Destination.ProcessionScreen -> ProcessionScreen(
                    language = language,
                    onBack = nav::back,
                    listState = processionScrollState,
                )

                is Destination.Search -> SearchScreen(
                    repository = repository,
                    language = language,
                    onResultSelected = { result -> nav.navigate(result.target.destination()) },
                    landingListState = searchLandingScrollState,
                    resultsListState = searchResultsScrollState,
                )

                is Destination.Saved -> SavedScreen(
                    repository = repository,
                    language = language,
                    onBack = nav::back,
                    onItemSelected = { item: SavedItem -> item.destination()?.let(nav::navigate) },
                    listState = savedScrollState,
                )

                is Destination.Settings -> SettingsScreen(
                    language = language,
                    themeMode = themeMode,
                    notificationsEnabled = notificationsEnabled,
                    remindersOn = anyReminderOn(repository),
                    onOpenLanguage = { nav.navigate(Destination.LanguageSettings) },
                    onOpenAppearance = { nav.navigate(Destination.Appearance) },
                    onOpenNotifications = { nav.navigate(Destination.Notifications) },
                    onOpenSaved = { nav.navigate(Destination.Saved) },
                    onOpenAbout = { nav.navigate(Destination.About) },
                    onOpenFeedback = { nav.navigate(Destination.Feedback) },
                    onOpenBackup = { nav.navigate(Destination.Backup) },
                    onStartTour = tour::start,
                    profileName = remember(current) {
                        ProfileStore(repository).load().let { "${it.firstName} ${it.surname}".trim().ifEmpty { null } }
                    },
                    onOpenProfile = { nav.navigate(Destination.Profile) },
                )

                is Destination.Appearance -> AppearanceScreen(
                    selected = themeMode,
                    onSelect = { mode ->
                        themeMode = mode
                        repository.setPreference(PreferenceKeys.THEME_MODE, mode.storageKey)
                    },
                    onBack = nav::back,
                )

                is Destination.Notifications -> NotificationsScreen(
                    repository = repository,
                    onRemindersChanged = ::refreshReminders,
                    enabled = notificationsEnabled,
                    permissionDenied = notificationsPermissionDenied,
                    onToggle = { enable ->
                        if (enable) {
                            refreshFeastNotifications { granted -> if (granted) toast.show(screenText["screen.toast.feasts_on"]) }
                        } else {
                            notificationsEnabled = false
                            refreshReminders()
                            toast.show(screenText["screen.toast.feasts_off"])
                            notificationsPermissionDenied = false
                            repository.setPreference(PreferenceKeys.NOTIFICATIONS_ENABLED, "false")
                        }
                    },
                    onBack = nav::back,
                )

                is Destination.About -> AboutScreen(onBack = nav::back)

                is Destination.Feedback -> FeedbackScreen(onBack = nav::back)

                is Destination.Profile -> ProfileScreen(
                    repository = repository,
                    language = language,
                    onChanged = { if (notificationsEnabled) refreshFeastNotifications() },
                    onBack = nav::back,
                )

                is Destination.News -> NewsScreen(
                    repository = repository,
                    language = language,
                    onOpenItem = { id -> nav.navigate(Destination.NewsDetail(id)) },
                    filter = newsFilter,
                    onFilterChange = { newsFilter = it },
                    listState = newsListState,
                    onBack = nav::back,
                )

                is Destination.NewsDetail -> NewsDetailScreen(repository, current.id, language, nav::back)
            }
            }

            // Floating pill nav bar, ported from Itinera's SlidingPillBar — an
            // overlay above the content rather than a docked Scaffold bottomBar,
            // so screens scroll underneath it.
            if (showBottomBar) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 16.dp)
                        .graphicsLayer {
                            alpha = barAlpha
                            scaleX = animatedBarScale
                            scaleY = animatedBarScale
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                        .then(behindTour),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isSearch = nav.current == Destination.Search
                    BottomNavBar(
                        selected = if (isSearch) null else nav.selectedTab,
                        onSelect = nav::selectTab,
                        modifier = Modifier.weight(1f)
                    )
                    FloatingSearchButton(
                        onClick = { nav.navigate(Destination.Search) },
                        isSelected = isSearch
                    )
                }
            }

            ToastHost(
                state = toast,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(horizontal = 16.dp)
                    .padding(bottom = if (showBottomBar) 96.dp else 28.dp),
            )

            TourOverlay(
                tour = tour,
                language = language,
                onShow = { step ->
                    if (nav.current != step.screen.destination) nav.selectTab(step.screen)
                    when (step.screen) {
                        Tab.HOME -> homeScrollState.scrollTo(0)
                        Tab.EXPLORE -> exploreScrollState.scrollToItem(0)
                        Tab.PRAYERS -> prayersHomeScrollState.scrollToItem(0)
                        Tab.BIBLE, Tab.SETTINGS -> Unit // Both open at their top.
                    }
                },
                onFinish = {
                    repository.setPreference(PreferenceKeys.TOUR_SEEN, "true")
                    tour.close()
                    coroutineScope.launch { homeScrollState.scrollTo(0) }
                    nav.selectTab(Tab.HOME)
                },
            )
        }
        }
    }
    }
}

/** The page a saved item was saved from. */
private fun PilgrimLink.destination(): Destination? = when (kind) {
    PilgrimLink.PRAYER -> if (id == HOLY_ROSARY_ID) Destination.RosaryScreen else Destination.PrayerDetail(id)
    PilgrimLink.STATIONS -> Destination.StationsScreen
    PilgrimLink.CONFESSION -> Destination.GuidedConfession
    else -> place?.let { Destination.EntityDetail(it, id) }
}

private fun SavedItem.destination(): Destination? = when (kind) {
    SavedKind.PRAYER -> if (id == HOLY_ROSARY_ID) Destination.RosaryScreen else Destination.PrayerDetail(id)
    SavedKind.VERSE -> BibleRef.parse(id)?.let { Destination.BibleChapter(it.book, it.chapter, it.verse) }
    SavedKind.ARTICLE -> SavedPageId.parse(id).let { (hub, article) -> Destination.HubArticle(hub, article) }
    SavedKind.SECTION -> SavedPageId.parse(id).let { (hub, section) -> Destination.HubSection(hub, section) }
    SavedKind.ENTITY -> type?.let { Destination.EntityDetail(it, id) }
}

/**
 * Routes a hub entity link/hotspot target (docs/briefs/topic-hubs.md, T5) onto an existing
 * screen where one exists. DOCUMENT/COUNCIL/ARTWORK/PLACE have no destination yet — they're the
 * COLLECTION-layout sections' territory (papal_documents etc.), not part of this hub; a tap is a
 * no-op rather than a crash until that's built.
 */
private fun navigateToHubEntityRef(nav: AppNavController, hubId: String, ref: EntityRef) {
    when (ref.type) {
        EntityType.ARTICLE -> nav.navigate(Destination.HubArticle(hubId, ref.id))
        EntityType.POPE -> nav.navigate(Destination.EntityDetail(ContentType.POPE, ref.id))
        EntityType.SAINT -> nav.navigate(Destination.EntityDetail(ContentType.SAINT, ref.id))
        EntityType.CHURCH -> nav.navigate(Destination.EntityDetail(ContentType.CHURCH, ref.id))
        EntityType.PRAYER -> nav.navigate(Destination.PrayerDetail(ref.id))
        EntityType.DOCUMENT -> nav.navigate(Destination.EntityDetail(ContentType.DOCUMENT, ref.id))
        EntityType.COUNCIL, EntityType.ARTWORK, EntityType.PLACE -> Unit
    }
}
