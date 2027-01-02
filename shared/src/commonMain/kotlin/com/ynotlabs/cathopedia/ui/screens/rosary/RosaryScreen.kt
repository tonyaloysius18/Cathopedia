package com.ynotlabs.cathopedia.ui.screens.rosary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.data.PreferenceKeys
import com.ynotlabs.cathopedia.data.RosarySessionRepository
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.model.MysterySet
import com.ynotlabs.cathopedia.model.MysterySummary
import com.ynotlabs.cathopedia.model.RosaryMeter
import com.ynotlabs.cathopedia.model.RosarySessionState
import com.ynotlabs.cathopedia.rosary.RosaryDesign
import com.ynotlabs.cathopedia.rosary.RosaryLanguages
import com.ynotlabs.cathopedia.rosary.ownRosaryDesign
import com.ynotlabs.cathopedia.rosary.mysterySetForDate
import com.ynotlabs.cathopedia.ui.components.LocalRosaryDesign
import com.ynotlabs.cathopedia.ui.theme.RosaryTheme
import kotlinx.coroutines.launch

/** Landing, mystery selection, praying mode, and exact-session resume for the Rosary feature. */
@Composable
fun RosaryScreen(
    repository: CathopediaRepository,
    sessionRepository: RosarySessionRepository,
    carouselOnLeft: Boolean,
    language: String,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var showLanding by remember { mutableStateOf(true) }
    var resumeSession by remember { mutableStateOf<RosarySessionState?>(null) }
    var activeSession by remember { mutableStateOf<RosarySessionState?>(null) }
    var showDesign by remember { mutableStateOf(false) }
    var design by remember { mutableStateOf(RosaryDesign.decode(repository.getPreference(PreferenceKeys.ROSARY_DESIGN))) }
    var ownDesign by remember {
        mutableStateOf(ownRosaryDesign(repository.getPreference(PreferenceKeys.ROSARY_OWN_DESIGN), design))
    }
    var languages by remember {
        mutableStateOf(
            RosaryLanguages.decode(repository.getPreference(PreferenceKeys.ROSARY_LANGUAGES), AppLanguages.contentCodes),
        )
    }
    val todayMysterySet = remember { mysterySetForDate(LiturgicalCalendar.today()) }
    var meter by remember {
        mutableStateOf(
            RosaryMeter(
                totalCompleted = 0,
                completedThisMonth = 0,
                byMysterySet = emptyMap(),
                completionTimestamps = emptyList(),
            ),
        )
    }
    var localized by remember(language) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var mysteriesBySet by remember(language) {
        mutableStateOf<Map<MysterySet, List<MysterySummary>>>(emptyMap())
    }

    LaunchedEffect(showLanding, language) {
        if (showLanding) {
            sessionRepository.abandonStale()
            resumeSession = sessionRepository.resumeInProgress()
            meter = sessionRepository.meter()
            localized = repository.resolveHubStrings(
                RosaryStringKeys.landing + MysteryDialogStringKeys.all + RosaryDesignStringKeys.all +
                    MysterySet.entries.map { "rosary.mystery.${it.tag}" },
                language,
            )
            mysteriesBySet = MysterySet.entries.associateWith { set ->
                repository.listMysteries(set, language)
            }
        }
    }

    fun startMysterySet(set: MysterySet) {
        scope.launch {
            val id = sessionRepository.startSession(set)
            activeSession = sessionRepository.session(id)
            showLanding = false
        }
    }

    CompositionLocalProvider(LocalRosaryDesign provides design) {
    RosaryTheme {
        if (showDesign) {
            RosaryDesignScreen(
                strings = localized,
                language = language,
                design = design,
                ownDesign = ownDesign,
                languages = languages,
                onDesignChange = {
                    design = it
                    repository.setPreference(PreferenceKeys.ROSARY_DESIGN, it.encode())
                },
                onOwnDesignChange = {
                    ownDesign = it
                    design = it
                    repository.setPreference(PreferenceKeys.ROSARY_OWN_DESIGN, it.encode())
                    repository.setPreference(PreferenceKeys.ROSARY_DESIGN, it.encode())
                },
                onLanguagesChange = {
                    languages = it
                    repository.setPreference(PreferenceKeys.ROSARY_LANGUAGES, it.encode())
                },
                onBack = { showDesign = false },
            )
        } else if (showLanding) {
            RosaryLandingScreen(
                strings = localized,
                mysteriesBySet = mysteriesBySet,
                resumeSession = resumeSession,
                meter = meter,
                todaySet = todayMysterySet,
                onStart = { startMysterySet(todayMysterySet) },
                onResume = { session ->
                    activeSession = session
                    showLanding = false
                },
                onMysterySelected = ::startMysterySet,
                onDesign = { showDesign = true },
                onBack = onBack,
            )
        } else {
            activeSession?.let { session ->
                RosaryPrayingScreen(
                    repository = repository,
                    sessionRepository = sessionRepository,
                    language = language,
                    languages = languages,
                    session = session,
                    carouselOnLeft = carouselOnLeft,
                    onClose = { showLanding = true },
                    onCompleted = {
                        activeSession = null
                        showLanding = true
                    },
                )
            }
        }
    }
    }
}
