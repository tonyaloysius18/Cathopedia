package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.groups.Groups
import com.ynotlabs.cathopedia.groups.ListingDoc
import com.ynotlabs.cathopedia.groups.Listings
import com.ynotlabs.cathopedia.groups.PilgrimAccount
import com.ynotlabs.cathopedia.groups.ReportDoc
import com.ynotlabs.cathopedia.i18n.AppLanguages
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.prayers.date
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Pilgrimages organisers list for anyone to join. Each organiser is checked first; bookings happen with them, not here. */
@Composable
fun PublicPilgrimagesScreen(language: String, onSignIn: () -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val uri = LocalUriHandler.current
    val today = remember { LiturgicalCalendar.today() }
    var all by remember { mutableStateOf<List<ListingDoc>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf<String?>(null) }
    var reporting by remember { mutableStateOf<ListingDoc?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        runCatching { Listings.approved(today.toString()) }.onSuccess { all = it }.onFailure { failed = true; all = emptyList() }
    }
    val shown = all.orEmpty().filter { l ->
        (lang == null || l.language == lang) &&
            (query.isBlank() || listOf(l.name, l.place, l.organiser, l.parish).any { it.contains(query.trim(), ignoreCase = true) })
    }

    ArticleScaffold(
        title = t["screen.group.public_title"],
        subtitle = t["screen.group.public_subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        listState = rememberKeyboardClosingListState(),
    ) {
        item(key = "intro") { ArticleIntroCard(t["screen.group.public_intro"]) }
        item(key = "search") {
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PlanField(query, t["screen.group.public_search"], 60) { query = it }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(lang == null, { lang = null }, label = { Text(t["screen.group.public_any_lang"]) }, colors = groupChipColors())
                    for (code in all.orEmpty().map { it.language }.distinct().sorted()) {
                        FilterChip(lang == code, { lang = if (lang == code) null else code }, label = { Text(languageName(code)) }, colors = groupChipColors())
                    }
                }
            }
        }
        when {
            all == null -> item(key = "wait") { Waiting() }
            failed -> item(key = "failed") { GroupNote(t["screen.group.offline"], Modifier.padding(top = 16.dp)) }
            shown.isEmpty() -> item(key = "none") { GroupNote(t["screen.group.public_none"], Modifier.padding(top = 16.dp)) }
        }
        items(shown, key = { it.id }) { listing ->
            ListingCard(
                listing, t,
                onContact = { runCatching { uri.openUri(contactUri(listing.contact)) } },
                onReport = { if (PilgrimAccount.signedIn) reporting = listing else onSignIn() },
            )
        }
        notice?.let { item(key = "notice") { GroupNote(it, Modifier.padding(top = 12.dp)) } }
    }

    reporting?.let { listing ->
        ReportDialog(
            onSend = { reason ->
                reporting = null
                scope.launch {
                    runCatching { Listings.report("listing", listing.id, listing.id, listing.name, reason) }
                        .onSuccess { notice = t["screen.group.report_sent"] }
                }
            },
            onDismiss = { reporting = null },
        )
    }
}

@Composable
private fun ListingCard(listing: ListingDoc, t: ScreenText, onContact: () -> Unit, onReport: (() -> Unit)?) {
    GroupSurface(Modifier.padding(top = 12.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(listing.name, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 19.sp, lineHeight = 24.sp)
            Text(t.listingDates(listing), color = ArticleGold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("${listing.place} · ${languageName(listing.language)}", color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
            Text(
                t["screen.group.public_organiser"].replace("{name}", listing.organiser) + if (listing.parish.isNotBlank()) " · ${listing.parish}" else "",
                color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp,
            )
            if (listing.description.isNotBlank()) {
                SelectionContainer { Text(listing.description, color = ArticleCream, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 6.dp)) }
            }
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onContact, border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)), modifier = Modifier.weight(1f).heightIn(min = 46.dp)) {
                    Text(t["screen.group.public_contact"], color = ArticleGold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                if (onReport != null) TextButton(onClick = onReport) { Text(t["screen.group.report"], color = ArticleMuted, fontSize = 14.sp) }
            }
        }
    }
}

/** The leader asks for their group's pilgrimage to be listed publicly, sees where the request stands, or withdraws it. */
@Composable
fun ListingFormScreen(groupId: String, language: String, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    var form by remember { mutableStateOf<ListingDoc?>(null) }
    var current by remember { mutableStateOf<ListingDoc?>(null) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(groupId) {
        val existing = Listings.forGroup(groupId)
        current = existing
        val plan = Groups.get(groupId)?.planOrNull()
        form = existing ?: ListingDoc(
            id = groupId,
            name = plan?.name.orEmpty(),
            start = plan?.start?.toString().orEmpty(),
            days = plan?.days ?: 1,
            place = plan?.place?.name ?: plan?.town.orEmpty(),
            language = language,
        )
    }

    ArticleScaffold(
        title = t["screen.group.listing_title"],
        subtitle = t["screen.group.public_title"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        listState = rememberKeyboardClosingListState(),
    ) {
        val f = form ?: run { item(key = "wait") { Waiting() }; return@ArticleScaffold }
        item(key = "intro") { ArticleIntroCard(t["screen.group.listing_intro"]) }
        current?.let { c ->
            item(key = "status") {
                Column(Modifier.padding(top = 14.dp)) {
                    PlanRow(t["screen.group.listing_row"], t["screen.group.status.${c.status}"]) {}
                    if (c.note.isNotBlank()) GroupNote(c.note, Modifier.padding(top = 6.dp))
                }
            }
        }
        item(key = "fields") {
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GroupNote("${f.name} · ${t.listingDates(f)}")
                PlanField(f.place, t["screen.pilgrimage.town"], 120) { form = f.copy(place = it) }
                PlanField(f.organiser, t["screen.group.organiser"], 120) { form = f.copy(organiser = it) }
                PlanField(f.parish, t["screen.group.parish"], 120) { form = f.copy(parish = it) }
                PlanField(f.contact, t["screen.group.contact"], 200, supporting = t["screen.group.contact_hint"], plain = true) { form = f.copy(contact = it) }
                Text(t["screen.group.language"], color = ArticleMuted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (l in AppLanguages.all) {
                        FilterChip(f.language == l.code, { form = f.copy(language = l.code) }, label = { Text(l.nativeName) }, colors = groupChipColors())
                    }
                }
                PlanField(f.description, t["screen.group.description"], Listings.MAX_TEXT, lines = 6) { form = f.copy(description = it) }
                GroupNote(t["screen.group.listing_terms"])
                val ready = f.organiser.isNotBlank() && f.contact.isNotBlank() && f.place.isNotBlank() && f.start.isNotBlank()
                GroupButton(t["screen.group.submit"], enabled = ready && !busy) {
                    busy = true; failure = null
                    scope.launch {
                        runCatching { Listings.submit(f); Listings.forGroup(groupId) }
                            .onSuccess { current = it }.onFailure { failure = it.message ?: "" }
                        busy = false
                    }
                }
                if (current != null) TextButton(onClick = {
                    scope.launch { runCatching { Listings.withdraw(groupId) }.onSuccess { current = null }.onFailure { failure = it.message ?: "" } }
                }) { Text(t["screen.group.withdraw"], color = GroupRed, fontSize = 14.sp) }
                failure?.let { FailureText(t, it) }
            }
        }
    }
}

/** For administrators: approve or turn down listings after checking the organiser, and deal with reports. */
@Composable
fun ListingReviewScreen(onBack: () -> Unit) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val uri = LocalUriHandler.current
    var pending by remember { mutableStateOf<List<ListingDoc>?>(null) }
    var reports by remember { mutableStateOf<List<ReportDoc>>(emptyList()) }
    var failure by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    LaunchedEffect(refresh) {
        runCatching {
            pending = Listings.pending()
            reports = Listings.openReports()
        }.onFailure { failure = it.message ?: ""; pending = emptyList() }
    }
    fun act(block: suspend () -> Unit) {
        scope.launch { runCatching { block() }.onSuccess { refresh++ }.onFailure { failure = it.message ?: "" } }
    }

    ArticleScaffold(title = t["screen.group.review_title"], subtitle = t["screen.group.public_title"], backDescription = LocalStrings.current.back, onBack = onBack) {
        item(key = "pending") { PlanHeading(t["screen.group.status.pending"]) }
        val waiting = pending
        if (waiting == null) item(key = "wait") { Waiting() }
        else if (waiting.isEmpty()) item(key = "none") { GroupNote(t["screen.group.review_none"]) }
        items(waiting.orEmpty(), key = { "l-${it.id}" }) { listing ->
            var note by remember(listing.id) { mutableStateOf("") }
            Column {
                ListingCard(listing, t, onContact = { runCatching { uri.openUri(contactUri(listing.contact)) } }, onReport = null)
                SelectionContainer { GroupNote(listing.contact, Modifier.padding(top = 6.dp)) }
                PlanField(note, t["screen.group.review_note"], 500, Modifier.padding(top = 8.dp)) { note = it }
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) { GroupButton(t["screen.group.approve"]) { act { Listings.review(listing.id, true, note) } } }
                    Column(Modifier.weight(1f)) { GroupButton(t["screen.group.reject"], color = GroupRed) { act { Listings.review(listing.id, false, note) } } }
                }
            }
        }
        item(key = "reports") { PlanHeading(t["screen.group.reports"]) }
        if (reports.isEmpty()) item(key = "no-reports") { GroupNote(t["screen.group.review_none"]) }
        items(reports, key = { "r-${it.id}" }) { report ->
            GroupSurface(Modifier.padding(top = 10.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${report.kind} · ${t.postTime(report.createdAt)}", color = ArticleMuted, fontSize = 12.sp)
                    Text(report.text, color = ArticleCream, fontSize = 15.sp, lineHeight = 21.sp)
                    if (report.reason.isNotBlank()) Text("“${report.reason}”", color = ArticleGold, fontSize = 14.sp, lineHeight = 20.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val remove: (suspend () -> Unit)? = when (report.kind) {
                            "listing" -> { { Listings.review(report.targetId, false, ""); Listings.closeReport(report.id) } }
                            "announcement" -> { { Groups.deletePost(report.groupId, Groups.ANNOUNCEMENTS, report.targetId); Listings.closeReport(report.id) } }
                            "intention" -> { { Groups.deletePost(report.groupId, Groups.INTENTIONS, report.targetId); Listings.closeReport(report.id) } }
                            else -> null
                        }
                        if (remove != null) TextButton(onClick = { act(remove) }) { Text(t["screen.group.take_down"], color = GroupRed) }
                        TextButton(onClick = { act { Listings.closeReport(report.id) } }) { Text(t["screen.group.dismiss"], color = ArticleMuted) }
                    }
                }
            }
        }
        failure?.let { item(key = "failure") { FailureText(t, it) } }
    }
}

internal fun ScreenText.listingDates(l: ListingDoc): String = runCatching {
    val start = LocalDate.parse(l.start)
    val end = LocalDate.fromEpochDays(start.toEpochDays() + l.days - 1)
    if (l.days <= 1) "${date(start)} ${start.year}" else "${date(start)} – ${date(end)} ${end.year}"
}.getOrDefault(l.start)

private fun languageName(code: String): String = AppLanguages.all.firstOrNull { it.code == code }?.nativeName ?: code

/** A website or an email address, made into something the phone can open. */
internal fun contactUri(contact: String): String {
    val c = contact.trim()
    return when {
        "://" in c || c.startsWith("mailto:") -> c
        "@" in c && " " !in c -> "mailto:$c"
        else -> "https://$c"
    }
}
