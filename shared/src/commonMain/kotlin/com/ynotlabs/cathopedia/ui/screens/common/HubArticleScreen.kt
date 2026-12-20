package com.ynotlabs.cathopedia.ui.screens.common

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import com.ynotlabs.cathopedia.ui.theme.liturgical
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.screens.catechism.ConfessionPrayersScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.CreedsScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.FourMarksScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.LastThingsScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.AngelChoirsScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.RelicsScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.PapalDocumentsScreen
import com.ynotlabs.cathopedia.ui.screens.symbols.MedalCardsArticle
import com.ynotlabs.cathopedia.ui.screens.catechism.SacredImagesScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.ThreePillarsScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.ReverenceScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.WhoCreatedTheBibleScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.DioceseOrArchdioceseScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.PatriarchAndPopeScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.PapalTombsScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.MassTypesScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.LiturgicalYearScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.MassBooksScreen
import com.ynotlabs.cathopedia.ui.screens.priesthood.DiaconateScreen
import com.ynotlabs.cathopedia.ui.screens.priesthood.LeavingPriesthoodScreen
import com.ynotlabs.cathopedia.ui.screens.priesthood.PriestFormationScreen
import com.ynotlabs.cathopedia.ui.screens.priesthood.PriestKindsScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.ReadingCyclesScreen
import com.ynotlabs.cathopedia.ui.screens.catechism.HolyTrinityScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.AltarScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.AltarOrSacristyScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.CathedraOrPresidersChairScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.BasilicaOrCathedralScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.MajorAndMinorBasilicasScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.ChalicesScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.MonstranceScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.PosturesScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.ThuribleScreen
import com.ynotlabs.cathopedia.ui.screens.holymass.VesselsScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.CardinalsScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.CollegeOfCardinalsScreen
import com.ynotlabs.cathopedia.ui.screens.holysee.ApostolicNunciosScreen
import com.ynotlabs.cathopedia.ui.screens.orders.FranciscanFamilyScreen
import com.ynotlabs.cathopedia.ui.screens.orders.NunOrSisterScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
import com.ynotlabs.cathopedia.content.HUB_ENTITY_LINK_TAG
import com.ynotlabs.cathopedia.content.model.Block
import com.ynotlabs.cathopedia.content.model.CalloutBlock
import com.ynotlabs.cathopedia.content.model.DiagramRefBlock
import com.ynotlabs.cathopedia.content.model.EntityCardsBlock
import com.ynotlabs.cathopedia.content.model.EntityRef
import com.ynotlabs.cathopedia.content.model.ExternalLinkBlock
import com.ynotlabs.cathopedia.content.model.FactGridBlock
import com.ynotlabs.cathopedia.content.model.HeadingBlock
import com.ynotlabs.cathopedia.content.model.ImageBlock
import com.ynotlabs.cathopedia.content.model.ListBlock
import com.ynotlabs.cathopedia.content.model.ParagraphBlock
import com.ynotlabs.cathopedia.content.model.QuoteBlock
import com.ynotlabs.cathopedia.content.model.StepperRefBlock
import com.ynotlabs.cathopedia.content.model.TimelineRefBlock
import com.ynotlabs.cathopedia.content.parseHubMarkup
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.model.HubArticleDetail
import com.ynotlabs.cathopedia.ui.components.GoldCardAccent
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.components.PageSaveButton
import com.ynotlabs.cathopedia.ui.hubAssetPainter
import org.jetbrains.compose.resources.DrawableResource
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.nav_search
import com.ynotlabs.cathopedia.resources._01
import com.ynotlabs.cathopedia.resources._02
import com.ynotlabs.cathopedia.resources._03
import com.ynotlabs.cathopedia.resources._04
import com.ynotlabs.cathopedia.resources._05
import com.ynotlabs.cathopedia.resources._06
import com.ynotlabs.cathopedia.resources._07
import com.ynotlabs.cathopedia.resources._08
import com.ynotlabs.cathopedia.resources._09
import com.ynotlabs.cathopedia.resources._10
import com.ynotlabs.cathopedia.resources._11
import com.ynotlabs.cathopedia.resources._12
import com.ynotlabs.cathopedia.resources._13
import com.ynotlabs.cathopedia.resources._14
import com.ynotlabs.cathopedia.resources._15
import kotlin.math.abs
import kotlin.math.min
import com.ynotlabs.cathopedia.ui.theme.themedPainter

private val SymbolCardSurface: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerHigh
private val SymbolCardGold: Color @Composable get() = MaterialTheme.colorScheme.primary
private val SymbolCardCream: Color @Composable get() = MaterialTheme.colorScheme.onBackground
private val SymbolCardMuted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

private const val TOWER_CAROUSEL_CARD_WIDTH_DP = 180
private const val TOWER_CAROUSEL_CARD_HEIGHT_DP = 220
private const val TOWER_CAROUSEL_MAX_ROTATION_DEG = 18f
private const val TOWER_CAROUSEL_MAX_SCALE_DROP = 0.14f
private const val TOWER_CAROUSEL_MAX_ALPHA_DROP = 0.4f

private data class SymbolCardContent(
    val heading: HeadingBlock,
    val image: ImageBlock,
    val paragraph: ParagraphBlock,
)

private enum class TowerGroup {
    FORM,
    POSITION,
    STYLE,
}

private data class BiblicalCharacterContent(
    val heading: HeadingBlock,
    val image: ImageBlock,
    val paragraph: ParagraphBlock,
)

private data class OrderCardContent(
    val heading: HeadingBlock,
    val image: ImageBlock,        // main image (founder portrait, or the sole image)
    val emblem: ImageBlock?,      // emblem badge overlaid top-right, when present
    val paragraph: ParagraphBlock,
)

private data class SacredObjectCardContent(
    val image: ImageBlock,
    val callout: CalloutBlock,
)

private data class SacredObjectArticleContent(
    val leadingBlocks: List<Block>,
    val cards: List<SacredObjectCardContent>,
    val trailingBlocks: List<Block>,
)

/**
 * Renders every [Block] type (docs/briefs/topic-hubs.md, T5). `DiagramRefBlock`/`StepperRefBlock`/
 * `TimelineRefBlock` are cross-references into other hub structures — with no in-article renderer
 * of their own by design (the referenced diagram/stepper/timeline is the section's own body, this
 * is just a pointer to it) they, along with anything this app version doesn't recognize, are
 * skipped silently rather than rendered as an error or a gap.
 */
@Composable
fun HubArticleScreen(
    articleId: String,
    repository: CathopediaRepository,
    language: String,
    onBack: () -> Unit,
    onEntityRefSelected: (EntityRef) -> Unit,
    /** Opens the index for one kind of papal document — see PapalDocumentsScreen. */
    onDocumentKindSelected: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    initialArticle: HubArticleDetail? = null,
    initialStrings: Map<String, String>? = null,
    initialHeaderHeightPx: Int = 0,
    onArticleLoaded: (HubArticleDetail) -> Unit = {},
    onStringsLoaded: (Map<String, String>) -> Unit = {},
    onHeaderHeightChanged: (Int) -> Unit = {},
) {
    if (articleId == "art.franciscan.family") {
        FranciscanFamilyScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            onEntityRefSelected = onEntityRefSelected,
            listState = listState,
        )
        return
    }

    if (articleId == "art.orders.nun_vs_sister") {
        NunOrSisterScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.altar_sacristy") {
        AltarOrSacristyScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.cathedra_chair") {
        CathedraOrPresidersChairScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.basilica_cathedral") {
        BasilicaOrCathedralScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.chalices") {
        ChalicesScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.basilica_ranks") {
        MajorAndMinorBasilicasScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.papal_tombs.overview") {
        PapalTombsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.trinity") {
        HolyTrinityScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            scrollState = listState,
        )
        return
    }

    if (articleId == "art.cat.creeds") {
        CreedsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            onEntityRefSelected = onEntityRefSelected,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.bible_origin") {
        WhoCreatedTheBibleScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.papal_documents.overview") {
        PapalDocumentsScreen(
            articleId = articleId,
            repository = repository,
            language = language,
            onBack = onBack,
            onKindSelected = onDocumentKindSelected,
            listState = listState,
        )
        return
    }

    // Scapulars are two-sided like medals, so they share the same card.
    if (articleId == "art.symbols.medals" || articleId == "art.symbols.scapulars") {
        MedalCardsArticle(
            articleId = articleId,
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.four_marks") {
        FourMarksScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.three_pillars") {
        ThreePillarsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.images") {
        SacredImagesScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.relics") {
        RelicsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.reverence") {
        ReverenceScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.angels") {
        AngelChoirsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.last_things") {
        LastThingsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cat.confession_prayers") {
        ConfessionPrayersScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            onEntityRefSelected = onEntityRefSelected,
            listState = listState,
        )
        return
    }

    if (articleId == "art.holy_see.diocese_vs_archdiocese") {
        DioceseOrArchdioceseScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.holy_see.patriarch_vs_pope") {
        PatriarchAndPopeScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.diplomacy.nuncios") {
        ApostolicNunciosScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cardinals.college") {
        CollegeOfCardinalsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.cardinals.overview") {
        CardinalsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.priesthood.diaconate") {
        DiaconateScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.priesthood.leaving") {
        LeavingPriesthoodScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.priesthood.two_kinds") {
        PriestKindsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.priesthood.formation") {
        PriestFormationScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.books") {
        MassBooksScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.reading_cycles") {
        ReadingCyclesScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.liturgical_year") {
        LiturgicalYearScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.mass.types") {
        MassTypesScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.monstrance.overview") {
        MonstranceScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.thurible.overview") {
        ThuribleScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.vessels.overview") {
        VesselsScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.postures.overview") {
        PosturesScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    if (articleId == "art.altar.overview") {
        AltarScreen(
            repository = repository,
            language = language,
            onBack = onBack,
            listState = listState,
        )
        return
    }

    val s = LocalStrings.current
    val isSymbolsArticle = articleId.startsWith("art.symbols.") ||
        articleId == "art.mass.towers" || articleId == "art.mass.candles" ||
        articleId == "art.cardinals.offices" || articleId == "art.offices.positions"
    val isBiblicalArticle = articleId.startsWith("art.biblical.")
    val isOrdersArticle = articleId.startsWith("art.orders.")
    val usesIllustrationCarousel = articleId == "art.mass.candles" || articleId == "art.cardinals.offices" ||
        articleId == "art.offices.positions"
    var article by remember(articleId, language) { mutableStateOf<HubArticleDetail?>(initialArticle) }
    var strings by remember(articleId, language) { mutableStateOf<Map<String, String>>(initialStrings ?: emptyMap()) }

    LaunchedEffect(articleId, language) {
        if (article == null) {
            val loaded = repository.hubArticle(articleId) ?: return@LaunchedEffect
            article = loaded
            onArticleLoaded(loaded)
        }
        
        if (strings.isEmpty()) {
            val keys = buildSet {
                article?.let { loaded ->
                    add(loaded.titleKey)
                    loaded.leadKey?.let(::add)
                    loaded.blocks.forEach { addAll(blockKeys(it)) }
                }
            }
            val loadedStrings = repository.resolveHubStrings(keys, language)
            strings = loadedStrings
            onStringsLoaded(loadedStrings)
        }
    }

    val current = article
    var headerHeightPx by remember(articleId, language) { mutableIntStateOf(initialHeaderHeightPx) }
    val headerHeightDp = with(LocalDensity.current) { headerHeightPx.toDp() }
    var orderQuery by remember(articleId) { mutableStateOf("") }
    var searchExpanded by remember(articleId) { mutableStateOf(false) }
    var selectedTowerGroup by remember(articleId) { mutableStateOf(TowerGroup.FORM) }
    var selectedTowerAsset by remember(articleId) { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            ),
    ) {
        val galleryViewportHeight = (maxHeight - headerHeightDp - 30.dp).coerceAtLeast(0.dp)
        val compactGalleryHeader = usesIllustrationCarousel && maxHeight < 800.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                start = 20.dp,
                top = headerHeightDp + 6.dp,
                end = 20.dp,
                bottom = 120.dp
            ),
        ) {
            if (current == null) return@LazyColumn

            val symbolArticle = if (isSymbolsArticle) current.blocks.asSymbolArticle() else null
            val symbolCards = symbolArticle?.cards
            val biblicalCards = if (isBiblicalArticle) current.blocks.asBiblicalCharacterCards() else null
            val orderCards = if (isOrdersArticle) current.blocks.asOrderCards() else null
            val sacredObjectArticle = if (
                articleId == "art.bells.overview" ||
                articleId == "art.oils.overview" ||
                articleId == "art.cat.stigmata" ||
                articleId == "art.cat.crowned" ||
                articleId == "art.mass.roles" ||
                articleId == "art.mass.altar_parts" ||
                articleId == "art.mass.ministries" ||
                articleId == "art.mass.garments" ||
                articleId == "art.mass.traditions" ||
                articleId == "art.mass.burial" ||
                articleId == "art.mass.o_antiphons" ||
                articleId == "art.cat.exorcism" ||
                articleId == "art.holy_see.fascia"
            ) {
                current.blocks.asSacredObjectArticleContent()
            } else {
                null
            }
            if (symbolArticle != null && symbolCards != null) {
                // Galleries lead with the selected artwork and its complete description.
                val introFirst = articleId != "art.mass.towers" && !usesIllustrationCarousel
                if (introFirst) symbolArticle.leadingBlocks.forEachIndexed { index, block ->
                    item {
                        BlockView(
                            block = block,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                            emphasizeParagraph = index == 0 && block is ParagraphBlock,
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
                if (articleId == "art.mass.towers") {
                    val groupCards = symbolCards.filter { it.towerGroup() == selectedTowerGroup }
                    val featuredCard = groupCards.firstOrNull {
                        it.image.asset == selectedTowerAsset
                    } ?: groupCards.firstOrNull()

                    item {
                        TowerGroupTabs(
                            selected = selectedTowerGroup,
                            onSelected = { group ->
                                selectedTowerGroup = group
                                selectedTowerAsset = null
                            },
                        )
                        Spacer(Modifier.height(16.dp))
                    }

                    if (featuredCard != null) {
                        item {
                            TowerGroupProgress(
                                selected = selectedTowerGroup,
                                itemCount = groupCards.size,
                            )
                            Spacer(Modifier.height(14.dp))
                        }

                        // The carousel sits directly under the tabs and drives the card
                        // below it, so a swipe and its result are on screen together.
                        item(key = "tower-carousel-${selectedTowerGroup.name}") {
                            TowerPreviewShelf(
                                cards = groupCards,
                                strings = strings,
                                onSelected = { selectedTowerAsset = it.image.asset },
                            )
                            Spacer(Modifier.height(16.dp))
                        }

                        item {
                            TowerFeaturedCard(
                                card = featuredCard,
                                strings = strings,
                                onEntityRefSelected = onEntityRefSelected,
                                nextGroup = selectedTowerGroup.next(),
                                onNextGroup = {
                                    selectedTowerGroup = selectedTowerGroup.next()
                                    selectedTowerAsset = null
                                },
                            )
                            Spacer(Modifier.height(22.dp))
                        }
                    }

                    symbolArticle.leadingBlocks.forEachIndexed { index, block ->
                        item(key = "tower-intro-$index") {
                            BlockView(
                                block = block,
                                strings = strings,
                                onEntityRefSelected = onEntityRefSelected,
                                emphasizeParagraph = index == 0 && block is ParagraphBlock,
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                } else if (usesIllustrationCarousel) {
                    item(key = "illustration-gallery") {
                        IllustratedArticleCarousel(
                            label = (if (articleId == "art.mass.candles") s.hubCandleHoldersCount else s.hubOfficesCount)
                                .replace("{count}", symbolCards.size.toString()),
                            items = symbolCards.map { card ->
                                IllustratedArticleCarouselItem(
                                    asset = card.image.asset,
                                    title = strings[card.heading.textKey].orEmpty(),
                                    body = strings[card.paragraph.textKey].orEmpty(),
                                )
                            },
                            viewportHeight = galleryViewportHeight,
                            onEntityRefSelected = onEntityRefSelected,
                        )
                        Spacer(Modifier.height(20.dp))
                    }
                    symbolArticle.leadingBlocks.forEachIndexed { index, block ->
                        item(key = "gallery-intro-$index") {
                            BlockView(
                                block = block,
                                strings = strings,
                                onEntityRefSelected = onEntityRefSelected,
                                emphasizeParagraph = index == 0 && block is ParagraphBlock,
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                } else {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = when {
                                    articleId == "art.symbols.crosses" -> LocalStrings.current.hubSacredFormsCount
                                    articleId == "art.mass.candles" -> LocalStrings.current.hubCandleHoldersCount
                                    articleId == "art.cardinals.offices" || articleId == "art.offices.positions" -> LocalStrings.current.hubOfficesCount
                                        else -> LocalStrings.current.hubSymbolsCount
                                }.replace("{count}", symbolCards.size.toString()),
                                color = SymbolCardGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.5.sp,
                            )
                            Spacer(
                                Modifier
                                    .padding(start = 10.dp)
                                    .height(1.dp)
                                    .weight(1f)
                                    .background(SymbolCardGold.copy(alpha = 0.35f)),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    symbolCards.forEach { card ->
                        item {
                            SymbolCard(
                                card = card,
                                strings = strings,
                                onEntityRefSelected = onEntityRefSelected,
                            )
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }
                symbolArticle.trailingBlocks.forEach { block ->
                    item {
                        BlockView(
                            block = block,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
            } else if (biblicalCards != null) {
                item {
                    BiblicalFiguresLabel(
                        count = biblicalCards.size,
                        language = language,
                    )
                    Spacer(Modifier.height(16.dp))
                }

                biblicalCards.forEach { card ->
                    item {
                        BiblicalCharacterCard(
                            card = card,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else if (orderCards != null) {
                val q = orderQuery.trim()
                val filtered = if (q.isBlank()) orderCards else orderCards.filter { card ->
                    val name = strings[card.heading.textKey].orEmpty()
                    val desc = strings[card.paragraph.textKey].orEmpty()
                    name.contains(q, ignoreCase = true) || desc.contains(q, ignoreCase = true)
                }

                item {
                    OrdersHeaderRow(
                        count = filtered.size,
                        language = language,
                        searchExpanded = searchExpanded,
                        onToggleSearch = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) orderQuery = ""
                        },
                    )
                    AnimatedVisibility(
                        visible = searchExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column {
                            Spacer(Modifier.height(12.dp))
                            OrderSearchField(
                                query = orderQuery,
                                onQueryChange = { orderQuery = it },
                                onClear = { orderQuery = "" },
                                language = language,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = LocalStrings.current.ordersNoneFound,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp,
                        )
                    }
                }

                filtered.forEach { card ->
                    item {
                        OrderCard(
                            card = card,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else if (sacredObjectArticle != null) {
                sacredObjectArticle.leadingBlocks.forEachIndexed { index, block ->
                    item {
                        BlockView(
                            block = block,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                            emphasizeParagraph = index == 0 && block is ParagraphBlock,
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }

                sacredObjectArticle.cards.forEach { card ->
                    item {
                        SacredObjectCard(
                            card = card,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }

                sacredObjectArticle.trailingBlocks.forEach { block ->
                    item {
                        BlockView(
                            block = block,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
            } else {
                current.heroAsset?.let { asset ->
                    item {
                        HubArticleEditorialImage(asset)
                        Spacer(Modifier.height(18.dp))
                    }
                }

                current.blocks.forEachIndexed { index, block ->
                    val isIntroParagraph = block is ParagraphBlock &&
                        (index == 0 || current.blocks.getOrNull(index - 1) is HeadingBlock)
                    item {
                        BlockView(
                            block = block,
                            strings = strings,
                            onEntityRefSelected = onEntityRefSelected,
                            emphasizeParagraph = isIntroParagraph,
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }

        if (current != null) {
            HubArticleHeaderCard(
                title = strings[current.titleKey].orEmpty(),
                lead = current.leadKey?.let { strings[it] },
                backDescription = s.back,
                onBack = onBack,
                compact = compactGalleryHeader,
                modifier = Modifier.onGloballyPositioned {
                    if (headerHeightPx != it.size.height) {
                        headerHeightPx = it.size.height
                        onHeaderHeightChanged(it.size.height)
                    }
                }
            )
        }
    }
}

@Composable
private fun HubArticleEditorialImage(asset: String) {
    val shape = RoundedCornerShape(22.dp)
    hubAssetPainter(asset)?.let { painter ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.5f)
                .clip(shape)
                .border(1.dp, CardBorder, shape),
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.50f to Color.Transparent,
                            1f to Color(0xFF061A13).liturgical().copy(alpha = 0.78f),
                        )
                    ),
            )
        }
    }
}

@Composable
private fun HubArticleHeaderCard(
    title: String,
    lead: String?,
    backDescription: String,
    onBack: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var titleLineCount by remember { mutableIntStateOf(1) }
    val useCompactTitle = title.length > 42

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                clip = false,
            )
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(start = 18.dp, top = 6.dp, end = 18.dp, bottom = if (compact) 14.dp else 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            CathopediaBackButton(
                onClick = onBack,
                contentDescription = backDescription,
            )

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = SymbolCardCream,
                    fontFamily = FontFamily.Serif,
                    fontSize = if (compact) 24.sp else if (useCompactTitle) 25.sp else 29.sp,
                    lineHeight = if (compact) 28.sp else if (useCompactTitle) 29.sp else 32.sp,
                    fontWeight = FontWeight.Medium,
                    onTextLayout = { titleLineCount = it.lineCount },
                    modifier = Modifier.semantics { heading() }
                )

                if (!compact && !lead.isNullOrBlank()) {
                    Spacer(Modifier.height(if (titleLineCount <= 1) 4.dp else 10.dp))
                    Text(
                        text = lead,
                        color = SymbolCardMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
            PageSaveButton()
        }
    }
}

private class SymbolArticleContent(
    val leadingBlocks: List<Block>,
    val cards: List<SymbolCardContent>,
    val trailingBlocks: List<Block>,
)

/**
 * A symbol-card article: heading/image/paragraph triples, optionally preceded by intro
 * paragraphs and followed by closing blocks (callouts, a quote). Articles that are pure
 * triples parse exactly as before, with nothing leading or trailing.
 */
private fun List<Block>.asSymbolArticle(): SymbolArticleContent? {
    val first = indexOfFirst { it is HeadingBlock }
    if (first < 0 || take(first).any { it !is ParagraphBlock }) return null
    val cards = mutableListOf<SymbolCardContent>()
    var index = first
    while (index + 2 < size) {
        val heading = getOrNull(index) as? HeadingBlock ?: break
        val image = getOrNull(index + 1) as? ImageBlock ?: break
        val paragraph = getOrNull(index + 2) as? ParagraphBlock ?: break
        cards += SymbolCardContent(heading, image, paragraph)
        index += 3
    }
    if (cards.isEmpty()) return null
    return SymbolArticleContent(take(first), cards, drop(index))
}

private fun List<Block>.asBiblicalCharacterCards(): List<BiblicalCharacterContent>? {
    if (isEmpty() || size % 3 != 0) return null
    val cards = mutableListOf<BiblicalCharacterContent>()
    for (index in indices step 3) {
        val heading = getOrNull(index) as? HeadingBlock ?: return null
        val image = getOrNull(index + 1) as? ImageBlock ?: return null
        val paragraph = getOrNull(index + 2) as? ParagraphBlock ?: return null
        cards += BiblicalCharacterContent(heading, image, paragraph)
    }
    return cards
}

// Each order = heading, one or two images (founder and/or emblem), then a paragraph.
// Founder is the main image; the emblem (when present alongside a founder) is the top-right badge.
private fun List<Block>.asOrderCards(): List<OrderCardContent>? {
    if (isEmpty()) return null
    val cards = mutableListOf<OrderCardContent>()
    var i = 0
    while (i < size) {
        val heading = getOrNull(i) as? HeadingBlock ?: return null
        i++
        val images = mutableListOf<ImageBlock>()
        while (getOrNull(i) is ImageBlock) {
            images += getOrNull(i) as ImageBlock
            i++
        }
        val paragraph = getOrNull(i) as? ParagraphBlock ?: return null
        i++
        if (images.isEmpty()) return null
        val founder = images.firstOrNull { it.asset.contains("_founder") }
        val emblem = images.firstOrNull { it.asset.contains("_emblem") }
        val main = founder ?: images.first()
        val badge = if (images.size >= 2) emblem?.takeIf { it != main } else null
        cards += OrderCardContent(heading, main, badge, paragraph)
    }
    return cards
}

private fun List<Block>.asSacredObjectArticleContent(): SacredObjectArticleContent? {
    val firstImageIndex = indexOfFirst { it is ImageBlock }
    if (firstImageIndex <= 0) return null

    val cards = mutableListOf<SacredObjectCardContent>()
    var index = firstImageIndex

    while (index < size) {
        val image = getOrNull(index) as? ImageBlock ?: break
        val callout = getOrNull(index + 1) as? CalloutBlock ?: return null
        cards += SacredObjectCardContent(image = image, callout = callout)
        index += 2
    }

    if (cards.isEmpty()) return null
    return SacredObjectArticleContent(
        leadingBlocks = take(firstImageIndex),
        cards = cards,
        trailingBlocks = drop(index),
    )
}

@Composable
private fun SacredObjectCard(
    card: SacredObjectCardContent,
    strings: Map<String, String>,
    onEntityRefSelected: (EntityRef) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Box {
            GoldCardAccent(Modifier.align(Alignment.CenterStart))

            Column(
                modifier = Modifier.padding(
                    start = 22.dp,
                    top = 18.dp,
                    end = 18.dp,
                    bottom = 20.dp,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                hubAssetPainter(card.image.asset)?.let { painter ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerLow,
                                RoundedCornerShape(14.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painter,
                            contentDescription = card.image.captionKey?.let { strings[it] },
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                        )
                    }
                }

                card.image.captionKey?.let { key ->
                    strings[key]?.let { caption ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                card.callout.titleKey?.let { key ->
                    strings[key]?.let { title ->
                        Text(
                            text = title,
                            color = SymbolCardGold,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            lineHeight = 23.sp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(7.dp))
                    }
                }

                MarkupText(
                    raw = strings[card.callout.textKey].orEmpty(),
                    onEntityRefSelected = onEntityRefSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OrdersHeaderRow(
    count: Int,
    language: String,
    searchExpanded: Boolean,
    onToggleSearch: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = LocalStrings.current.ordersCount.replace("{count}", count.toString()),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
        )
        Spacer(
            Modifier
                .padding(start = 12.dp)
                .height(1.dp)
                .weight(1f)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            Color.Transparent,
                        )
                    )
                ),
        )
        IconButton(
            onClick = onToggleSearch,
            modifier = Modifier.size(38.dp),
        ) {
            val tint = if (searchExpanded) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
            }
            if (searchExpanded) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = LocalStrings.current.closeSearch,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Image(
                    painter = themedPainter(Res.drawable.nav_search),
                    contentDescription = LocalStrings.current.searchDesc,
                    modifier = Modifier.size(22.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
private fun OrderSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    language: String,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        singleLine = true,
        leadingIcon = {
            Image(
                painter = themedPainter(Res.drawable.nav_search),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                contentScale = ContentScale.Fit,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = LocalStrings.current.searchClear,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = LocalStrings.current.ordersSearchPlaceholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun OrderCard(
    card: OrderCardContent,
    strings: Map<String, String>,
    onEntityRefSelected: (EntityRef) -> Unit,
) {
    val title = strings[card.heading.textKey].orEmpty()
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 3.dp,
    ) {
        Box {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surface,
                                )
                            )
                        ),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    hubAssetPainter(card.image.asset)?.let { painter ->
                        Image(
                            painter = painter,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 20.dp, top = 10.dp, end = 20.dp),
                        )
                    }

                    GoldCardAccent(
                        modifier = Modifier.align(Alignment.CenterStart),
                        color = MaterialTheme.colorScheme.primary,
                        height = 68.dp,
                    )

                    // Emblem badge, top-right corner of the image card
                    card.emblem?.let { emblem ->
                        hubAssetPainter(emblem.asset)?.let { painter ->
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF081F17).liturgical().copy(alpha = 0.55f))
                                    .border(
                                        BorderStroke(1.dp, CardBorder),
                                        RoundedCornerShape(50),
                                    )
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painter,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.58f))
                )

                Column(
                    modifier = Modifier.padding(start = 24.dp, top = 18.dp, end = 20.dp, bottom = 22.dp),
                ) {
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    BiblicalMarkupText(
                        raw = strings[card.paragraph.textKey].orEmpty(),
                        onEntityRefSelected = onEntityRefSelected,
                    )
                }
            }
        }
    }
}

@Composable
private fun BiblicalFiguresLabel(
    count: Int,
    language: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = LocalStrings.current.biblicalFiguresCount.replace("{count}", count.toString()),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
        )
        Spacer(
            Modifier
                .padding(start = 12.dp)
                .height(1.dp)
                .weight(1f)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            Color.Transparent,
                        )
                    )
                ),
        )
    }
}

@Composable
private fun BiblicalCharacterCard(
    card: BiblicalCharacterContent,
    strings: Map<String, String>,
    onEntityRefSelected: (EntityRef) -> Unit,
) {
    val title = strings[card.heading.textKey].orEmpty()
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 3.dp,
    ) {
        Box {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surface,
                                )
                            )
                        ),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    hubAssetPainter(card.image.asset)?.let { painter ->
                        Image(
                            painter = painter,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 20.dp, top = 10.dp, end = 20.dp),
                        )
                    }

                    GoldCardAccent(
                        modifier = Modifier.align(Alignment.CenterStart),
                        color = MaterialTheme.colorScheme.primary,
                        height = 68.dp,
                    )
                }

                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.58f))
                )

                Column(
                    modifier = Modifier.padding(start = 24.dp, top = 18.dp, end = 20.dp, bottom = 22.dp),
                ) {
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    BiblicalMarkupText(
                        raw = strings[card.paragraph.textKey].orEmpty(),
                        onEntityRefSelected = onEntityRefSelected,
                    )
                }
            }
        }
    }
}

@Composable
private fun BiblicalMarkupText(
    raw: String,
    onEntityRefSelected: (EntityRef) -> Unit,
) {
    val annotated = parseHubMarkup(raw)
    ClickableText(
        text = annotated,
        style = TextStyle(
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
            fontSize = 15.sp,
            lineHeight = 23.sp,
        ),
        onClick = { offset ->
            annotated.getStringAnnotations(HUB_ENTITY_LINK_TAG, offset, offset).firstOrNull()?.let { annotation ->
                val (type, id) = annotation.item.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                if (id.isNotEmpty()) {
                    runCatching { com.ynotlabs.cathopedia.content.model.EntityType.valueOf(type) }
                        .getOrNull()
                        ?.let { onEntityRefSelected(EntityRef(type = it, id = id)) }
                }
            }
        },
    )
}

@Composable
private fun SymbolCard(
    card: SymbolCardContent,
    strings: Map<String, String>,
    onEntityRefSelected: (EntityRef) -> Unit,
) {
    val title = strings[card.heading.textKey].orEmpty()
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .clip(shape)
            .background(SymbolCardSurface)
            .border(1.dp, CardBorder, shape),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(3.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                .background(SymbolCardGold),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    color = SymbolCardCream,
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(Modifier.height(7.dp))
                SymbolMarkupText(
                    raw = strings[card.paragraph.textKey].orEmpty(),
                    onEntityRefSelected = onEntityRefSelected,
                )
            }

            hubAssetPainter(card.image.asset)?.let { painter ->
                Spacer(Modifier.width(12.dp))
                Image(
                    painter = painter,
                    contentDescription = title,
                    modifier = Modifier.size(90.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

private fun SymbolCardContent.towerGroup(): TowerGroup = when {
    image.asset.contains("tower_crossing") ||
        image.asset.contains("tower_west") ||
        image.asset.contains("tower_twin") ||
        image.asset.contains("tower_central") ||
        image.asset.contains("tower_detached") -> TowerGroup.POSITION

    image.asset.contains("tower_onion") ||
        image.asset.contains("tower_romanesque") ||
        image.asset.contains("tower_gothic") ||
        image.asset.contains("tower_baroque") -> TowerGroup.STYLE

    else -> TowerGroup.FORM
}

private fun TowerGroup.next(): TowerGroup = when (this) {
    TowerGroup.FORM -> TowerGroup.POSITION
    TowerGroup.POSITION -> TowerGroup.STYLE
    TowerGroup.STYLE -> TowerGroup.FORM
}

@Composable
private fun TowerGroup.label(): String = when (this) {
    TowerGroup.FORM -> LocalStrings.current.hubTowersFormLabel
    TowerGroup.POSITION -> LocalStrings.current.hubTowersPositionLabel
    TowerGroup.STYLE -> LocalStrings.current.hubTowersStyleLabel
}

@Composable
private fun TowerGroupTabs(
    selected: TowerGroup,
    onSelected: (TowerGroup) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(
            modifier = Modifier.padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TowerGroup.entries.forEach { group ->
                val isSelected = selected == group
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            if (isSelected) SymbolCardGold.copy(alpha = 0.16f)
                            else Color.Transparent
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) SymbolCardGold.copy(alpha = 0.72f)
                            else Color.Transparent,
                            shape = RoundedCornerShape(15.dp),
                        )
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelected(group) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = group.label(),
                        color = if (isSelected) SymbolCardCream else SymbolCardMuted,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun TowerGroupProgress(
    selected: TowerGroup,
    itemCount: Int,
) {
    val groupNumber = selected.ordinal + 1
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = LocalStrings.current.hubTowersGroupProgress
                .replace("{current}", groupNumber.toString())
                .replace("{group}", selected.label())
                .replace("{count}", itemCount.toString()),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            TowerGroup.entries.forEach { group ->
                Box(
                    modifier = Modifier
                        .size(if (group == selected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (group == selected) SymbolCardGold
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                        ),
                )
            }
        }
    }
}

@Composable
private fun TowerFeaturedCard(
    card: SymbolCardContent,
    strings: Map<String, String>,
    onEntityRefSelected: (EntityRef) -> Unit,
    nextGroup: TowerGroup,
    onNextGroup: () -> Unit,
) {
    val title = strings[card.heading.textKey].orEmpty()
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, SymbolCardGold.copy(alpha = 0.52f)),
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surfaceContainerLow,
                            )
                        )
                    )
                    .padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = LocalStrings.current.hubTowersFeaturedLabel.uppercase(),
                        color = SymbolCardGold,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = title,
                        color = SymbolCardCream,
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

            }

            SymbolMarkupText(
                raw = strings[card.paragraph.textKey].orEmpty(),
                onEntityRefSelected = onEntityRefSelected,
                modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 18.dp),
                prominent = true,
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .clickable(onClick = onNextGroup),
                shape = RoundedCornerShape(15.dp),
                color = SymbolCardGold,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = LocalStrings.current.hubTowersNextGroup
                            .replace("{group}", nextGroup.label()),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "›",
                        fontSize = 24.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun TowerPreviewShelf(
    cards: List<SymbolCardContent>,
    strings: Map<String, String>,
    onSelected: (SymbolCardContent) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val cardWidthPx = with(density) { TOWER_CAROUSEL_CARD_WIDTH_DP.dp.toPx() }
    val currentIndex by remember(cards, listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            if (layoutInfo.visibleItemsInfo.isEmpty()) {
                0
            } else {
                val viewportCenter =
                    (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                layoutInfo.visibleItemsInfo.minByOrNull { item ->
                    abs((item.offset + item.size / 2) - viewportCenter)
                }?.index ?: 0
            }
        }
    }

    LaunchedEffect(listState.isScrollInProgress, currentIndex, cards) {
        if (!listState.isScrollInProgress) {
            cards.getOrNull(currentIndex)?.let(onSelected)
        }
    }

    Column {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().bleedPastPadding(20.dp)) {
            val cardWidth = TOWER_CAROUSEL_CARD_WIDTH_DP.dp
            val sidePadding = ((maxWidth - cardWidth) / 2).coerceAtLeast(0.dp)

            LazyRow(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(listState),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(horizontal = sidePadding),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOWER_CAROUSEL_CARD_HEIGHT_DP.dp),
            ) {
                itemsIndexed(
                    items = cards,
                    key = { _, card -> card.image.asset },
                ) { index, card ->
                    TowerCarouselCard(
                        card = card,
                        title = strings[card.heading.textKey].orEmpty(),
                        index = index,
                        isCurrent = index == currentIndex,
                        listState = listState,
                        cardWidthPx = cardWidthPx,
                        onClick = { scope.launch { listState.animateScrollToItem(index) } },
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        TowerCarouselDots(
            count = cards.size,
            currentIndex = currentIndex.coerceIn(cards.indices),
        )
    }
}

@Composable
private fun TowerCarouselCard(
    card: SymbolCardContent,
    title: String,
    index: Int,
    isCurrent: Boolean,
    listState: LazyListState,
    cardWidthPx: Float,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .width(TOWER_CAROUSEL_CARD_WIDTH_DP.dp)
            .height(TOWER_CAROUSEL_CARD_HEIGHT_DP.dp)
            .graphicsLayer {
                cameraDistance = 16f * density
                val layoutInfo = listState.layoutInfo
                val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                if (itemInfo != null) {
                    val viewportCenter =
                        (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                    val itemCenter = itemInfo.offset + itemInfo.size / 2f
                    val normalized =
                        ((itemCenter - viewportCenter) / cardWidthPx).coerceIn(-1.6f, 1.6f)

                    rotationY = normalized * TOWER_CAROUSEL_MAX_ROTATION_DEG
                    val scale = 1f -
                        min(abs(normalized), 1f) * TOWER_CAROUSEL_MAX_SCALE_DROP
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f -
                        min(abs(normalized), 1f) * TOWER_CAROUSEL_MAX_ALPHA_DROP
                }
            }
            .border(
                if (isCurrent) 2.dp else 1.dp,
                if (isCurrent) SymbolCardGold else CardBorder,
                shape,
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The picture on its own panel, the name beneath it: nothing overlaps.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            hubAssetPainter(card.image.asset)?.let { painter ->
                Image(
                    painter = painter,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(26.dp),
                shape = CircleShape,
                color = SymbolCardGold.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, SymbolCardGold.copy(alpha = 0.38f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = (index + 1).toString(),
                        color = SymbolCardGold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            color = if (isCurrent) SymbolCardGold else SymbolCardCream,
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
        )
    }
}

/** Lets the carousel reach past the page's side padding to the screen edges. */
private fun Modifier.bleedPastPadding(amount: Dp): Modifier = layout { measurable, constraints ->
    val extra = (amount * 2).roundToPx()
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

@Composable
private fun TowerCarouselDots(
    count: Int,
    currentIndex: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (index == currentIndex) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == currentIndex) SymbolCardGold
                        else SymbolCardGold.copy(alpha = 0.22f)
                    ),
            )
        }
    }
}

@Composable
internal fun SymbolMarkupText(
    raw: String,
    onEntityRefSelected: (EntityRef) -> Unit,
    modifier: Modifier = Modifier,
    prominent: Boolean = false,
) {
    val annotated = parseHubMarkup(raw)
    ClickableText(
        text = annotated,
        modifier = modifier,
        style = TextStyle(
            color = if (prominent) {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
            } else {
                SymbolCardMuted
            },
            fontSize = if (prominent) 14.sp else 12.sp,
            lineHeight = if (prominent) 21.sp else 17.sp,
        ),
        onClick = { offset ->
            annotated.getStringAnnotations(HUB_ENTITY_LINK_TAG, offset, offset).firstOrNull()?.let { annotation ->
                val (type, id) = annotation.item.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                if (id.isNotEmpty()) {
                    runCatching { com.ynotlabs.cathopedia.content.model.EntityType.valueOf(type) }
                        .getOrNull()
                        ?.let { onEntityRefSelected(EntityRef(type = it, id = id)) }
                }
            }
        },
    )
}

internal fun blockKeys(block: Block): Set<String> = when (block) {
    is HeadingBlock -> setOf(block.textKey)
    is ParagraphBlock -> setOf(block.textKey)
    is ListBlock -> block.itemKeys.toSet()
    is QuoteBlock -> setOfNotNull(block.textKey, block.attributionKey)
    is CalloutBlock -> setOfNotNull(block.titleKey, block.textKey)
    is ImageBlock -> setOfNotNull(block.captionKey)
    is FactGridBlock -> block.facts.flatMap { listOf(it.labelKey, it.valueKey) }.toSet()
    is EntityCardsBlock -> setOfNotNull(block.titleKey) + block.refs.mapNotNull { it.labelKey }
    is ExternalLinkBlock -> setOf(block.labelKey)
    is DiagramRefBlock, is StepperRefBlock, is TimelineRefBlock -> emptySet()
    else -> emptySet()
}

@Composable
internal fun BlockView(
    block: Block,
    strings: Map<String, String>,
    onEntityRefSelected: (EntityRef) -> Unit,
    emphasizeParagraph: Boolean = false,
) {
    when (block) {
        is HeadingBlock -> if (block.level <= 2) {
            HubArticleSectionLabel(strings[block.textKey].orEmpty())
        } else {
            Text(
                text = strings[block.textKey].orEmpty(),
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        is ParagraphBlock -> if (emphasizeParagraph) {
            HubArticleIntroCard(
                text = strings[block.textKey].orEmpty(),
                onEntityRefSelected = onEntityRefSelected,
            )
        } else {
            MarkupText(strings[block.textKey].orEmpty(), onEntityRefSelected)
        }

        is ListBlock -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            block.itemKeys.forEachIndexed { index, key ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Box {
                        GoldCardAccent(Modifier.align(Alignment.CenterStart), height = 36.dp)
                        Row(
                            modifier = Modifier.padding(
                                start = 20.dp,
                                top = 14.dp,
                                end = 16.dp,
                                bottom = 14.dp,
                            ),
                            verticalAlignment = Alignment.Top,
                        ) {
                            val mappedNum = articleNumberMaps[key]
                            val numberToUse = mappedNum ?: (index + 1)
                            val useNumberIcon = mappedNum != null || block.style.name == "numbered"

                            if (useNumberIcon) {
                                Image(
                                    painter = themedPainter(numberDrawable(numberToUse)),
                                    contentDescription = numberToUse.toString(),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(28.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(SymbolCardGold.copy(alpha = 0.12f))
                                        .border(
                                            width = 1.dp,
                                            color = SymbolCardGold.copy(alpha = 0.42f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "•",
                                        color = SymbolCardGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                val rawText = strings[key].orEmpty()
                                val textToRender = if (useNumberIcon) {
                                    rawText.replace(Regex("^\\*\\*\\d+\\.\\s*"), "**")
                                        .replace(Regex("^\\d+\\.\\s*"), "")
                                } else {
                                    rawText
                                }
                                MarkupText(textToRender, onEntityRefSelected)
                            }
                        }
                    }
                }
            }
        }

        is QuoteBlock -> Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Box {
                GoldCardAccent(Modifier.align(Alignment.CenterStart))
                Column(Modifier.padding(start = 22.dp, top = 14.dp, end = 14.dp, bottom = 14.dp)) {
                    MarkupText(strings[block.textKey].orEmpty(), onEntityRefSelected)
                    block.attributionKey?.let { key ->
                        strings[key]?.let { attribution ->
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "— $attribution",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        is CalloutBlock -> Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Box {
                GoldCardAccent(Modifier.align(Alignment.CenterStart))
                Column(Modifier.padding(start = 22.dp, top = 18.dp, end = 18.dp, bottom = 18.dp)) {
                    block.titleKey?.let { key ->
                        strings[key]?.let { title ->
                            Text(
                                text = title,
                                color = SymbolCardGold,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                            )
                            Spacer(Modifier.height(7.dp))
                        }
                    }
                    MarkupText(strings[block.textKey].orEmpty(), onEntityRefSelected)
                }
            }
        }

        is ImageBlock -> hubAssetPainter(block.asset)?.let { painter ->
            // Full width, so a short caption cannot shrink the column and pull the image off-centre.
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                val shape = RoundedCornerShape(20.dp)
                // Infographics keep their own proportions and (nearly) the full width so their labels stay legible.
                val infographic = listOf("mass_tabernacle", "mass_church_map", "mass_sanctuary_furnishings")
                    .any { block.asset.contains(it) }
                Image(
                    painter = painter,
                    contentDescription = block.captionKey?.let { strings[it] },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(if (infographic) 0.94f else 0.55f)
                        .then(
                            if (infographic) Modifier
                            else Modifier.aspectRatio(1f)
                        )
                        .clip(shape),
                )
                block.captionKey?.let { key ->
                    strings[key]?.let { caption ->
                        Spacer(Modifier.height(6.dp))
                        Text(text = caption, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            }
        } ?: Unit

        is FactGridBlock -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            block.facts.forEach { fact ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Box {
                        GoldCardAccent(Modifier.align(Alignment.CenterStart), height = 42.dp)
                        Column(
                            modifier = Modifier.padding(
                                start = 22.dp,
                                top = 16.dp,
                                end = 18.dp,
                                bottom = 17.dp,
                            ),
                        ) {
                            Text(
                                text = strings[fact.labelKey].orEmpty().uppercase(),
                                color = SymbolCardGold,
                                fontSize = 10.sp,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                            )
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = strings[fact.valueKey].orEmpty(),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                            )
                        }
                    }
                }
            }
        }

        is EntityCardsBlock -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            block.titleKey?.let { key ->
                strings[key]?.let { HubArticleSectionLabel(it) }
            }
            block.refs.forEach { ref ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable { onEntityRefSelected(ref) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Box {
                        GoldCardAccent(Modifier.align(Alignment.CenterStart), height = 38.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 22.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ref.labelKey?.let { strings[it] } ?: ref.id,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = SymbolCardGold.copy(alpha = 0.82f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        is ExternalLinkBlock -> Text(
            text = strings[block.labelKey].orEmpty(),
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            fontSize = 14.sp,
        )

        // DiagramRefBlock / StepperRefBlock / TimelineRefBlock point at structures the section
        // itself already renders — nothing to draw here. Any future block type this app version
        // doesn't know about falls into the same branch: skipped silently, never a crash.
        else -> Unit
    }
}

@Composable
private fun HubArticleIntroCard(
    text: String,
    onEntityRefSelected: (EntityRef) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Box {
            GoldCardAccent(Modifier.align(Alignment.CenterStart))
            Box(
                modifier = Modifier.padding(
                    start = 22.dp,
                    top = 18.dp,
                    end = 18.dp,
                    bottom = 18.dp,
                ),
            ) {
                MarkupText(text, onEntityRefSelected)
            }
        }
    }
}

@Composable
private fun HubArticleSectionLabel(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(),
            color = SymbolCardGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.3.sp,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(
            Modifier
                .padding(start = 12.dp)
                .height(1.dp)
                .weight(1f)
                .background(SymbolCardGold.copy(alpha = 0.35f)),
        )
    }
}

@Composable
private fun MarkupText(
    raw: String,
    onEntityRefSelected: (EntityRef) -> Unit,
    modifier: Modifier = Modifier,
) {
    val annotated = parseHubMarkup(raw)
    ClickableText(
        text = annotated,
        modifier = modifier,
        style = TextStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        ),
        onClick = { offset ->
            annotated.getStringAnnotations(HUB_ENTITY_LINK_TAG, offset, offset).firstOrNull()?.let { annotation ->
                val (type, id) = annotation.item.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                if (id.isNotEmpty()) {
                    runCatching { com.ynotlabs.cathopedia.content.model.EntityType.valueOf(type) }
                        .getOrNull()
                        ?.let { onEntityRefSelected(EntityRef(type = it, id = id)) }
                }
            }
        },
    )
}

private val churchMapNumberMap = mapOf(
    "art.churchmap.li_narthex" to 1,
    "art.churchmap.li_nave" to 2,
    "art.churchmap.li_pews" to 3,
    "art.churchmap.li_font" to 4,
    "art.churchmap.li_confessional" to 5,
    "art.churchmap.li_stations" to 6,
    "art.churchmap.li_ambo" to 7,
    "art.churchmap.li_sanctuary" to 8,
    "art.churchmap.li_altar" to 9,
    "art.churchmap.li_tabernacle" to 10,
    "art.churchmap.li_lamp" to 11,
    "art.churchmap.li_crucifix" to 12,
    "art.churchmap.li_chair" to 13,
    "art.churchmap.li_credence" to 14,
    "art.churchmap.li_sacristy" to 15,
)

private val sanctuaryNumberMap = mapOf(
    "art.sanctuary.li_altar" to 1,
    "art.sanctuary.li_ambo" to 2,
    "art.sanctuary.li_tabernacle" to 3,
    "art.sanctuary.li_lamp" to 4,
    "art.sanctuary.li_retablo" to 5,
    "art.sanctuary.li_credence" to 6,
    "art.sanctuary.li_relic" to 7,
    "art.sanctuary.li_rail" to 8,
)

private val articleNumberMaps = churchMapNumberMap + sanctuaryNumberMap

private fun numberDrawable(number: Int): DrawableResource = when (number) {
    1 -> Res.drawable._01
    2 -> Res.drawable._02
    3 -> Res.drawable._03
    4 -> Res.drawable._04
    5 -> Res.drawable._05
    6 -> Res.drawable._06
    7 -> Res.drawable._07
    8 -> Res.drawable._08
    9 -> Res.drawable._09
    10 -> Res.drawable._10
    11 -> Res.drawable._11
    12 -> Res.drawable._12
    13 -> Res.drawable._13
    14 -> Res.drawable._14
    15 -> Res.drawable._15
    else -> Res.drawable._01
}
