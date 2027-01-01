package com.ynotlabs.cathopedia.ui.screens.prayers

import com.ynotlabs.cathopedia.ui.components.setPrefersModernCreed
import com.ynotlabs.cathopedia.ui.components.prefersModernCreed
import com.ynotlabs.cathopedia.ui.components.CreedVersionToggle
import com.ynotlabs.cathopedia.ui.components.APOSTLES_CREED
import com.ynotlabs.cathopedia.ui.components.isDebugBuild
import com.ynotlabs.cathopedia.liturgical.ModernCreed
import com.ynotlabs.cathopedia.liturgical.IcelTexts
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.ui.components.savedToast
import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import com.ynotlabs.cathopedia.ui.components.WordFitText
import com.ynotlabs.cathopedia.ui.theme.LocalIsDarkTheme
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.text.style.TextOverflow
import com.ynotlabs.cathopedia.model.PrayerSummary
import com.ynotlabs.cathopedia.speech.PackState
import com.ynotlabs.cathopedia.speech.PrayerAudioPacks
import com.ynotlabs.cathopedia.speech.ReadAloudController
import com.ynotlabs.cathopedia.speech.SpeechEngine
import com.ynotlabs.cathopedia.speech.SpeechUnit
import com.ynotlabs.cathopedia.speech.SpeechVoices
import com.ynotlabs.cathopedia.speech.prayerSections
import com.ynotlabs.cathopedia.speech.prayerSpeechScript
import com.ynotlabs.cathopedia.speech.rememberSpeechEngine
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableFloatStateOf
import kotlin.math.abs
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.data.PreferenceKeys
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.Strings
import com.ynotlabs.cathopedia.model.PrayerCategory
import com.ynotlabs.cathopedia.model.PrayerDetail
import com.ynotlabs.cathopedia.ui.getCategoryIcon
import com.ynotlabs.cathopedia.ui.CategoryIcon
import com.ynotlabs.cathopedia.ui.PrayerPortraits
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.ic_text_smaller
import com.ynotlabs.cathopedia.resources.ic_text_larger
import com.ynotlabs.cathopedia.resources.ic_keep_screen_on
import com.ynotlabs.cathopedia.prayer.Novena
import com.ynotlabs.cathopedia.resources.prayer_category_favorites
import com.ynotlabs.cathopedia.resources.seven_sorrows_01_prophecy
import com.ynotlabs.cathopedia.resources.seven_sorrows_02_flight
import com.ynotlabs.cathopedia.resources.seven_sorrows_03_temple
import com.ynotlabs.cathopedia.resources.seven_sorrows_04_cross
import com.ynotlabs.cathopedia.resources.seven_sorrows_05_calvary
import com.ynotlabs.cathopedia.resources.seven_sorrows_06_pieta
import com.ynotlabs.cathopedia.resources.seven_sorrows_07_burial
import com.ynotlabs.cathopedia.resources.ic_next
import com.ynotlabs.cathopedia.resources.ic_pause
import com.ynotlabs.cathopedia.resources.ic_play
import com.ynotlabs.cathopedia.resources.ic_previous
import com.ynotlabs.cathopedia.resources.info
import com.ynotlabs.cathopedia.ui.components.KeepScreenOn
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.components.PrayerBodyText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import com.ynotlabs.cathopedia.ui.theme.themedPainter

private val FONT_SCALE_STEPS = listOf(0.85f, 1.0f, 1.15f, 1.3f, 1.45f)
private const val DEFAULT_FONT_SCALE_INDEX = 1

private val PrayerBg: Color @Composable get() = MaterialTheme.colorScheme.background
private val PrayerGold: Color @Composable get() = MaterialTheme.colorScheme.primary
private val PrayerGoldSoft: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val PrayerCream: Color @Composable get() = MaterialTheme.colorScheme.onBackground
private val PrayerMuted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

private val SevenSorrowsImages = listOf(
    Res.drawable.seven_sorrows_01_prophecy,
    Res.drawable.seven_sorrows_02_flight,
    Res.drawable.seven_sorrows_03_temple,
    Res.drawable.seven_sorrows_04_cross,
    Res.drawable.seven_sorrows_05_calvary,
    Res.drawable.seven_sorrows_06_pieta,
    Res.drawable.seven_sorrows_07_burial,
)

@Composable
fun PrayerDetailScreen(
    slug: String,
    repository: CathopediaRepository,
    language: String,
    onRemindersChanged: RefreshReminders,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val toast = LocalToast.current
    val t = LocalScreenText.current
    val density = LocalDensity.current
    val debugBuild = isDebugBuild()

    // "Next prayer" swaps the prayer in place, so Back still returns to where the reader came from.
    var prayerId by remember(slug) { mutableStateOf(slug) }
    var readingLanguage by remember(slug) { mutableStateOf(language) }
    var detail by remember(slug) { mutableStateOf<PrayerDetail?>(null) }
    var modernCreed by remember(slug) { mutableStateOf<ModernCreed?>(null) }
    var useModernCreed by remember { mutableStateOf(repository.prefersModernCreed()) }
    var isFavorite by remember(prayerId) { mutableStateOf(false) }
    var keepScreenOn by remember(slug) { mutableStateOf(false) }
    var fontScaleIndex by remember(slug) { mutableStateOf(DEFAULT_FONT_SCALE_INDEX) }
    var nextPrayer by remember(prayerId) { mutableStateOf<PrayerSummary?>(null) }
    // Set when "Next prayer" is pressed while reading aloud: the next prayer starts by itself.
    var autoPlayId by remember(slug) { mutableStateOf<String?>(null) }

    var buttonsHeightPx by remember { mutableIntStateOf(0) }
    val buttonsHeight = with(density) { buttonsHeightPx.toDp() }

    LaunchedEffect(prayerId) {
        isFavorite = repository.isPrayerFavorite(prayerId)
        fontScaleIndex = FONT_SCALE_STEPS.indexOf(
            repository.getPreference(PreferenceKeys.PRAYER_FONT_SCALE)?.toFloatOrNull()
                ?: FONT_SCALE_STEPS[DEFAULT_FONT_SCALE_INDEX],
        ).takeIf { it >= 0 } ?: DEFAULT_FONT_SCALE_INDEX
        repository.recordPrayerRecited(prayerId)
    }

    LaunchedEffect(slug, language) { readingLanguage = language }
    LaunchedEffect(prayerId, readingLanguage) {
        val loaded = repository.prayerDetail(prayerId, readingLanguage)
        modernCreed = if (prayerId == APOSTLES_CREED) IcelTexts.modernApostlesCreed(readingLanguage, debugBuild) else null
        // The next prayer may not exist in the chosen language (e.g. Latin): fall back to the app's.
        if (loaded == null && readingLanguage != language) readingLanguage = language else detail = loaded
    }
    LaunchedEffect(prayerId, language) { nextPrayer = repository.nextPrayer(prayerId, language) }

    val speechEngine = rememberSpeechEngine()
    val reader = remember(speechEngine) { ReadAloudController(speechEngine) }
    DisposableEffect(reader) { onDispose { reader.release() } }
    // The voice picked for each language, "" for automatic.
    val voiceChoices = remember { mutableStateMapOf<String, String>() }
    val chosenVoice = voiceChoices[readingLanguage]
        ?: repository.getPreference(SpeechVoices.preferenceKey(readingLanguage)).orEmpty()
    LaunchedEffect(speechEngine, readingLanguage, chosenVoice) {
        speechEngine.chooseVoice(readingLanguage, chosenVoice.ifEmpty { null })
    }

    // Reading aloud keeps the screen awake too, so the highlighted text stays visible.
    KeepScreenOn(enabled = keepScreenOn || reader.isPlaying)

    val current = detail

    Scaffold(
        containerColor = Color.Transparent,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Fill the entire screen with the prayer artwork
            PrayerPortraits.forPrayer(prayerId)?.let { portrait ->
                Image(
                    painter = themedPainter(portrait),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // A single translucent veil keeps text readable without hiding the artwork. It is a
            // text scrim, so light mode keeps it strong (imageFade would thin it to ~20% and leave
            // the controls and dark text sitting on a bright painting).
            val veil = if (LocalIsDarkTheme.current) listOf(0.78f, 0.62f, 0.48f, 0.66f) else listOf(0.86f, 0.74f, 0.66f, 0.8f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(colors = veil.map { PrayerBg.copy(alpha = it) })),
            )

            when {
                current == null -> Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(s.loading, color = PrayerMuted)
                }

                else -> PrayerReadingContent(
                    detail = modernCreed?.takeIf { useModernCreed }?.let { current.copy(bodyMd = it.body) } ?: current,
                    modernCreed = modernCreed,
                    useModernCreed = useModernCreed,
                    onCreedVersion = {
                        useModernCreed = it
                        repository.setPrefersModernCreed(it)
                    },
                    language = language,
                    readingLanguage = readingLanguage,
                    onLanguageChange = { readingLanguage = it },
                    fontScale = FONT_SCALE_STEPS[fontScaleIndex],
                    onFontScaleChange = { newIndex ->
                        fontScaleIndex = newIndex
                        repository.setPreference(
                            PreferenceKeys.PRAYER_FONT_SCALE,
                            FONT_SCALE_STEPS[newIndex].toString(),
                        )
                    },
                    tracker = Novena.byId(current.id)?.let { novena ->
                        { NovenaTracker(novena, repository, onRemindersChanged) }
                    },
                    reader = reader,
                    speechEngine = speechEngine,
                    chosenVoice = chosenVoice,
                    onVoiceChosen = { id ->
                        voiceChoices[readingLanguage] = id
                        repository.setPreference(SpeechVoices.preferenceKey(readingLanguage), id)
                        speechEngine.chooseVoice(readingLanguage, id.ifEmpty { null })
                        reader.tryVoice()
                    },
                    nextPrayer = nextPrayer,
                    onNextPrayer = { next ->
                        autoPlayId = if (reader.isPlaying) next.id else null
                        reader.pause()
                        prayerId = next.id
                    },
                    autoPlayId = autoPlayId,
                    onAutoPlayed = { autoPlayId = null },
                    // No bottom inset here: the read-aloud bar is docked to the bottom edge and
                    // pads itself above the home indicator, so the text always ends above it.
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = buttonsHeight),
                )
            }

            // Buttons must be last in the Box Z-order to be clickable above the content.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 18.dp, end = 18.dp, top = 10.dp)
                    .onGloballyPositioned {
                        if (buttonsHeightPx != it.size.height) buttonsHeightPx = it.size.height
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CathopediaBackButton(
                    onClick = onBack,
                    contentDescription = s.back,
                )

                if (current != null) Row(verticalAlignment = Alignment.CenterVertically) {
                    TextSizeButton(
                        icon = Res.drawable.ic_keep_screen_on,
                        description = s.prayerDetailKeepScreenOn,
                        active = keepScreenOn,
                        onClick = { keepScreenOn = !keepScreenOn },
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            scope.launch {
                                isFavorite = repository.togglePrayerFavorite(prayerId)
                                toast.show(t[savedToast(isFavorite)])
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Image(
                            painter = themedPainter(Res.drawable.prayer_category_favorites),
                            contentDescription = if (isFavorite) s.detailRemoveFromFavorites else s.detailSaveToFavorites,
                            modifier = Modifier.size(38.dp),
                            alpha = if (isFavorite) 1f else 0.4f
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PrayerReadingContent(
    detail: PrayerDetail,
    /** Set only for the English Apostles' Creed, where the Missal's wording may be shown. */
    modernCreed: ModernCreed?,
    useModernCreed: Boolean,
    onCreedVersion: (Boolean) -> Unit,
    language: String,
    readingLanguage: String,
    onLanguageChange: (String) -> Unit,
    fontScale: Float,
    onFontScaleChange: (Int) -> Unit,
    /** A novena's days, above its text. */
    tracker: (@Composable () -> Unit)?,
    reader: ReadAloudController,
    speechEngine: SpeechEngine,
    chosenVoice: String,
    onVoiceChosen: (String) -> Unit,
    nextPrayer: PrayerSummary?,
    onNextPrayer: (PrayerSummary) -> Unit,
    autoPlayId: String?,
    onAutoPlayed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sections = remember(detail.bodyMd) { splitPrayerSections(detail.bodyMd) }
    val script = remember(sections) { prayerSpeechScript(sections.map { it.title to it.body }) }
    LaunchedEffect(script, readingLanguage) {
        reader.load(script, readingLanguage)
        if (autoPlayId == detail.id) {
            onAutoPlayed()
            PrayerAudioPacks.loadInstalled(readingLanguage)
            reader.play()
        }
    }
    // A pack downloaded earlier is opened up front, so the first part is already recorded.
    LaunchedEffect(readingLanguage) { PrayerAudioPacks.loadInstalled(readingLanguage) }

    val listState = remember(detail.id) { LazyListState() }
    val reading = reader.current
    // Follow the voice: bring the section being read into view.
    LaunchedEffect(reading?.section) {
        val section = reading?.section ?: return@LaunchedEffect
        if (section >= 0) listState.animateScrollToItem(section)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(2.dp))

        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            SacredPrayerHeader(
                title = detail.title,
                subtitle = detail.subtitle,
                category = detail.category,
                fontScale = fontScale,
                onFontScaleChange = onFontScaleChange,
            )
        }

        Spacer(Modifier.height(16.dp))

        // Every language this prayer exists in, as a scrollable row: the reader's own
        // language first, then English and Latin, then the rest in the app's order.
        val readingChoices = orderReadingLanguages(detail.availableLanguages, language)
        if (readingChoices.size > 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp)
            ) {
                LanguageChipRow(
                    available = readingChoices,
                    selected = readingLanguage,
                    onSelect = onLanguageChange,
                )
            }
        }

        if (modernCreed != null) {
            CreedVersionToggle(
                modern = useModernCreed,
                onChange = onCreedVersion,
                accent = PrayerGold,
                selectedColor = PrayerCream,
                mutedColor = PrayerMuted,
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp),
            )
        }

        // The read-aloud card floats, fixed, at the bottom of the screen; the page scrolls behind
        // it, and the list's bottom padding lets the last card scroll clear of it.
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 230.dp)
        ) {
            itemsIndexed(sections) { index, section ->
                val sectionImage = sevenSorrowsImage(detail.id, index)
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    if (index == 0 && tracker != null) {
                        tracker()
                        Spacer(Modifier.height(18.dp))
                    }
                    sectionImage?.let { image ->
                        Image(
                            painter = themedPainter(image),
                            contentDescription = section.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.18f)
                                .clip(RoundedCornerShape(28.dp))
                                .border(
                                    width = 2.dp,
                                    color = CardBorder,
                                    shape = RoundedCornerShape(28.dp),
                                ),
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    PrayerSectionCard(
                        title = section.title,
                        bodyMd = section.body,
                        fontScale = fontScale,
                        isFirst = index == 0,
                        reading = reading?.takeIf { it.section == index },
                    )
                    if (modernCreed != null && useModernCreed && index == sections.lastIndex) {
                        Text(
                            text = modernCreed.credit,
                            color = PrayerMuted,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    AboutPrayerCard(
                        detail = detail,
                    )
                }

                Spacer(Modifier.navigationBarsPadding())

            }
        }


        ReadAloudBar(
            reader = reader,
            engine = speechEngine,
            languageName = nativeLanguageName(readingLanguage, LocalStrings.current),
            displayLanguage = language,
            chosenVoice = chosenVoice,
            onVoiceChosen = onVoiceChosen,
            nextPrayer = nextPrayer,
            onNextPrayer = onNextPrayer,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        }
    }
}

@Composable
private fun SacredPrayerHeader(
    title: String,
    subtitle: String?,
    category: PrayerCategory,
    fontScale: Float,
    onFontScaleChange: (Int) -> Unit,
) {
    val s = LocalStrings.current
    val icon = getCategoryIcon(category)
    val currentIndex = FONT_SCALE_STEPS.indexOf(fontScale).takeIf { it >= 0 } ?: DEFAULT_FONT_SCALE_INDEX

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when (icon) {
            is CategoryIcon.Resource -> {
                Image(
                    painter = themedPainter(icon.res),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(70.dp),
                )
            }
            is CategoryIcon.Vector -> {
                Icon(
                    imageVector = icon.imageVector,
                    contentDescription = null,
                    tint = PrayerGold,
                    modifier = Modifier.size(48.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Smaller and larger text sit either side of the title.
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextSizeButton(
                icon = Res.drawable.ic_text_smaller,
                description = s.prayerDetailFontSmaller,
                enabled = currentIndex > 0,
                onClick = { onFontScaleChange(currentIndex - 1) },
            )
            WordFitText(
                text = title,
                color = PrayerCream,
                fontFamily = FontFamily.Serif,
                fontSize = 34.sp,
                lineHeight = 39.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp).semantics { heading() },
                minScale = 0.55f,
            )
            TextSizeButton(
                icon = Res.drawable.ic_text_larger,
                description = s.prayerDetailFontLarger,
                enabled = currentIndex < FONT_SCALE_STEPS.lastIndex,
                onClick = { onFontScaleChange(currentIndex + 1) },
            )
        }

        subtitle?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it.uppercase(),
                color = PrayerGoldSoft,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** App language, English, Latin, then the others in [AppLanguages.all] order. */
internal fun orderReadingLanguages(available: List<String>, appLanguage: String): List<String> {
    val preferred = listOf(appLanguage, "en", "la")
    val rest = AppLanguages.all.map { it.code }
    return (preferred + rest + available).distinct().filter { it in available }
}

/** A language's own name (Español, தமிழ்), so a reader finds theirs in any app language. */
private fun nativeLanguageName(code: String, s: Strings): String = when {
    code.equals("la", ignoreCase = true) -> "Latina"
    AppLanguages.all.any { it.code.equals(code, ignoreCase = true) } -> AppLanguages.forCode(code).nativeName
    else -> languageLabel(code, s)
}

@Composable
private fun LanguageChipRow(
    available: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val s = LocalStrings.current
    val listState = rememberLazyListState()
    // Keep the chosen language in view, e.g. when the screen opens on a language far along the row.
    LaunchedEffect(selected, available) {
        val index = available.indexOf(selected)
        if (index >= 0) listState.animateScrollToItem(index)
    }

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, CardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(available, key = { it }) { lang ->
                val isSelected = lang == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) PrayerGold else Color.Transparent,
                            shape = RoundedCornerShape(22.dp),
                        )
                        .clickable { onSelect(lang) }
                        .semantics { this.selected = isSelected }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = nativeLanguageName(lang, s),
                        color = if (isSelected) PrayerCream else PrayerMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerSectionCard(
    title: String?,
    bodyMd: String,
    fontScale: Float,
    isFirst: Boolean,
    reading: SpeechUnit? = null,
) {
    val s = LocalStrings.current

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(2.dp, if (reading != null) PrayerGold else CardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            if (isFirst) {
                Text(
                    text = "“",
                    color = PrayerGold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 38.sp,
                    lineHeight = 32.sp,
                )
            }

            if (title != null) {
                Text(
                    text = title.uppercase(),
                    color = if (reading?.paragraph == -1) PrayerGold else PrayerGoldSoft,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (bodyMd.isBlank()) {
                Text(
                    text = s.prayerTextNotYetAvailable,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrayerMuted,
                )
            } else {
                PrayerBodyText(
                    bodyMd = bodyMd,
                    color = PrayerCream,
                    fontScale = fontScale,
                    highlightedParagraph = reading?.paragraph?.takeIf { it >= 0 },
                    highlightColor = PrayerGold,
                )
            }
        }
    }
}

/** Themed reading medallion; disabled text controls and the inactive sun are dimmed. */
@Composable
private fun TextSizeButton(
    icon: DrawableResource,
    description: String,
    enabled: Boolean = true,
    active: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = themedPainter(icon),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            alpha = if (enabled && active) 1f else 0.4f,
        )
    }
}

/**
 * The read-aloud card floating at the bottom of the prayer, see-through so the page shows behind it: the seek bar, previous / play-pause / next and the reading
 * speed, in the language of the selected chip, then the next prayer. Built for
 * screen-reader users too: every control has a spoken label and a 48dp target.
 */
@Composable
private fun ReadAloudBar(
    reader: ReadAloudController,
    engine: SpeechEngine,
    languageName: String,
    displayLanguage: String,
    chosenVoice: String,
    onVoiceChosen: (String) -> Unit,
    nextPrayer: PrayerSummary?,
    onNextPrayer: (PrayerSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    if (reader.units.isEmpty()) return
    val pack = PrayerAudioPacks.states[reader.language]
    val hasVoice = pack == PackState.Ready || engine.hasVoice(reader.language)
    val downloading = pack as? PackState.Downloading
    var choosingVoice by remember { mutableStateOf(false) }
    if (choosingVoice) {
        VoiceSheet(
            engine = engine,
            language = reader.language,
            languageName = languageName,
            displayLanguage = displayLanguage,
            chosen = chosenVoice,
            onChoose = onVoiceChosen,
            onDismiss = {
                choosingVoice = false
                reader.endVoiceSample()
            },
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PrayerBg.copy(alpha = 0.82f),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, PrayerGold.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)) {
            if (!hasVoice) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(
                        text = s.readAloudNoVoice.replace("{language}", languageName),
                        color = PrayerCream,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (engine.canInstallVoices) {
                        Text(
                            text = s.readAloudInstallVoice,
                            color = PrayerGold,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) { engine.openVoiceInstall() }
                                .padding(vertical = 8.dp),
                        )
                    } else {
                        Spacer(Modifier.height(4.dp))
                        Text(s.readAloudIosVoiceHint, color = PrayerMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                PrayerSeekBar(reader, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier.padding(start = 20.dp, end = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, onClickLabel = s.readAloudChooseVoice) { choosingVoice = true },
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = s.readAloudListen.uppercase(),
                                color = PrayerGold,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Icon(Icons.Filled.KeyboardArrowDown, null, tint = PrayerGold, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = when {
                                downloading != null ->
                                    s.readAloudDownloading.replace("{percent}", (downloading.progress * 100).toInt().toString())
                                pack == PackState.Failed && !reader.hasStarted -> s.readAloudDownloadFailed
                                else -> languageName
                            },
                            color = PrayerCream,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    BarIconButton(Res.drawable.ic_previous, s.readAloudPrevious, enabled = reader.hasStarted) { reader.previous() }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(68.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                when {
                                    reader.isPlaying -> reader.pause()
                                    downloading != null -> Unit
                                    else -> scope.launch {
                                        // The first play in a language fetches its recorded voice; if that
                                        // fails (offline), the device voice reads instead.
                                        if (PrayerAudioPacks.needsDownload(reader.language)) {
                                            PrayerAudioPacks.ensure(reader.language)
                                        }
                                        reader.play()
                                    }
                                }
                            }
                            .semantics { contentDescription = if (reader.isPlaying) s.readAloudPause else s.readAloudPlay },
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            themedPainter(if (reader.isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    BarIconButton(Res.drawable.ic_next, s.readAloudNext, enabled = reader.hasStarted) { reader.next() }

                    // Balances the language label so the three buttons sit in the middle.
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        val speed = ReadAloudController.speedLabel(reader.speedIndex)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { reader.cycleSpeed() }
                                .semantics { contentDescription = "${s.readAloudSpeed}: $speed" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(speed, color = PrayerCream, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            nextPrayer?.let { next ->
                Box(
                    Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(PrayerGold.copy(alpha = 0.3f)),
                )
                NextPrayerRow(title = next.title, onClick = { onNextPrayer(next) })
            }
        }
    }
}

/** The device's voices for the prayer's language; a tap picks one and lets the reader hear it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VoiceSheet(
    engine: SpeechEngine,
    language: String,
    languageName: String,
    displayLanguage: String,
    chosen: String,
    onChoose: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    val voices = remember(engine, language, displayLanguage, engine.isReady) { engine.voices(language, displayLanguage) }
    // A voice the device no longer has reads as automatic, so show it that way.
    val selected = chosen.takeIf { id -> voices.any { it.id == id } }.orEmpty()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PrayerBg,
    ) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            Text(
                s.readAloudChooseVoice, color = PrayerGold, fontFamily = FontFamily.Serif, fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() },
            )
            Text(languageName, color = PrayerMuted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp, bottom = 8.dp))
        }
        LazyColumn(Modifier.weight(1f, fill = false), contentPadding = PaddingValues(bottom = 12.dp)) {
            item { VoiceRow(s.readAloudVoiceAuto, null, selected.isEmpty()) { onChoose("") } }
            items(voices, key = { it.id }) { voice ->
                val quality = when {
                    voice.online -> s.readAloudVoiceOnline
                    voice.natural -> s.readAloudVoiceNatural
                    else -> null
                }
                VoiceRow(
                    title = voice.name ?: s.readAloudVoiceNumber.replace("{n}", voice.number.toString()),
                    detail = listOfNotNull(voice.region.ifEmpty { null }, quality).joinToString(" · "),
                    selected = voice.id == selected,
                ) { onChoose(voice.id) }
            }
            item {
                if (engine.canInstallVoices) {
                    TextButton(onClick = engine::openVoiceInstall, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(s.readAloudInstallVoice, color = PrayerGold)
                    }
                } else {
                    Text(
                        s.readAloudMoreVoicesHint, color = PrayerMuted, style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceRow(title: String, detail: String?, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 24.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = if (selected) PrayerGold else PrayerCream, style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
            if (!detail.isNullOrEmpty()) Text(detail, color = PrayerMuted, style = MaterialTheme.typography.bodySmall)
        }
        if (selected) Icon(Icons.Filled.Check, null, tint = PrayerGold)
    }
}

/**
 * The whole prayer as one track: drag to any place and reading carries on from
 * the start of the word there (or waits there, if paused).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrayerSeekBar(reader: ReadAloudController, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    var dragging by remember { mutableStateOf<Float?>(null) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val dragged by interaction.collectIsDraggedAsState()

    val shown = rememberGlidingProgress(reader)

    val colors = SliderDefaults.colors(
        thumbColor = PrayerGold,
        activeTrackColor = PrayerGold,
        inactiveTrackColor = PrayerMuted.copy(alpha = 0.3f),
    )
    // A flat pill lying along the track; it grows a little while held, so the finger can see it.
    val held = pressed || dragged
    val markerWidth by animateDpAsState(if (held) 26.dp else 22.dp)
    val markerHeight by animateDpAsState(if (held) 12.dp else 10.dp)
    Slider(
        value = dragging ?: shown,
        onValueChange = { dragging = it },
        onValueChangeFinished = {
            dragging?.let(reader::seekTo)
            dragging = null
        },
        colors = colors,
        interactionSource = interaction,
        thumb = {
            // A fixed slot keeps the marker centred on the track whatever its animated size.
            Box(modifier = Modifier.size(width = 28.dp, height = 20.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(width = markerWidth, height = markerHeight)
                        .clip(RoundedCornerShape(50))
                        .background(PrayerGold),
                )
            }
        },
        track = { state ->
            SliderDefaults.Track(
                sliderState = state,
                colors = colors,
                thumbTrackGapSize = 0.dp,
                drawStopIndicator = null,
                modifier = Modifier.height(4.dp),
            )
        },
        modifier = modifier
            .height(32.dp)
            .semantics { contentDescription = s.readAloudPosition },
    )
}

/** Characters per second the voice reads at 1x, gaps between lines included; refined while playing. */
private const val DEFAULT_CHARS_PER_SECOND = 13f

/**
 * The seek bar's position, moving continuously while the voice reads. The voice
 * reports its place only as each word starts, and says nothing during the gaps
 * between lines, so following those reports makes the marker stop and start.
 * Instead the marker runs at the prayer's average reading pace (learned as it
 * plays, gaps included) and is steered gently towards the voice's real place:
 * faster when behind, slower when ahead, never stopping. Seeks, skips, pauses and
 * the end of the prayer snap straight to the new place.
 */
@Composable
private fun rememberGlidingProgress(reader: ReadAloudController): Float {
    var shown by remember { mutableFloatStateOf(reader.progress) }

    LaunchedEffect(reader.isPlaying, reader.speedIndex, reader.totalChars) {
        if (!reader.isPlaying || reader.totalChars == 0) {
            shown = reader.progress
            return@LaunchedEffect
        }
        val total = reader.totalChars.toFloat()
        val speed = ReadAloudController.SPEEDS[reader.speedIndex]
        var charsPerSecond = DEFAULT_CHARS_PER_SECOND * speed
        var last = withFrameNanos { it }
        var lastTarget = reader.progress
        // Pace measurement: where and when this stretch of uninterrupted reading began.
        var paceStartTime = last
        var paceStartChars = lastTarget * total
        shown = lastTarget

        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1e9f
            last = now
            val target = reader.progress
            val jump = abs(target - lastTarget) * total
            lastTarget = target

            if (jump > charsPerSecond * 2.5f) {
                // A seek or skip, not reading: go straight there and start measuring afresh.
                shown = target
                paceStartTime = now
                paceStartChars = target * total
                continue
            }

            val elapsed = (now - paceStartTime) / 1e9f
            if (elapsed > 3f) {
                val measured = (target * total - paceStartChars) / elapsed
                if (measured > 2f) charsPerSecond = measured
            }

            // Seconds the marker is behind (+) or ahead (-) of the voice, turned into a
            // gentle speed-up or slow-down; it never stops and never runs far ahead.
            val behind = (target - shown) * total / charsPerSecond
            val factor = (1f + behind * 0.6f).coerceIn(0.35f, 2.5f)
            val lead = charsPerSecond * 1.5f / total
            shown = (shown + charsPerSecond * factor * dt / total).coerceAtMost(target + lead).coerceIn(0f, 1f)
        }
    }
    return shown
}

/** "Next prayer · Hail Mary ›": moves on through the library without going back to the list. */
@Composable
private fun NextPrayerRow(title: String, onClick: () -> Unit) {
    val s = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = "${s.readAloudNextPrayer}: $title" }
            .heightIn(min = 48.dp)
            .padding(start = 20.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = s.readAloudNextPrayer.uppercase(),
            color = PrayerGold,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            color = PrayerCream,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = PrayerGold,
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
private fun BarIconButton(icon: DrawableResource, label: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Image(
            themedPainter(icon),
            contentDescription = label,
            modifier = Modifier.size(28.dp),
            alpha = if (enabled) 1f else 0.5f,
        )
    }
}

@Composable
private fun AboutPrayerCard(
    detail: PrayerDetail,
) {
    val s = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(
            2.dp,
            CardBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    themedPainter(Res.drawable.info),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = s.prayerDetailAboutTitle.uppercase(),
                    color = PrayerGold,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = detail.about.ifBlank { s.prayerDetailAboutFallback },
                color = PrayerCream,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
            )
        }
    }
}

private fun languageLabel(lang: String, s: Strings): String = AppLanguages.labelFor(lang, s)

private data class PrayerSection(
    val title: String?,
    val body: String
)

private fun sevenSorrowsImage(prayerId: String, sectionIndex: Int): DrawableResource? {
    if (prayerId != "seven-sorrows") return null
    return SevenSorrowsImages.getOrNull(sectionIndex - 1)
}

private fun splitPrayerSections(bodyMd: String): List<PrayerSection> =
    prayerSections(bodyMd).map { (title, body) -> PrayerSection(title, body) }
