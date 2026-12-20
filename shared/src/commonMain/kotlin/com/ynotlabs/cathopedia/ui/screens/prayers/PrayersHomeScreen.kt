package com.ynotlabs.cathopedia.ui.screens.prayers

import com.ynotlabs.cathopedia.prayer.NovenaStore
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import androidx.compose.foundation.layout.IntrinsicSize
import com.ynotlabs.cathopedia.ui.components.WordFitText
import com.ynotlabs.cathopedia.ui.tour.TourTarget
import com.ynotlabs.cathopedia.ui.tour.tourTarget
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.DarkGold
import com.ynotlabs.cathopedia.ui.theme.DarkText
import com.ynotlabs.cathopedia.ui.theme.DarkTextMuted
import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import androidx.compose.ui.semantics.Role
import com.ynotlabs.cathopedia.i18n.Strings
import com.ynotlabs.cathopedia.model.PrayerCategory
import com.ynotlabs.cathopedia.model.PrayerSummary
import com.ynotlabs.cathopedia.ui.CategoryIcon
import com.ynotlabs.cathopedia.ui.getCategoryIcon
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.prayer_category_eucharistic
import com.ynotlabs.cathopedia.resources.prayer_category_everyday
import com.ynotlabs.cathopedia.resources.prayer_category_favorites
import com.ynotlabs.cathopedia.resources.prayer_category_holy_spirit
import com.ynotlabs.cathopedia.resources.prayer_category_marian
import com.ynotlabs.cathopedia.resources.prayer_category_occasional
import com.ynotlabs.cathopedia.resources.prayer_category_penitential
import com.ynotlabs.cathopedia.resources.prayer_category_saints
import com.ynotlabs.cathopedia.resources.prayer_category_sequences
import com.ynotlabs.cathopedia.resources.rosary_background
import com.ynotlabs.cathopedia.resources.way_of_the_cross_background
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import com.ynotlabs.cathopedia.ui.theme.themedPainter

private const val SEARCH_DEBOUNCE_MS = 300L
internal const val HOLY_ROSARY_ID = "holy-rosary"

private val PrayerBg: Color @Composable get() = MaterialTheme.colorScheme.background
private val PrayerSurface: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerHigh
private val PrayerSurfaceRaised: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerHighest
private val PrayerBorder: Color @Composable get() = MaterialTheme.colorScheme.outline
private val PrayerGold: Color @Composable get() = MaterialTheme.colorScheme.primary
private val PrayerGoldSoft: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val PrayerCream: Color @Composable get() = MaterialTheme.colorScheme.onBackground

// The Rosary and Way of the Cross banners are deep blue and red in both themes,
// so their text keeps the dark theme's light-on-dark colours rather than the
// theme's own (dark gold and ink on a light page would vanish into them).
private val HeroGold = DarkGold
private val HeroGoldSoft = DarkTextMuted
private val HeroCream = DarkText
private val HeroMuted = DarkTextMuted
private val PrayerMuted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val MarianBlueDeep = Color(0xFF002B5C)
private val MarianBlue = Color(0xFF0055A4)
private val PassionRedDeep = Color(0xFF4B0A0A)
private val PassionRed = Color(0xFF8B0000)

enum class PrayerQuickSection {
    FAVOURITES,
    EVERYDAY,
    MARIAN,
    HOLY_SPIRIT,
    EUCHARISTIC,
    SAINTS,
    PENITENTIAL,
    CHAPLETS_NOVENAS,
    OCCASIONAL,
}

@Composable
fun PrayersHomeScreen(
    repository: CathopediaRepository,
    language: String,
    favorites: List<PrayerSummary>,
    byCategory: Map<PrayerCategory, List<PrayerSummary>>,
    onDataLoaded: (List<PrayerSummary>, Map<PrayerCategory, List<PrayerSummary>>) -> Unit,
    onOpenPrayer: (slug: String) -> Unit,
    onOpenRosary: () -> Unit,
    onOpenStations: () -> Unit,
    onOpenConfession: () -> Unit,
    onOpenNovenas: () -> Unit,
    onOpenIntentions: () -> Unit,
    quickSection: PrayerQuickSection,
    onQuickSectionChange: (PrayerQuickSection) -> Unit,
    quickSectionState: LazyListState,
    scrollState: LazyListState,
) {
    val s = LocalStrings.current

    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PrayerSummary>>(emptyList()) }

    // The loaded prayer data is hoisted to App.kt so it survives navigating into a
    // prayer and back — keeping the list populated so the retained [scrollState]
    // restores the scroll position instead of snapping to the top.
    LaunchedEffect(language) {
        val loadedFavorites = repository.listFavoritePrayers(language)
        val loadedByCategory = PrayerCategory.entries.associateWith { repository.listPrayers(it, language) }
        onDataLoaded(loadedFavorites, loadedByCategory)
    }

    LaunchedEffect(query, language) {
        if (query.isBlank()) {
            searchResults = emptyList()
            return@LaunchedEffect
        }
        delay(SEARCH_DEBOUNCE_MS)
        searchResults = repository.searchPrayers(query, language)
    }

    // The first novena under way, so the day shows without opening the list.
    val screenText = LocalScreenText.current
    val novenaStatus = remember(screenText) {
        val today = LiturgicalCalendar.today()
        NovenaStore(repository).active().firstOrNull { !it.isOver(today) }?.let { screenText.novenaStatus(it, today) }
    }

    fun openPrayer(prayer: PrayerSummary) {
        if (prayer.isSequence && prayer.id == HOLY_ROSARY_ID) {
            onOpenRosary()
        } else {
            onOpenPrayer(prayer.id)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrayerBg)
            .statusBarsPadding(),
    ) {
        PrayerHeader()

        PrayerSearchBar(
            query = query,
            placeholder = s.prayersSearchPlaceholder,
            searchDescription = s.searchDesc,
            closeDescription = s.close,
            onQueryChange = { query = it },
            onClear = { query = "" },
        )

        if (query.isNotBlank()) {
            PrayerSearchResults(
                query = query,
                results = searchResults,
                onSelect = ::openPrayer,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        } else {
            PrayerHomeBody(
                favorites = favorites,
                byCategory = byCategory,
                selectedSection = quickSection,
                onSectionSelected = onQuickSectionChange,
                quickSectionState = quickSectionState,
                scrollState = scrollState,
                onSelect = ::openPrayer,
                onOpenRosary = onOpenRosary,
                onOpenStations = onOpenStations,
                onOpenConfession = onOpenConfession,
                novenaStatus = novenaStatus,
                onOpenNovenas = onOpenNovenas,
                onOpenIntentions = onOpenIntentions,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PrayerHeader() {
    val s = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = s.prayersHomeTitle,
                color = PrayerCream,
                fontFamily = FontFamily.Serif,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = s.prayersHeaderSubtitle,
                color = PrayerMuted,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun PrayerSearchBar(
    query: String,
    placeholder: String,
    searchDescription: String,
    closeDescription: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                color = PrayerMuted.copy(alpha = 0.82f),
                fontSize = 14.sp,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = searchDescription,
                tint = PrayerGold,
                modifier = Modifier.size(23.dp),
            )
        },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = closeDescription,
                        tint = PrayerGoldSoft,
                    )
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PrayerSurface,
            unfocusedContainerColor = PrayerSurface.copy(alpha = 0.90f),
            focusedBorderColor = PrayerGold.copy(alpha = 0.70f),
            unfocusedBorderColor = PrayerBorder,
            focusedTextColor = PrayerCream,
            unfocusedTextColor = PrayerCream,
            cursorColor = PrayerGold,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .height(58.dp),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PrayerHomeBody(
    favorites: List<PrayerSummary>,
    byCategory: Map<PrayerCategory, List<PrayerSummary>>,
    selectedSection: PrayerQuickSection,
    onSectionSelected: (PrayerQuickSection) -> Unit,
    quickSectionState: LazyListState,
    scrollState: LazyListState,
    onSelect: (PrayerSummary) -> Unit,
    onOpenRosary: () -> Unit,
    onOpenStations: () -> Unit,
    onOpenConfession: () -> Unit,
    novenaStatus: String?,
    onOpenNovenas: () -> Unit,
    onOpenIntentions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val visiblePrayers = prayersForSection(
        section = selectedSection,
        favorites = favorites,
        byCategory = byCategory,
    )

    LazyColumn(
        modifier = modifier,
        state = scrollState,
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = 124.dp,
        ),
    ) {
        item {
            RosaryHeroCard(onClick = onOpenRosary)

            Spacer(Modifier.height(12.dp))

            WayOfTheCrossCard(onClick = onOpenStations)

            Spacer(Modifier.height(12.dp))

            GuidedConfessionCard(onClick = onOpenConfession)

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val t = LocalScreenText.current
                PrayerToolCard(
                    icon = Res.drawable.prayer_category_sequences,
                    title = t["screen.novena.title"],
                    text = novenaStatus ?: t["screen.novena.subtitle"],
                    onClick = onOpenNovenas,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                PrayerToolCard(
                    icon = Res.drawable.prayer_category_occasional,
                    title = t["screen.intentions.title"],
                    text = t["screen.intentions.subtitle"],
                    onClick = onOpenIntentions,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            Spacer(Modifier.height(18.dp))
        }

        stickyHeader {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrayerBg)
                    .padding(vertical = 12.dp),
            ) {
                QuickPrayerCategories(
                    selected = selectedSection,
                    favoritesCount = favorites.size,
                    state = quickSectionState,
                    onSelected = onSectionSelected,
                )
            }
        }

        item {
            Spacer(Modifier.height(10.dp))

            PrayerSectionHeader(
                title = when (selectedSection) {
                    PrayerQuickSection.FAVOURITES -> s.prayersMyFavourites
                    PrayerQuickSection.EVERYDAY -> s.prayersEverydaySection
                    PrayerQuickSection.MARIAN -> s.prayersMarianSection
                    PrayerQuickSection.HOLY_SPIRIT -> s.prayersHolySpiritSection
                    PrayerQuickSection.EUCHARISTIC -> s.prayersEucharisticSection
                    PrayerQuickSection.SAINTS -> s.prayersSaintsSection
                    PrayerQuickSection.PENITENTIAL -> s.prayersPenitentialSection
                    PrayerQuickSection.CHAPLETS_NOVENAS -> s.prayerCategorySequences
                    PrayerQuickSection.OCCASIONAL -> s.prayersOccasionalSection
                },
                count = visiblePrayers.size,
            )

            Spacer(Modifier.height(10.dp))
        }

        if (visiblePrayers.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = PrayerSurface,
                    border = BorderStroke(
                        width = 2.dp,
                        color = CardBorder,
                    ),
                ) {
                    Text(
                        text = if (selectedSection == PrayerQuickSection.FAVOURITES) {
                            s.prayersFavouriteEmpty
                        } else {
                            s.listContentWillAppear
                        },
                        modifier = Modifier.padding(18.dp),
                        color = PrayerMuted,
                        fontSize = 13.sp,
                    )
                }
            }
        } else {
            items(
                items = visiblePrayers,
                key = { "${selectedSection.name}-${it.id}" },
            ) { prayer ->
                PremiumPrayerRow(
                    prayer = prayer,
                    onClick = { onSelect(prayer) },
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun RosaryHeroCard(
    onClick: () -> Unit,
) {
    val s = LocalStrings.current
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .tourTarget(TourTarget.ROSARY)
            // Grows past 170dp when a translation needs more lines (Tamil, German).
            .heightIn(min = 170.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MarianBlueDeep,
                        MarianBlue,
                        Color(0xFF003D7A),
                    ),
                ),
            )
            .border(
                width = 2.dp,
                color = HeroGoldSoft.copy(alpha = 0.52f),
                shape = shape,
            )
            .clickable(onClick = onClick),
    ) {
        // Same text protection as the Explore cards: the artwork is blurred and
        // faded into the card colour under the text, sharp only on the right.
        HeroArtworkLayers(
            painter = themedPainter(Res.drawable.rosary_background),
            tint = MarianBlueDeep,
            shape = shape,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 170.dp)
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 14.dp),
        ) {
            Text(
                text = s.prayersRosaryCardTitle.uppercase(),
                color = HeroGold,
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(Modifier.height(9.dp))

            Text(
                text = s.prayersRosaryCardSubtitle,
                modifier = Modifier.fillMaxWidth(0.53f),
                color = HeroCream.copy(alpha = 0.90f),
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
            )

            Spacer(Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 2.dp,
                    color = HeroGold.copy(alpha = 0.78f),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .clickable(onClick = onClick)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = s.prayersPrayNow,
                        color = HeroGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = null,
                        tint = HeroGold,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WayOfTheCrossCard(onClick: () -> Unit) {
    val s = LocalStrings.current
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Grows past 170dp when a translation needs more lines (Tamil, German).
            .heightIn(min = 170.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        PassionRedDeep,
                        PassionRed,
                    ),
                ),
            )
            .border(
                width = 2.dp,
                color = HeroGoldSoft.copy(alpha = 0.45f),
                shape = shape,
            )
            .clickable(onClick = onClick),
    ) {
        // Same text protection as the Explore cards: the artwork is blurred and
        // faded into the card colour under the text, sharp only on the right.
        HeroArtworkLayers(
            painter = themedPainter(Res.drawable.way_of_the_cross_background),
            tint = PassionRedDeep,
            shape = shape,
        )

        Column(modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp).padding(18.dp)) {
            Text(
                text = s.prayersWayOfCrossTitle.uppercase(),
                color = HeroGold,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = s.prayersWayOfCrossTagline,
                // Wrap before the crucifix on the right of the artwork.
                modifier = Modifier.fillMaxWidth(0.66f),
                color = HeroCream,
                fontFamily = FontFamily.Serif,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = s.prayersWayOfCrossDescription,
                // Wrap before the crucifix on the right of the artwork.
                modifier = Modifier.fillMaxWidth(0.66f),
                color = HeroMuted,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun GuidedConfessionCard(onClick: () -> Unit) {
    val t = LocalScreenText.current
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PrayerSurface)
            .border(width = 2.dp, color = CardBorder, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = themedPainter(Res.drawable.prayer_category_penitential),
            contentDescription = null,
            modifier = Modifier.size(46.dp),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = t["screen.confess.title"],
                color = PrayerCream,
                fontFamily = FontFamily.Serif,
                fontSize = 19.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(text = t["screen.confess.card"], color = PrayerMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = PrayerGold, modifier = Modifier.size(19.dp))
    }
}

/** A half-width card for one of the reader's own lists. */
@Composable
private fun PrayerToolCard(icon: DrawableResource, title: String, text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(PrayerSurface)
            .border(width = 2.dp, color = CardBorder, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
    ) {
        Image(themedPainter(icon), contentDescription = null, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(8.dp))
        WordFitText(
            title, color = PrayerCream, fontFamily = FontFamily.Serif,
            fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold,
        )
        Text(text, color = PrayerMuted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

/**
 * Full-card artwork for the Prayers hero cards. Under the text (left side) a
 * blurred copy of the art replaces the sharp one, and a fade in [tint] with
 * the Explore cards' wide-card stops keeps the text readable; the right side
 * keeps the sharp art. Must be placed inside a Box (uses matchParentSize).
 */
@Composable
private fun BoxScope.HeroArtworkLayers(
    painter: Painter,
    tint: Color,
    shape: Shape,
) {
    Image(
        painter = painter,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize().clip(shape),
    )
    // Blurred copy, masked so it covers the text side and dissolves into the
    // sharp art. (Blur needs Android 12+; older devices rely on the fade.)
    Image(
        painter = painter,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .matchParentSize()
            .clip(shape)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Black,
                        0.5f to Color.Black,
                        0.78f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
            .blur(16.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded),
    )
    Box(
        modifier = Modifier
            .matchParentSize()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    0f to tint.copy(alpha = 1f),
                    0.34f to tint.copy(alpha = 0.94f),
                    0.58f to tint.copy(alpha = 0.70f),
                    0.80f to tint.copy(alpha = 0.24f),
                    1f to Color.Transparent,
                ),
            ),
    )
}

@Composable
private fun QuickPrayerCategories(
    selected: PrayerQuickSection,
    favoritesCount: Int,
    state: LazyListState,
    onSelected: (PrayerQuickSection) -> Unit,
) {
    val s = LocalStrings.current
    androidx.compose.foundation.lazy.LazyRow(
        state = state,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(PrayerQuickSection.entries.size) { index ->
            val section = PrayerQuickSection.entries[index]

            QuickPrayerTile(
                title = when (section) {
                    PrayerQuickSection.FAVOURITES -> s.prayersFavoritesSection
                    PrayerQuickSection.EVERYDAY -> s.prayerCategoryEveryday
                    PrayerQuickSection.MARIAN -> s.prayerCategoryMarian
                    PrayerQuickSection.HOLY_SPIRIT -> s.prayerCategoryHolySpirit
                    PrayerQuickSection.EUCHARISTIC -> s.prayerCategoryEucharistic
                    PrayerQuickSection.SAINTS -> s.prayerCategorySaints
                    PrayerQuickSection.PENITENTIAL -> s.prayerCategoryPenitential
                    PrayerQuickSection.CHAPLETS_NOVENAS -> s.prayerCategorySequences
                    PrayerQuickSection.OCCASIONAL -> s.prayerCategoryOccasional
                },
                subtitle = when (section) {
                    PrayerQuickSection.FAVOURITES -> s.prayersSavedCount.replace("{count}", favoritesCount.toString())
                    PrayerQuickSection.EVERYDAY -> s.prayersDailySubtitle
                    else -> s.prayersExploreSubtitle
                },
                icon = getSectionIcon(section),
                selected = selected == section,
                modifier = Modifier.width(118.dp),
                onClick = { onSelected(section) },
            )
        }
    }
}

@Composable
private fun QuickPrayerTile(
    title: String,
    subtitle: String,
    icon: CategoryIcon,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(17.dp)

    Column(
        modifier = modifier
            .height(112.dp)
            .clip(shape)
            .background(
                if (selected) PrayerSurfaceRaised else PrayerSurface,
            )
            .border(
                width = 2.dp,
                color = if (selected) PrayerGold else CardBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (icon) {
            is CategoryIcon.Resource -> {
                Image(
                    painter = themedPainter(icon.res),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(42.dp),
                )
            }
            is CategoryIcon.Vector -> {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = PrayerGold.copy(alpha = if (selected) 0.14f else 0.07f),
                    border = BorderStroke(
                        width = 2.dp,
                        color = PrayerGold.copy(alpha = if (selected) 0.52f else 0.24f),
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon.imageVector,
                            contentDescription = null,
                            tint = PrayerGold,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(5.dp))

        Text(
            text = title,
            color = PrayerCream,
            fontFamily = FontFamily.Serif,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 14.sp,
        )

        Spacer(Modifier.height(1.dp))

        Text(
            text = subtitle,
            color = PrayerMuted,
            fontSize = 9.5.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun PrayerSectionHeader(
    title: String,
    count: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(22.dp)
                .background(PrayerGold, RoundedCornerShape(2.dp)),
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = title.uppercase(),
            color = PrayerGold,
            fontSize = 10.5.sp,
            letterSpacing = 1.1.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = "• $count",
            color = PrayerGoldSoft,
            fontSize = 10.5.sp,
        )

        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun PremiumPrayerRow(
    prayer: PrayerSummary,
    onClick: () -> Unit,
    query: String? = null,
) {
    val s = LocalStrings.current
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        PrayerSurfaceRaised,
                        PrayerSurface,
                    ),
                ),
            )
            .border(
                width = 2.dp,
                color = CardBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = getCategoryIcon(prayer.category)
        when (icon) {
            is CategoryIcon.Resource -> {
                Image(
                    painter = themedPainter(icon.res),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(54.dp),
                )
            }
            is CategoryIcon.Vector -> {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = CircleShape,
                    color = PrayerGold.copy(alpha = 0.08f),
                    border = BorderStroke(
                        width = 2.dp,
                        color = CardBorder,
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon.imageVector,
                            contentDescription = null,
                            tint = PrayerGold,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            HighlightedText(
                text = prayer.title,
                query = query,
                color = PrayerCream,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = prayer.subtitle ?: prayerOpeningLine(prayer.id, s),
                color = PrayerMuted,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

    }
}

@Composable
private fun PrayerSearchResults(
    query: String,
    results: List<PrayerSummary>,
    onSelect: (PrayerSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current

    if (results.isEmpty()) {
        Column(
            modifier = modifier.padding(horizontal = 28.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = PrayerGold.copy(alpha = 0.07f),
                border = BorderStroke(
                    width = 2.dp,
                    color = CardBorder,
                ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = PrayerGold,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = s.prayersSearchNoResults,
                color = PrayerCream,
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = s.prayersSearchSuggestion,
                color = PrayerMuted,
                fontSize = 12.5.sp,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = 124.dp,
        ),
    ) {
        item {
            PrayerSectionHeader(
                title = s.prayersSearchResults,
                count = results.size,
            )
            Spacer(Modifier.height(10.dp))
        }

        items(results, key = { it.id }) { prayer ->
            PremiumPrayerRow(
                prayer = prayer,
                query = query,
                onClick = { onSelect(prayer) },
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HighlightedText(
    text: String,
    query: String?,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight,
) {
    val highlightColor = PrayerGold
    val annotated = remember(text, query) {
        highlight(
            text = text,
            query = query,
            highlightColor = highlightColor,
        )
    }

    Text(
        text = annotated,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun highlight(
    text: String,
    query: String?,
    highlightColor: Color,
): AnnotatedString {
    if (query.isNullOrBlank()) return AnnotatedString(text)

    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()

    return buildAnnotatedString {
        var i = 0

        while (i < text.length) {
            val idx = lowerText.indexOf(lowerQuery, i)

            if (idx < 0) {
                append(text.substring(i))
                break
            }

            append(text.substring(i, idx))

            withStyle(
                SpanStyle(
                    color = highlightColor,
                    fontWeight = FontWeight.Bold,
                ),
            ) {
                append(text.substring(idx, idx + lowerQuery.length))
            }

            i = idx + lowerQuery.length
        }
    }
}

private fun getSectionIcon(section: PrayerQuickSection): CategoryIcon = when (section) {
    PrayerQuickSection.FAVOURITES -> CategoryIcon.Resource(Res.drawable.prayer_category_favorites)
    PrayerQuickSection.EVERYDAY -> getCategoryIcon(PrayerCategory.EVERYDAY)
    PrayerQuickSection.MARIAN -> getCategoryIcon(PrayerCategory.MARIAN)
    PrayerQuickSection.HOLY_SPIRIT -> getCategoryIcon(PrayerCategory.HOLY_SPIRIT)
    PrayerQuickSection.EUCHARISTIC -> getCategoryIcon(PrayerCategory.EUCHARISTIC)
    PrayerQuickSection.SAINTS -> getCategoryIcon(PrayerCategory.SAINTS)
    PrayerQuickSection.PENITENTIAL -> getCategoryIcon(PrayerCategory.PENITENTIAL)
    PrayerQuickSection.CHAPLETS_NOVENAS -> getCategoryIcon(PrayerCategory.SEQUENCES)
    PrayerQuickSection.OCCASIONAL -> getCategoryIcon(PrayerCategory.OCCASIONAL)
}

private fun prayersForSection(
    section: PrayerQuickSection,
    favorites: List<PrayerSummary>,
    byCategory: Map<PrayerCategory, List<PrayerSummary>>,
): List<PrayerSummary> = when (section) {
    PrayerQuickSection.FAVOURITES ->
        favorites

    PrayerQuickSection.EVERYDAY ->
        byCategory[PrayerCategory.EVERYDAY].orEmpty()

    PrayerQuickSection.MARIAN ->
        byCategory[PrayerCategory.MARIAN].orEmpty()

    PrayerQuickSection.HOLY_SPIRIT ->
        byCategory[PrayerCategory.HOLY_SPIRIT].orEmpty()

    PrayerQuickSection.EUCHARISTIC ->
        byCategory[PrayerCategory.EUCHARISTIC].orEmpty()

    PrayerQuickSection.SAINTS ->
        byCategory[PrayerCategory.SAINTS].orEmpty()

    PrayerQuickSection.PENITENTIAL ->
        byCategory[PrayerCategory.PENITENTIAL].orEmpty()

    PrayerQuickSection.CHAPLETS_NOVENAS ->
        byCategory[PrayerCategory.SEQUENCES].orEmpty()
            .filter { it.id != HOLY_ROSARY_ID && it.id != "stations-of-the-cross" }

    PrayerQuickSection.OCCASIONAL ->
        byCategory[PrayerCategory.OCCASIONAL].orEmpty()
}

private fun prayerOpeningLine(id: String, s: Strings): String = when (id) {
    "sign-of-the-cross" -> s.prayersOpeningSignOfCross
    "our-father" -> s.prayersOpeningOurFather
    "hail-mary" -> s.prayersOpeningHailMary
    "glory-be" -> s.prayersOpeningGloryBe
    "apostles-creed" -> s.prayersOpeningApostlesCreed
    "nicene-creed" -> s.prayersOpeningNiceneCreed
    "morning-offering" -> s.prayersOpeningMorningOffering
    "evening-prayer" -> s.prayersOpeningEveningPrayer
    else -> s.prayersOpeningGeneric
}

private fun categoryLabel(
    category: PrayerCategory,
    s: Strings,
): String = when (category) {
    PrayerCategory.EVERYDAY -> s.prayerCategoryEveryday
    PrayerCategory.MARIAN -> s.prayerCategoryMarian
    PrayerCategory.HOLY_SPIRIT -> s.prayerCategoryHolySpirit
    PrayerCategory.EUCHARISTIC -> s.prayerCategoryEucharistic
    PrayerCategory.SAINTS -> s.prayerCategorySaints
    PrayerCategory.PENITENTIAL -> s.prayerCategoryPenitential
    PrayerCategory.SEQUENCES -> s.prayerCategorySequences
    PrayerCategory.OCCASIONAL -> s.prayerCategoryOccasional
}
