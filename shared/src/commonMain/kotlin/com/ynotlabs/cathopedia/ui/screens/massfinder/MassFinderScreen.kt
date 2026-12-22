package com.ynotlabs.cathopedia.ui.screens.massfinder

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.maps.ChurchMapLocation
import com.ynotlabs.cathopedia.maps.openAppleChurchMap
import com.ynotlabs.cathopedia.maps.supportsAppleChurchMaps
import com.ynotlabs.cathopedia.massfinder.FinderResult
import com.ynotlabs.cathopedia.massfinder.LocateResult
import com.ynotlabs.cathopedia.massfinder.MassFinder
import com.ynotlabs.cathopedia.massfinder.NearbyChurch
import com.ynotlabs.cathopedia.massfinder.PlaceSuggestion
import com.ynotlabs.cathopedia.massfinder.rememberDeviceLocator
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.resources.explore_churches
import com.ynotlabs.cathopedia.resources.ic_clock
import com.ynotlabs.cathopedia.resources.ic_directions
import com.ynotlabs.cathopedia.resources.ic_find_mass
import com.ynotlabs.cathopedia.resources.ic_my_location
import com.ynotlabs.cathopedia.resources.ic_open_link
import com.ynotlabs.cathopedia.resources.nav_search
import com.ynotlabs.cathopedia.ui.components.CathopediaBackButton
import com.ynotlabs.cathopedia.ui.navigation.MassFinderPlace
import com.ynotlabs.cathopedia.ui.theme.imageFade
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource

private sealed interface FinderState {
    data object Idle : FinderState
    data object Locating : FinderState
    data object Searching : FinderState
    data class Message(val key: String) : FinderState
    data class Done(val result: FinderResult.Found) : FinderState
}

/**
 * Find a Mass: nearby Catholic churches from OpenStreetMap, and buttons that open the Mass-times
 * websites (MessesInfo, MassTimes, weekdaymasses.org.uk) at the same place. Their listings are
 * never copied into the app; see [MassFinder].
 */
@Composable
fun MassFinderScreen(language: String, start: MassFinderPlace?, onBack: () -> Unit) {
    val s = LocalStrings.current
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val locator = rememberDeviceLocator()
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf(start?.name.orEmpty()) }
    var state by remember { mutableStateOf<FinderState>(FinderState.Idle) }
    val busy = state == FinderState.Locating || state == FinderState.Searching
    var suggestions by remember { mutableStateOf<List<PlaceSuggestion>>(emptyList()) }
    /** The text a suggestion just filled in, so picking a town doesn't fetch suggestions for it again. */
    var picked by remember { mutableStateOf(start?.name) }

    // Suggest towns once typing pauses (Photon's fair use: no request per keystroke).
    LaunchedEffect(query) {
        val typed = query.trim()
        if (typed.length < 3 || typed == picked) {
            suggestions = emptyList()
            return@LaunchedEffect
        }
        delay(350)
        suggestions = MassFinder.suggestTowns(typed, language)
    }

    fun show(result: FinderResult) {
        state = when (result) {
            is FinderResult.Found -> FinderState.Done(result)
            FinderResult.PlaceNotFound -> FinderState.Message("screen.massfinder.not_found")
            FinderResult.Offline -> FinderState.Message("screen.massfinder.offline")
        }
    }

    fun searchTown() {
        if (query.isBlank() || busy) return
        focus.clearFocus()
        picked = query.trim()
        suggestions = emptyList()
        state = FinderState.Searching
        scope.launch { show(MassFinder.searchTown(query, language)) }
    }

    fun pick(suggestion: PlaceSuggestion) {
        if (busy) return
        focus.clearFocus()
        picked = suggestion.name
        query = suggestion.name
        suggestions = emptyList()
        state = FinderState.Searching
        scope.launch { show(MassFinder.searchPlace(suggestion.place)) }
    }

    fun searchHere() {
        if (busy) return
        focus.clearFocus()
        suggestions = emptyList()
        state = FinderState.Locating
        scope.launch {
            when (val located = locator.locate()) {
                is LocateResult.Found -> {
                    state = FinderState.Searching
                    show(MassFinder.searchNear(located.point, language))
                }
                LocateResult.Denied -> state = FinderState.Message("screen.massfinder.denied")
                LocateResult.Unavailable -> state = FinderState.Message("screen.massfinder.no_location")
            }
        }
    }

    // Opened from a pilgrimage: the reader asked for Masses there, so search at once.
    LaunchedEffect(start) {
        if (start == null) return@LaunchedEffect
        state = FinderState.Searching
        show(
            if (start.point == null) MassFinder.searchTown(start.name, language)
            else MassFinder.searchNear(start.point, language),
        )
    }

    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(colors.background)) {
        FinderHero(onBack = onBack, backLabel = s.back)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = ::searchHere,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    ) {
                        Image(themedPainter(Res.drawable.ic_my_location), null, Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(t["screen.massfinder.use_location"], fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        t["screen.massfinder.or"],
                        color = colors.onSurfaceVariant, fontSize = 13.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !busy,
                        placeholder = { Text(t["screen.massfinder.search_hint"]) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { searchTown() }),
                        trailingIcon = {
                            IconButton(onClick = ::searchTown, enabled = query.isNotBlank() && !busy) {
                                Image(themedPainter(Res.drawable.nav_search), t["screen.massfinder.search"], modifier = Modifier.size(24.dp))
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                        ),
                    )
                    if (suggestions.isNotEmpty() && !busy) {
                        SuggestionList(suggestions, onPick = ::pick)
                    }
                }
            }

            when (val current = state) {
                FinderState.Idle -> item(key = "intro") { Note(t["screen.massfinder.intro"]) }
                FinderState.Locating, FinderState.Searching -> item(key = "busy") {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = colors.primary, strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            t[if (current == FinderState.Locating) "screen.massfinder.locating" else "screen.massfinder.searching"],
                            color = colors.onSurfaceVariant, fontSize = 14.sp,
                        )
                    }
                }
                is FinderState.Message -> item(key = "message") { Note(t[current.key]) }
                is FinderState.Done -> {
                    val place = current.result.place
                    item(key = "times_header") {
                        SectionTitle(
                            place.label?.let { t["screen.massfinder.times_in"].replace("{place}", it) }
                                ?: t["screen.massfinder.times_here"],
                        )
                    }
                    item(key = "times_note") { Note(t["screen.massfinder.times_note"]) }
                    val inFrance = place.countryCode in MassFinder.messesInfoCountries
                    val messesInfo = if (inFrance) {
                        MassFinder.messesInfoUrl(
                            place.postcode ?: current.result.churches.firstNotNullOfOrNull { it.postcode },
                            place.city,
                        )
                    } else null
                    if (messesInfo != null) {
                        item(key = "messesinfo") {
                            SiteLink("MessesInfo", t["screen.massfinder.site.messesinfo"], messesInfo, highlighted = true)
                        }
                    }
                    item(key = "masstimes") {
                        SiteLink("MassTimes.org", t["screen.massfinder.site.masstimes"], MassFinder.massTimesUrl(place.point),
                            highlighted = messesInfo == null)
                    }
                    item(key = "weekdaymasses") {
                        SiteLink("weekdaymasses.org.uk", t["screen.massfinder.site.weekdaymasses"], MassFinder.weekdayMassesUrl(place.point))
                    }
                    item(key = "churches_header") {
                        Spacer(Modifier.height(8.dp))
                        SectionTitle(t["screen.massfinder.churches"])
                    }
                    if (current.result.mapUnavailable) {
                        item(key = "map_busy") { Note(t["screen.massfinder.map_busy"]) }
                    } else if (current.result.churches.isEmpty()) {
                        item(key = "no_churches") { Note(t["screen.massfinder.no_churches"]) }
                    } else {
                        items(current.result.churches, key = { it.id }) { church -> ChurchRow(church) }
                    }
                    item(key = "credit") {
                        Text(
                            t["screen.massfinder.credit"],
                            color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinderHero(onBack: () -> Unit, backLabel: String) {
    val t = LocalScreenText.current
    val bg = MaterialTheme.colorScheme.background
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize()) {
            Image(
                painter = themedPainter(Res.drawable.explore_churches),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.TopEnd,
                modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.62f).fillMaxHeight(),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        0f to bg, 0.42f to bg.imageFade(0.96f), 0.70f to bg.imageFade(0.40f), 1f to Color.Transparent,
                    ),
                ),
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, bg.imageFade(0.16f), bg))))
        }
        Column(Modifier.statusBarsPadding().padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CathopediaBackButton(onClick = onBack, contentDescription = backLabel)
                Spacer(Modifier.width(12.dp))
                Text(
                    t["screen.massfinder.title"],
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
            }
            Text(
                t["screen.massfinder.subtitle"],
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, lineHeight = 19.sp,
                modifier = Modifier.fillMaxWidth(0.62f).padding(top = 8.dp),
            )
        }
    }
}

/** The drop-down of towns under the search field. */
@Composable
private fun SuggestionList(suggestions: List<PlaceSuggestion>, onPick: (PlaceSuggestion) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 4.dp,
    ) {
        Column {
            suggestions.forEachIndexed { index, suggestion ->
                if (index > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(suggestion) }.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(themedPainter(Res.drawable.ic_find_mass), null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(suggestion.name, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        suggestion.detail?.let {
                            Text(it, color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Serif,
        fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun Note(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, lineHeight = 20.sp)
}

/** One Mass-times website, opened in the browser at the searched place. */
@Composable
private fun SiteLink(name: String, description: String, url: String, highlighted: Boolean = false) {
    val uriHandler = LocalUriHandler.current
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { runCatching { uriHandler.openUri(url) } },
        shape = RoundedCornerShape(18.dp),
        color = if (highlighted) colors.primary.copy(alpha = 0.10f) else colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (highlighted) colors.primary.copy(alpha = 0.7f) else colors.outlineVariant),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(colors.primary.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
                Image(themedPainter(Res.drawable.ic_clock), null, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(name, color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = colors.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Image(themedPainter(Res.drawable.ic_open_link), null, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun ChurchRow(church: NearbyChurch) {
    val t = LocalScreenText.current
    val uriHandler = LocalUriHandler.current
    val colors = MaterialTheme.colorScheme
    val name = church.name ?: t["screen.massfinder.unnamed"]
    var choosingMap by remember(church.id) { mutableStateOf(false) }
    val location = remember(church.id) {
        ChurchMapLocation.from(listOfNotNull(name, church.city).distinct().joinToString(", "),
            church.point.latitude, church.point.longitude, church.address)
    }

    fun openMap(apple: Boolean) {
        choosingMap = false
        val target = location ?: return
        runCatching {
            if (!apple || !openAppleChurchMap(target, directions = true)) uriHandler.openUri(target.googleMapsUrl(directions = true))
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    name, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                )
                Text(
                    formatDistance(church.distanceKm), color = colors.primary, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 10.dp, top = 2.dp),
                )
            }
            church.address?.let { address ->
                Row(
                    Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(themedPainter(Res.drawable.ic_find_mass), null, modifier = Modifier.size(24.dp))
                    Text(address, color = colors.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
            church.serviceTimes?.let { times ->
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Top) {
                    Image(themedPainter(Res.drawable.ic_clock), null, modifier = Modifier.size(24.dp).padding(top = 2.dp))
                    Text(
                        t["screen.massfinder.listed_times"].replace("{times}", times),
                        color = colors.onSurface, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (location != null) {
                    SmallAction(Res.drawable.ic_directions, t["screen.massfinder.directions"]) {
                        if (supportsAppleChurchMaps) choosingMap = true else openMap(apple = false)
                    }
                }
                church.website?.let { site ->
                    SmallAction(Res.drawable.ic_open_link, t["screen.massfinder.website"]) { runCatching { uriHandler.openUri(site) } }
                }
            }
        }
    }

    if (choosingMap) {
        AlertDialog(
            onDismissRequest = { choosingMap = false },
            title = { Text(t["screen.church.maps.choose"]) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(name, modifier = Modifier.padding(bottom = 4.dp))
                    OutlinedButton(onClick = { openMap(apple = true) }, modifier = Modifier.fillMaxWidth()) { Text("Apple Maps") }
                    OutlinedButton(onClick = { openMap(apple = false) }, modifier = Modifier.fillMaxWidth()) { Text("Google Maps") }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { choosingMap = false }) { Text(t["screen.church.maps.cancel"]) } },
        )
    }
}

@Composable
private fun SmallAction(icon: DrawableResource, label: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.6f)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
    ) {
        Image(themedPainter(icon), null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp)
    }
}

private fun formatDistance(km: Double): String =
    if (km < 1) "${(km * 1000 / 10).toInt() * 10} m"
    else "${(km * 10).toInt() / 10}.${(km * 10).toInt() % 10} km"
