package com.ynotlabs.cathopedia.ui.screens.home

import com.ynotlabs.cathopedia.ui.tour.TourTarget
import com.ynotlabs.cathopedia.ui.tour.tourTarget
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import com.ynotlabs.cathopedia.ui.theme.LocalIsDarkTheme
import com.ynotlabs.cathopedia.ui.theme.imageFade
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.liturgical.FeastCalendar
import com.ynotlabs.cathopedia.liturgical.FeastCalendarEntry
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.liturgical.OrdoProfile
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.width
import com.ynotlabs.cathopedia.i18n.Strings
import com.ynotlabs.cathopedia.model.ContentCategory
import com.ynotlabs.cathopedia.model.ContentType
import com.ynotlabs.cathopedia.model.HubSummary
import com.ynotlabs.cathopedia.ui.displayName
import com.ynotlabs.cathopedia.ui.label
import org.jetbrains.compose.resources.DrawableResource
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.quizzes_icon
import com.ynotlabs.cathopedia.resources.pilgrimage_icon
import com.ynotlabs.cathopedia.resources.explore_pilgrimages
import com.ynotlabs.cathopedia.resources.explore_apostles
import com.ynotlabs.cathopedia.resources.explore_churches
import com.ynotlabs.cathopedia.resources.explore_eucharistic
import com.ynotlabs.cathopedia.resources.explore_catechism
import com.ynotlabs.cathopedia.resources.explore_biblical
import com.ynotlabs.cathopedia.resources.biblical_characters_icon
import com.ynotlabs.cathopedia.resources.explore_religious_orders
import com.ynotlabs.cathopedia.resources.explore_feasts
import com.ynotlabs.cathopedia.resources.explore_feast_calendar
import com.ynotlabs.cathopedia.resources.explore_quizzes
import com.ynotlabs.cathopedia.resources.explore_bg
import com.ynotlabs.cathopedia.resources.explore_holy_see
import com.ynotlabs.cathopedia.resources.explore_marian
import com.ynotlabs.cathopedia.resources.explore_popes
import com.ynotlabs.cathopedia.resources.explore_priesthood
import com.ynotlabs.cathopedia.resources.explore_saints
import com.ynotlabs.cathopedia.resources.holy_see_icon
import com.ynotlabs.cathopedia.resources.catechism_icon
import com.ynotlabs.cathopedia.resources.saints_icon
import com.ynotlabs.cathopedia.resources.popes_icon
import com.ynotlabs.cathopedia.resources.priesthood_icon
import com.ynotlabs.cathopedia.resources.apostles_icon
import com.ynotlabs.cathopedia.resources.churches_shrines_icon
import com.ynotlabs.cathopedia.resources.marian_apparitions_icon
import com.ynotlabs.cathopedia.resources.eucharistic_miracles_icon
import com.ynotlabs.cathopedia.resources.liturgical_feasts_icon
import com.ynotlabs.cathopedia.resources.feast_calendar_icon
import com.ynotlabs.cathopedia.resources.explore_vestments
import com.ynotlabs.cathopedia.resources.explore_sacred_symbols
import com.ynotlabs.cathopedia.resources.sacred_symbols_icon
import com.ynotlabs.cathopedia.resources.explore_holymass
import com.ynotlabs.cathopedia.resources.holy_mass_icon
import com.ynotlabs.cathopedia.resources.liturgical_vestments_icon
import com.ynotlabs.cathopedia.resources.religious_order_icon
import com.ynotlabs.cathopedia.resources.nav_search
import com.ynotlabs.cathopedia.ui.components.WordFitText
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlin.math.roundToInt

/** Everything the Explore screen loads once: the hub cards and the per-type tile counts. */
data class ExploreData(
    val counts: Map<ContentType, Int>,
    val hubs: List<HubSummary>,
    val hubStrings: Map<String, String>,
)

/**
 * Loads what Explore needs. Called from App.kt at startup, while the splash is still up, so the
 * tab has its hubs before it is ever opened; the screen itself only calls this if that has not
 * happened yet.
 */
suspend fun loadExploreData(repository: CathopediaRepository, language: String): ExploreData {
    val hubs = repository.listHubs()
    val keys = hubs.flatMap { listOfNotNull(it.titleKey, it.subtitleKey) }.toSet()
    return ExploreData(
        counts = repository.contentCounts(language),
        hubs = hubs,
        hubStrings = repository.resolveHubStrings(keys, language),
    )
}

@Composable
fun ExploreScreen(
    repository: CathopediaRepository,
    language: String,
    onCategorySelected: (ContentType) -> Unit,
    onVestmentsSelected: () -> Unit,
    onFeastCalendarSelected: () -> Unit = {},
    onPilgrimagesSelected: () -> Unit = {},
    onQuizSelected: () -> Unit = {},
    onHubSelected: (HubSummary) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    initialData: ExploreData? = null,
    onDataLoaded: (ExploreData) -> Unit = {},
) {
    val s = LocalStrings.current
    val t = LocalScreenText.current
    var query by remember { mutableStateOf("") }
    // Seeded from the caller's cache so returning to Explore paints the hubs in the first
    // frame; without it every visit started empty and the tab appeared to load late.
    var data by remember(language) { mutableStateOf(initialData) }

    LaunchedEffect(language) {
        if (data != null) return@LaunchedEffect
        val loaded = loadExploreData(repository, language)
        data = loaded
        onDataLoaded(loaded)
    }

    val counts = data?.counts.orEmpty()
    val hubs = data?.hubs.orEmpty()
    val hubStrings = data?.hubStrings.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        state = listState,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            bottom = 120.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ExploreHero(query) { query = it }
        }

        // Explore is grouped by topic: the Church, what we believe, then the people, feasts,
        // events and places. The hub and feature cards only show when not searching.
        val hubById = hubs.associateBy { it.id }
        val showFeatures = hubs.isNotEmpty() && query.isBlank()
        val hubTitle: (HubSummary) -> String = { hub ->
            if (hub.id == "mass") t["screen.explore.catholic_church"] else hubStrings[hub.titleKey].orEmpty()
        }
        // The Mass hub is shown as "The Catholic Church" here, so it needs its own subtitle.
        val hubSubtitle: (HubSummary) -> String? = { hub ->
            if (hub.id == "mass") t["screen.explore.catholic_church.subtitle"]
            else hub.subtitleKey?.let { hubStrings[it] }
        }

        if (showFeatures) {
            item { ExploreSectionHeader(s.exploreChurchHeader.uppercase()) }
            hubById["holy_see"]?.let { hub ->
                item(key = hub.id) {
                    Box(Modifier.tourTarget(TourTarget.EXPLORE_HUB)) {
                        HubExploreCard(hub = hub, title = hubTitle(hub), subtitle = hubSubtitle(hub), onClick = { onHubSelected(hub) })
                    }
                }
            }
            hubPairItem("church_pair", listOfNotNull(hubById["mass"], hubById["priesthood"]), hubTitle, hubSubtitle, onHubSelected)
            val placed = setOf("catechism", "biblical", "symbols", "holy_see", "mass", "priesthood")
            items(hubs.filterNot { it.id in placed }, key = { it.id }) { hub ->
                HubExploreCard(hub = hub, title = hubTitle(hub), subtitle = hubSubtitle(hub), onClick = { onHubSelected(hub) })
            }

            item { ExploreSectionHeader(s.exploreFaithHeader.uppercase()) }
            hubById["catechism"]?.let { hub ->
                item(key = hub.id) {
                    HubExploreCard(hub = hub, title = hubTitle(hub), subtitle = hubSubtitle(hub), onClick = { onHubSelected(hub) })
                }
            }
            hubPairItem("faith_pair", listOfNotNull(hubById["biblical"], hubById["symbols"]), hubTitle, hubSubtitle, onHubSelected)
            item(key = "quizzes") {
                ArtExploreCard(
                    title = t["screen.quiz.title"],
                    subtitle = t["screen.quiz.card"],
                    artwork = Res.drawable.explore_quizzes,
                    icon = Res.drawable.quizzes_icon,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onQuizSelected,
                    fadeStrength = 0.5f,
                )
            }
        }

        val categoryOrder = listOf(ContentCategory.PEOPLE, ContentCategory.FEASTS, ContentCategory.EVENTS, ContentCategory.PLACES)
        val categories = categoryOrder.filter { it in ContentCategory.browsable } +
            ContentCategory.browsable.filterNot { it in categoryOrder }
        categories.forEach { category ->
            val visibleTypes = category.types.filter { type ->
                query.isBlank() || type.displayName(s).contains(query, ignoreCase = true)
            }

            if (visibleTypes.isNotEmpty()) {
                item {
                    ExploreSectionHeader(category.label(s).uppercase())
                }

                when (category) {
                    ContentCategory.PEOPLE -> {
                        item {
                            PeopleSection(
                                types = visibleTypes,
                                counts = counts,
                                onCategorySelected = onCategorySelected,
                            )
                        }
                    }

                    ContentCategory.EVENTS -> {
                        item {
                            EventsSection(
                                types = visibleTypes,
                                counts = counts,
                                onCategorySelected = onCategorySelected,
                                onVestmentsSelected = onVestmentsSelected,
                            )
                        }
                    }

                    ContentCategory.FEASTS -> {
                        if (showFeatures) {
                            item(key = "feast_calendar") {
                                FeastCalendarCard(
                                    language = language,
                                    profile = OrdoProfile.fromPreference(repository.getPreference("ordo_profile"), language),
                                    onClick = onFeastCalendarSelected,
                                )
                            }
                        }
                        item {
                            EventsSection(
                                types = visibleTypes,
                                counts = counts,
                                onCategorySelected = onCategorySelected,
                                onVestmentsSelected = onVestmentsSelected,
                            )
                        }
                    }

                    else -> {
                        visibleTypes.forEach { type ->
                            item {
                                WideExploreCard(
                                    type = type,
                                    count = counts[type] ?: 0,
                                    onClick = { onCategorySelected(type) },
                                )
                            }
                        }
                        if (category == ContentCategory.PLACES && showFeatures) {
                            item(key = "pilgrimages") {
                                ArtExploreCard(
                                    title = t["screen.pilgrimage.title"],
                                    subtitle = t["screen.pilgrimage.subtitle"],
                                    artwork = Res.drawable.explore_pilgrimages,
                                    icon = Res.drawable.pilgrimage_icon,
                                    accent = MaterialTheme.colorScheme.primary,
                                    onClick = onPilgrimagesSelected,
                                    // The wide pilgrims scene runs under the title, so a lighter fade keeps it visible.
                                    fadeStrength = 0.5f,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (query.isNotBlank()) {
            val hasAnyResult = ContentCategory.browsable.any { category ->
                category.types.any { it.displayName(s).contains(query, ignoreCase = true) }
            }

            if (!hasAnyResult) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 44.dp, bottom = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = s.exploreNoResultsFound,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.exploreTryAnotherCategory,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreHero(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val s = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 0.dp),
    ) {
        // Header artwork follows the same treatment as Settings:
        // artwork on the top-right with green fades keeping the text readable.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp),
        ) {
            Image(
                painter = themedPainter(Res.drawable.explore_bg),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxWidth(0.48f)
                    .height(126.dp)
                    .offset(y = (-10).dp),
                contentScale = ContentScale.Fit,
                alignment = Alignment.TopEnd,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.imageFade(1f),
                                MaterialTheme.colorScheme.background.imageFade(0.92f),
                                MaterialTheme.colorScheme.background.imageFade(0.42f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.imageFade(0.18f),
                                MaterialTheme.colorScheme.background.imageFade(0.94f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 14.dp, end = 150.dp),
            ) {
                Text(
                    text = s.exploreTitle,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 30.sp,
                    lineHeight = 38.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = s.exploreSubtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = s.exploreSearchPlaceholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                    fontSize = 14.sp,
                )
            },
            leadingIcon = {
                Image(
                    themedPainter(Res.drawable.nav_search),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            },
            shape = RoundedCornerShape(26.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                cursorColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        )
    }
}

/** Two hub cards side by side (or one beside an empty half). */
private fun LazyListScope.hubPairItem(
    key: String,
    pair: List<HubSummary>,
    title: (HubSummary) -> String,
    subtitle: (HubSummary) -> String?,
    onHubSelected: (HubSummary) -> Unit,
) {
    if (pair.isEmpty()) return
    item(key = key) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            pair.forEach { hub ->
                PortraitHubExploreCard(
                    hub = hub,
                    title = title(hub),
                    subtitle = subtitle(hub),
                    onClick = { onHubSelected(hub) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun ExploreSectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 0.dp, bottom = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.9.sp,
            modifier = Modifier.semantics { heading() },
        )

        Spacer(Modifier.size(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.48f)),
        )
    }
}

@Composable
private fun PeopleSection(
    types: List<ContentType>,
    counts: Map<ContentType, Int>,
    onCategorySelected: (ContentType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val featured = types.take(2)

        if (featured.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                featured.forEach { type ->
                    PortraitExploreCard(
                        type = type,
                        count = counts[type] ?: 0,
                        onClick = { onCategorySelected(type) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }

                if (featured.size == 1) {
                    Spacer(Modifier.weight(1f).fillMaxHeight())
                }
            }
        }

        types.drop(2).forEach { type ->
            WideExploreCard(
                type = type,
                count = counts[type] ?: 0,
                onClick = { onCategorySelected(type) },
            )
        }
    }
}

@Composable
private fun EventsSection(
    types: List<ContentType>,
    counts: Map<ContentType, Int>,
    onCategorySelected: (ContentType) -> Unit,
    onVestmentsSelected: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        types.chunked(2).forEach { rowTypes ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowTypes.forEach { type ->
                    EventExploreCard(
                        type = type,
                        count = counts[type] ?: 0,
                        onClick = { onCategorySelected(type) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }

                if (rowTypes.size == 1) {
                    val singleType = rowTypes.first()
                    if (singleType == ContentType.FEAST) {
                        VestmentsSectionCard(
                            onClick = onVestmentsSelected,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    } else {
                        Spacer(Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

/** Opens the year-by-year Feast Calendar, showing the next great feast. */
@Composable
private fun FeastCalendarCard(language: String, profile: OrdoProfile, onClick: () -> Unit) {
    val t = LocalScreenText.current
    val today = remember { LiturgicalCalendar.today() }
    val next by produceState<FeastCalendarEntry?>(null, language, profile) {
        value = FeastCalendar.year(today.year, profile, language, includeMemorials = false).firstOrNull { it.date >= today }
            ?: FeastCalendar.year(today.year + 1, profile, language, includeMemorials = false).firstOrNull()
    }
    ArtExploreCard(
        title = t["screen.feastcal.title"],
        subtitle = next?.let { "${it.name} · ${it.date.day} ${t["screen.saints.month.${it.date.month.ordinal + 1}"]}" }
            ?: t["screen.feastcal.explore_subtitle"],
        artwork = Res.drawable.explore_feast_calendar,
        icon = Res.drawable.feast_calendar_icon,
        accent = MaterialTheme.colorScheme.primary,
        onClick = onClick,
        // Wide art runs under the title, as on the Pilgrimages card.
        fadeStrength = 0.5f,
    )
}

/** The medallion in the corner of every card. */
private val CardIconSize = 46.dp

/** Where a card's text may start: below the icon and its 12 dp margin. */
private val CardTextTop = 62.dp

/**
 * Gives a card the height [ratio] asks for, or more when its content needs it, so a long title
 * pushes the card taller instead of running into the icon above it.
 */
private fun Modifier.heightForWidthAtLeast(ratio: Float): Modifier = layout { measurable, constraints ->
    val height = (constraints.maxWidth / ratio).roundToInt()
        .coerceIn(constraints.minHeight, constraints.maxHeight)
    val placeable = measurable.measure(constraints.copy(minHeight = height))
    // maxOf: when the row asks for an intrinsic height, the content is measured without the minimum.
    layout(placeable.width, maxOf(placeable.height, height)) { placeable.place(0, 0) }
}

@Composable
private fun VestmentsSectionCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    Card(
        modifier = modifier
            .heightForWidthAtLeast(1.3f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            // Fills the card without counting towards its height, which the text decides.
            Box(Modifier.matchParentSize()) {
                Image(
                    painter = themedPainter(Res.drawable.explore_vestments),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                )

                ArtworkFadeOverlay(
                    includeBottomFade = true,
                )
            }

            Image(
                painter = themedPainter(Res.drawable.liturgical_vestments_icon),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(CardIconSize),
                contentScale = ContentScale.Fit,
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, top = CardTextTop, end = 12.dp, bottom = 12.dp),
            ) {
                WordFitText(
                    text = s.exploreVestmentsTitle,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    maxLines = 2,
                )

                Text(
                    text = s.exploreVestmentsSubtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun PortraitExploreCard(
    type: ContentType,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val title = type.displayName(s)

    Card(
        modifier = modifier
            .heightForWidthAtLeast(1.3f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            // Fills the card without counting towards its height, which the text decides.
            Box(Modifier.matchParentSize()) {
                CategoryArtwork(
                    type = type,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                )

                ArtworkFadeOverlay(
                    includeBottomFade = true,
                )
            }

            CategoryGlyph(
                type = type,
                title = title,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                size = CardIconSize,
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, top = CardTextTop, end = 12.dp, bottom = 12.dp),
            ) {
                WordFitText(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                )
                Text(
                    text = humanCountLabel(type, count, s),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun EventExploreCard(
    type: ContentType,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val title = type.displayName(s)

    Card(
        modifier = modifier
            .heightForWidthAtLeast(1.3f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            // Fills the card without counting towards its height, which the text decides.
            Box(Modifier.matchParentSize()) {
                CategoryArtwork(
                    type = type,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                )

                ArtworkFadeOverlay(
                    includeBottomFade = true,
                )
            }

            CategoryGlyph(
                type = type,
                title = title,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                size = CardIconSize,
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, top = CardTextTop, end = 12.dp, bottom = 12.dp),
            ) {
                WordFitText(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                )
                Text(
                    text = humanCountLabel(type, count, s),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun WideExploreCard(
    type: ContentType,
    count: Int,
    onClick: () -> Unit,
) {
    val s = LocalStrings.current
    val title = type.displayName(s)

    val needsStrongerWideFade = type == ContentType.CHURCH || type == ContentType.FEAST

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp)
        ) {
            CategoryArtwork(
                type = type,
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 8.dp),
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterEnd,
            )

            Box(Modifier.matchParentSize()) {
                ArtworkFadeOverlay(
                    includeBottomFade = true,
                    wideCardFade = needsStrongerWideFade,
                )
            }

            CategoryGlyph(
                type = type,
                title = title,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                size = CardIconSize,
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, top = CardTextTop, end = 12.dp, bottom = 12.dp),
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                )
                Text(
                    text = humanCountLabel(type, count, s),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun PortraitHubExploreCard(
    hub: HubSummary,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSymbols = hub.id == "symbols"
    val isHolyMass = hub.id == "mass"
    val isCatechism = hub.id == "catechism"
    val isBiblical = hub.id == "biblical"
    val isOrders = hub.id == "orders"
    val isPriesthood = hub.id == "priesthood"

    val artwork = when {
        isSymbols -> Res.drawable.explore_sacred_symbols
        isHolyMass -> Res.drawable.explore_holymass
        isCatechism -> Res.drawable.explore_catechism
        isBiblical -> Res.drawable.explore_biblical
        isPriesthood -> Res.drawable.explore_priesthood
        else -> Res.drawable.explore_bg
    }
    val icon = when {
        isSymbols -> Res.drawable.sacred_symbols_icon
        isHolyMass -> Res.drawable.holy_mass_icon
        isCatechism -> Res.drawable.catechism_icon
        isBiblical -> Res.drawable.biblical_characters_icon
        isPriesthood -> Res.drawable.priesthood_icon
        else -> null
    }

    PortraitArtCard(title, subtitle, artwork, icon, onClick, modifier)
}

/** The half-width Explore card: artwork, icon top left, title and subtitle bottom left. */
@Composable
private fun PortraitArtCard(
    title: String,
    subtitle: String?,
    artwork: DrawableResource,
    icon: DrawableResource?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .heightForWidthAtLeast(1.3f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            // Fills the card without counting towards its height, which the text decides.
            Box(Modifier.matchParentSize()) {
                Image(
                    painter = themedPainter(artwork),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                )

                ArtworkFadeOverlay(includeBottomFade = true)
            }

            if (icon != null) {
                Image(
                    painter = themedPainter(icon),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .size(CardIconSize),
                    contentScale = ContentScale.Fit,
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, top = CardTextTop, end = 12.dp, bottom = 12.dp),
            ) {
                WordFitText(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    maxLines = 2,
                )
                subtitle?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HubExploreCard(
    hub: HubSummary,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    val isHolySee = hub.id == "holy_see"
    val isCatechism = hub.id == "catechism"
    val isSymbols = hub.id == "symbols"
    val isHolyMass = hub.id == "mass"
    val isBiblical = hub.id == "biblical"
    val isOrders = hub.id == "orders"
    val isPriesthood = hub.id == "priesthood"
    val accent = hub.accentColor?.let { hex ->
        val cleaned = hex.removePrefix("#")
        cleaned.toLongOrNull(16)?.let { value ->
            if (cleaned.length == 6) Color(0xFF000000 or value) else Color(value)
        }
    } ?: MaterialTheme.colorScheme.primary

    val artwork = when {
        isHolySee -> Res.drawable.explore_holy_see
        isCatechism -> Res.drawable.explore_catechism
        isSymbols -> Res.drawable.explore_sacred_symbols
        isHolyMass -> Res.drawable.explore_holymass
        isBiblical -> Res.drawable.explore_biblical
        isOrders -> Res.drawable.explore_religious_orders
        isPriesthood -> Res.drawable.explore_priesthood
        else -> Res.drawable.explore_bg
    }
    val icon = when {
        isHolySee -> Res.drawable.holy_see_icon
        isCatechism -> Res.drawable.catechism_icon
        isSymbols -> Res.drawable.sacred_symbols_icon
        isHolyMass -> Res.drawable.holy_mass_icon
        isBiblical -> Res.drawable.biblical_characters_icon
        isOrders -> Res.drawable.religious_order_icon
        isPriesthood -> Res.drawable.priesthood_icon
        else -> null
    }

    ArtExploreCard(title, subtitle, artwork, icon, accent, onClick)
}

/** The wide Explore card: artwork on the right, icon top left, title and subtitle bottom left. */
@Composable
private fun ArtExploreCard(
    title: String,
    subtitle: String?,
    artwork: DrawableResource,
    icon: DrawableResource?,
    accent: Color,
    onClick: () -> Unit,
    /** How strong the left/bottom fade over the artwork is (1 = the usual). */
    fadeStrength: Float = 1f,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp)
        ) {
            Image(
                painter = themedPainter(artwork),
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 8.dp),
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterEnd,
            )

            Box(Modifier.matchParentSize().alpha(fadeStrength)) {
                ArtworkFadeOverlay(includeBottomFade = true)
            }

            if (icon != null) {
                Image(
                    painter = themedPainter(icon),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .size(CardIconSize),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .size(8.dp)
                        .background(accent, androidx.compose.foundation.shape.CircleShape),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, top = CardTextTop, end = 12.dp, bottom = 12.dp),
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    maxLines = 2,
                )
                subtitle?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtworkFadeOverlay(
    includeBottomFade: Boolean = false,
    wideCardFade: Boolean = false,
) {
    val bg = MaterialTheme.colorScheme.background

    val horizontalFade = if (wideCardFade) {
        Brush.horizontalGradient(
            0f to bg.imageFade(1f),
            0.34f to bg.imageFade(0.94f),
            0.58f to bg.imageFade(0.70f),
            0.80f to bg.imageFade(0.24f),
            1f to Color.Transparent,
        )
    } else {
        Brush.horizontalGradient(
            0f to bg.imageFade(0.98f),
            0.38f to bg.imageFade(0.78f),
            0.68f to bg.imageFade(0.26f),
            1f to Color.Transparent,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(horizontalFade),
    )

    if (includeBottomFade) {
        // The card's title and subtitle sit on this fade, so it is a text scrim. In light mode it
        // stays in the bottom band (two-line titles included: Tamil, German) so the artwork above
        // keeps its full colour; the left-hand horizontal fade already backs the text. Dark mode
        // is unchanged.
        val bottomFade = if (LocalIsDarkTheme.current) {
            Brush.verticalGradient(
                0f to Color.Transparent,
                0.40f to Color.Transparent,
                0.66f to bg.imageFade(0.55f),
                0.84f to bg.imageFade(0.90f),
                1f to bg.imageFade(0.99f),
            )
        } else {
            Brush.verticalGradient(
                0f to Color.Transparent,
                0.52f to Color.Transparent,
                0.70f to bg.copy(alpha = 0.50f),
                0.86f to bg.copy(alpha = 0.84f),
                1f to bg.copy(alpha = 0.94f),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bottomFade)
        )
    }
}

@Composable
private fun CategoryArtwork(
    type: ContentType,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
) {
    val painter = when (type) {
        ContentType.SAINT -> themedPainter(Res.drawable.explore_saints)
        ContentType.POPE -> themedPainter(Res.drawable.explore_popes)
        ContentType.APOSTLE -> themedPainter(Res.drawable.explore_apostles)
        ContentType.CHURCH -> themedPainter(Res.drawable.explore_churches)
        ContentType.APPARITION -> themedPainter(Res.drawable.explore_marian)
        ContentType.MIRACLE -> themedPainter(Res.drawable.explore_eucharistic)
        ContentType.FEAST -> themedPainter(Res.drawable.explore_feasts)
        // Papal documents are reached through the Holy See hub, never an Explore
        // tile, so this branch exists only to keep the when exhaustive.
        ContentType.DOCUMENT -> themedPainter(Res.drawable.explore_holy_see)
    }

    Image(
        painter = painter,
        contentDescription = null,
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier,
    )
}

@Composable
private fun CategoryGlyph(
    type: ContentType,
    title: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = CardIconSize,
) {
    val s = LocalStrings.current
    val iconPainter = when (type) {
        ContentType.SAINT -> themedPainter(Res.drawable.saints_icon)
        ContentType.POPE -> themedPainter(Res.drawable.popes_icon)
        ContentType.APOSTLE -> themedPainter(Res.drawable.apostles_icon)
        ContentType.CHURCH -> themedPainter(Res.drawable.churches_shrines_icon)
        ContentType.APPARITION -> themedPainter(Res.drawable.marian_apparitions_icon)
        ContentType.MIRACLE -> themedPainter(Res.drawable.eucharistic_miracles_icon)
        ContentType.FEAST -> themedPainter(Res.drawable.liturgical_feasts_icon)
        ContentType.DOCUMENT -> themedPainter(Res.drawable.holy_see_icon)
    }

    Image(
        painter = iconPainter,
        contentDescription = s.exploreCardIconDescription.replace("{title}", title),
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}

private fun humanCountLabel(type: ContentType, count: Int, s: Strings): String {
    val template = when (type) {
        ContentType.SAINT -> s.countHolyLives
        ContentType.POPE -> s.countPontiffs
        ContentType.APOSTLE -> s.countWitnesses
        ContentType.CHURCH -> s.countSacredPlaces
        ContentType.APPARITION -> s.countApparitions
        ContentType.MIRACLE -> s.countMiracles
        ContentType.DOCUMENT -> s.countDocuments
        ContentType.FEAST -> return if (count > 0) {
            s.countFeastCelebrations.replace("{count}", count.toString())
        } else {
            s.countFeastFallback
        }
    }
    return template.replace("{count}", count.toString())
}
