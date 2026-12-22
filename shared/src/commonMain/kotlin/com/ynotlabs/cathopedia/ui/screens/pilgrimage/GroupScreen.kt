package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.groups.Coming
import com.ynotlabs.cathopedia.groups.GroupDoc
import com.ynotlabs.cathopedia.groups.GroupRole
import com.ynotlabs.cathopedia.groups.Groups
import com.ynotlabs.cathopedia.groups.JoinLinks
import com.ynotlabs.cathopedia.groups.Listings
import com.ynotlabs.cathopedia.groups.ListingDoc
import com.ynotlabs.cathopedia.groups.ListingStatus
import com.ynotlabs.cathopedia.groups.MemberDoc
import com.ynotlabs.cathopedia.groups.PilgrimAccount
import com.ynotlabs.cathopedia.groups.PostDoc
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.pilgrimage.PilgrimLink
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.PilgrimagePlans
import com.ynotlabs.cathopedia.share.rememberPlanSharer
import com.ynotlabs.cathopedia.ui.navigation.MassFinderPlace
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.prayers.date
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import com.ynotlabs.cathopedia.resources.ic_copy
import com.ynotlabs.cathopedia.resources.ic_find_mass
import com.ynotlabs.cathopedia.resources.ic_paste
import com.ynotlabs.cathopedia.resources.ic_share
import com.ynotlabs.cathopedia.resources.Res
import com.ynotlabs.cathopedia.ui.theme.themedPainter

private const val HIDDEN_KEY = "groups.hidden_people"

/** A pilgrimage group: the shared plan, where to meet, the leader's announcements, intentions and who is coming. */
@Composable
fun GroupScreen(
    id: String,
    repository: CathopediaRepository,
    language: String,
    onOpenLink: (PilgrimLink) -> Unit,
    onFindMass: (MassFinderPlace) -> Unit,
    onOpenPlan: (String) -> Unit,
    onListing: () -> Unit,
    onAccount: () -> Unit,
    onGone: () -> Unit,
    onBack: () -> Unit,
) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val sharer = rememberPlanSharer()
    val today = remember { LiturgicalCalendar.today() }
    val me = PilgrimAccount.uid
    val group by remember(id) { Groups.watch(id) }.collectAsState(null)
    val members by remember(id) { Groups.watchMembers(id) }.collectAsState(emptyList())
    val announcements by remember(id) { Groups.watchPosts(id, Groups.ANNOUNCEMENTS) }.collectAsState(emptyList())
    val intentions by remember(id) { Groups.watchPosts(id, Groups.INTENTIONS) }.collectAsState(emptyList())
    var loaded by remember(id) { mutableStateOf(false) }
    var listing by remember(id) { mutableStateOf<ListingDoc?>(null) }
    var hidden by remember { mutableStateOf(repository.getPreference(HIDDEN_KEY).orEmpty().split(',').filter { it.isNotBlank() }.toSet()) }
    var editingMeeting by remember { mutableStateOf(false) }
    var reporting by remember { mutableStateOf<Pair<String, PostDoc>?>(null) }
    var removing by remember { mutableStateOf<MemberDoc?>(null) }
    var leaving by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(id) {
        loaded = runCatching { Groups.get(id) }.getOrNull() != null || group != null
        listing = runCatching { Listings.forGroup(id) }.getOrNull()
    }
    LaunchedEffect(group) { if (group != null) loaded = true }

    fun act(done: String? = null, block: suspend () -> Unit) {
        failure = null
        scope.launch { runCatching { block() }.onSuccess { if (done != null) notice = done }.onFailure { failure = it.message ?: "" } }
    }

    fun hide(uid: String, hide: Boolean) {
        hidden = if (hide) hidden + uid else hidden - uid
        repository.setPreference(HIDDEN_KEY, hidden.joinToString(","))
    }

    val doc = group
    val plan = remember(doc?.plan) { doc?.let { PilgrimagePlans.fromShared(it.plan, it.id) } }
    val role = doc?.roleOf(me)
    val leader = role == GroupRole.LEADER
    val canAnnounce = role == GroupRole.LEADER || role == GroupRole.HELPER
    val mine = members.firstOrNull { it.uid == me }

    ArticleScaffold(
        title = doc?.name ?: t["screen.group.title"],
        subtitle = role?.let { t["screen.group.role.$it"] } ?: t["screen.group.title"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        listState = rememberKeyboardClosingListState(),
    ) {
        if (doc == null || plan == null || role == null) {
            item(key = "none") { if (loaded) GroupNote(t["screen.group.group_gone"], Modifier.padding(top = 18.dp)) else Waiting() }
            return@ArticleScaffold
        }

        item(key = "top") {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlaceCard(plan, t.statusOf(plan, today), onOpenLink, dates = t.datesOf(plan))
                val here = plan.place?.name ?: plan.town
                if (here.isNotEmpty()) {
                    ActionButton(Res.drawable.ic_find_mass, t["screen.massfinder.title"], Modifier.fillMaxWidth()) {
                        onFindMass(MassFinderPlace(here))
                    }
                }
            }
        }

        if (leader) item(key = "invite-strip") {
            InviteStrip(doc.joinCode, onShare = { sharer.text(t.inviteMessage(doc)) })
        }

        if (mine != null) item(key = "coming") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PlanHeading(t["screen.group.you_coming"])
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (answer in listOf(Coming.GOING, Coming.UNSURE, Coming.NOT_GOING)) {
                        FilterChip(
                            selected = mine.coming == answer,
                            onClick = { act { Groups.setComing(id, answer) } },
                            label = { Text(t["screen.group.coming.$answer"]) },
                            colors = groupChipColors(),
                        )
                    }
                }
            }
        }

        item(key = "announcements") { PlanHeading(t["screen.group.announcements"]) }
        if (canAnnounce) item(key = "announce") {
            PostComposer(t["screen.group.announce_hint"]) { text -> act { Groups.post(id, Groups.ANNOUNCEMENTS, text, mine?.name.orEmpty()) } }
        }
        if (announcements.isEmpty()) item(key = "announce-none") { GroupNote(t["screen.group.announce_none"]) }
        items(announcements, key = { "a-${it.id}" }) { post ->
            PostCard(
                post, me, leader, hidden = post.authorId in hidden,
                onDelete = { act { Groups.deletePost(id, Groups.ANNOUNCEMENTS, post.id) } },
                onReport = { reporting = "announcement" to post },
                onHide = { hide(post.authorId, it) },
            )
        }

        if (canAnnounce || doc.meetingPoint.isNotBlank() || doc.meetingTime.isNotBlank()) item(key = "meeting") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanHeading(t["screen.group.meeting"])
                GroupSurface {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (doc.meetingPoint.isBlank() && doc.meetingTime.isBlank()) {
                            Text(t["screen.group.meeting_none"], color = ArticleMuted, fontSize = 14.sp, lineHeight = 20.sp)
                        } else {
                            if (doc.meetingTime.isNotBlank()) Text(doc.meetingTime, color = ArticleGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            SelectionContainer { Text(doc.meetingPoint, color = ArticleCream, fontSize = 16.sp, lineHeight = 22.sp) }
                        }
                        if (canAnnounce) TextButton(onClick = { editingMeeting = true }) {
                            Text(t["screen.group.meeting_edit"], color = ArticleGold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        item(key = "programme") { PlanHeading(t["screen.pilgrimage.programme"]) }
        // Only the days with something planned; a row of empty days says nothing.
        val days = (1..plan.days).map { it to plan.programme(it) }.filter { it.second.isNotEmpty() }
        if (days.isEmpty()) item(key = "programme-none") { GroupNote(t["screen.group.programme_none"], Modifier.padding(top = 6.dp)) }
        days.forEach { (day, stops) ->
            item(key = "day-$day") {
                DayHeader(
                    title = t["screen.plans.day"].replace("{n}", day.toString()),
                    date = t.date(plan.dateOf(day)),
                    isToday = plan.dateOf(day) == today,
                    addLabel = "",
                    onAdd = null,
                )
            }
            items(stops, key = { "stop-${it.id}" }) { stop -> StopCard(stop, onEdit = null, onOpenLink = onOpenLink) }
        }
        if (leader) item(key = "edit-plan") {
            GroupNote(t["screen.group.leader_edits"], Modifier.padding(top = 6.dp))
        }

        item(key = "intentions") { PlanHeading(t["screen.group.intentions"]) }
        item(key = "intend") {
            PostComposer(t["screen.group.intention_hint"]) { text -> act { Groups.post(id, Groups.INTENTIONS, text, mine?.name.orEmpty()) } }
        }
        if (intentions.isEmpty()) item(key = "intend-none") { GroupNote(t["screen.group.intention_none"]) }
        items(intentions, key = { "i-${it.id}" }) { post ->
            PostCard(
                post, me, leader, hidden = post.authorId in hidden,
                onDelete = { act { Groups.deletePost(id, Groups.INTENTIONS, post.id) } },
                onReport = { reporting = "intention" to post },
                onHide = { hide(post.authorId, it) },
            )
        }

        item(key = "members") {
            Column {
                PlanHeading(t["screen.group.members"])
                GroupNote(t["screen.group.members_count"].replace("{n}", members.count { it.coming == Coming.GOING }.toString()), Modifier.padding(top = 4.dp))
            }
        }
        items(members, key = { "m-${it.uid}" }) { member ->
            MemberRow(
                member, isMe = member.uid == me, leader = leader, hidden = member.uid in hidden,
                onRole = { r -> act { Groups.setRole(id, member.uid, r) } },
                onRemove = { removing = member },
                onHide = { hide(member.uid, it) },
            )
        }

        if (leader) item(key = "invite") { InviteCard(doc, onShare = { sharer.text(t.inviteMessage(doc)) }, onNewCode = { act { Groups.newCode(doc) } }) }

        if (leader) item(key = "listing") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanHeading(t["screen.group.listing_title"])
                PlanRow(t["screen.group.listing_row"], listing?.let { t["screen.group.status.${it.status}"] } ?: t["screen.group.listing_none"], onClick = onListing)
            }
        }

        item(key = "end") {
            Column(Modifier.padding(top = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!leader) {
                    OutlinedButton(
                        onClick = {
                            act {
                                val copy = repository.importPilgrimage(doc.plan, language)
                                if (copy != null) onOpenPlan(copy.id)
                            }
                        },
                        border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    ) { Text(t["screen.group.copy_plan"], color = ArticleGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                }
                PlanRow(t["screen.group.account_title"], t["screen.group.account_row"], onClick = onAccount)
                notice?.let { GroupNote(it) }
                failure?.let { FailureText(t, it) }
                GroupButton(t[if (leader) "screen.group.delete_group" else "screen.group.leave"], color = GroupRed) { leaving = true }
            }
        }
    }

    if (editingMeeting && doc != null) {
        var point by remember { mutableStateOf(doc.meetingPoint) }
        var time by remember { mutableStateOf(doc.meetingTime) }
        AlertDialog(
            onDismissRequest = { editingMeeting = false },
            title = { Text(t["screen.group.meeting_edit"]) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlanField(time, t["screen.group.meeting_time"], 60) { time = it }
                    PlanField(point, t["screen.group.meeting_place"], 300, lines = 3) { point = it }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingMeeting = false; act { Groups.setMeeting(id, point, time) } }) {
                    Text(t["screen.group.save"], color = ArticleGold, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { editingMeeting = false }) { Text(t["screen.profile.cancel"]) } },
        )
    }

    reporting?.let { (kind, post) ->
        ReportDialog(
            onSend = { reason ->
                reporting = null
                act(t["screen.group.report_sent"]) { Listings.report(kind, post.id, id, post.text, reason) }
            },
            onDismiss = { reporting = null },
        )
    }

    removing?.let { member ->
        ConfirmDialog(
            title = t["screen.group.remove"],
            text = t["screen.group.remove_confirm"].replace("{name}", member.name),
            confirm = t["screen.group.remove"],
            onConfirm = { removing = null; act { Groups.remove(id, member.uid) } },
            onDismiss = { removing = null },
        )
    }

    if (leaving && doc != null) {
        ConfirmDialog(
            title = t[if (leader) "screen.group.delete_group" else "screen.group.leave"],
            text = t[if (leader) "screen.group.delete_group_confirm" else "screen.group.leave_confirm"],
            confirm = t[if (leader) "screen.intentions.delete" else "screen.group.leave"],
            onConfirm = {
                leaving = false
                act {
                    if (leader) {
                        Groups.delete(doc)
                        // The leader's own plan stays, no longer linked to a group.
                        repository.listPilgrimages().filter { it.groupId == doc.id }.forEach { repository.savePilgrimage(it.copy(groupId = null)) }
                    } else {
                        Groups.leave(doc.id)
                    }
                    onGone()
                }
            },
            onDismiss = { leaving = false },
        )
    }
}

internal fun ScreenText.inviteMessage(doc: GroupDoc): String =
    get("screen.group.invite_message").replace("{name}", doc.name)
        .replace("{link}", JoinLinks.url(doc.joinCode)).replace("{code}", doc.joinCode)

internal fun ScreenText.postTime(ms: Long): String {
    val at = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${date(at.date)} · ${at.hour.toString().padStart(2, '0')}:${at.minute.toString().padStart(2, '0')}"
}

@Composable
internal fun groupChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = ArticleGold,
    selectedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
    labelColor = ArticleCream,
)

@Composable
private fun PostComposer(hint: String, onPost: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Column(Modifier.padding(top = 6.dp, bottom = 6.dp), horizontalAlignment = Alignment.End) {
        PlanField(text, hint, Groups.MAX_POST, lines = 4) { text = it }
        TextButton(onClick = { onPost(text.trim()); text = "" }, enabled = text.isNotBlank()) {
            Text(LocalScreenText.current["screen.group.post"], color = if (text.isNotBlank()) ArticleGold else ArticleMuted, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PostCard(
    post: PostDoc,
    me: String?,
    leader: Boolean,
    hidden: Boolean,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onHide: (Boolean) -> Unit,
) {
    val t = LocalScreenText.current
    var menu by remember { mutableStateOf(false) }
    val mine = post.authorId == me
    GroupSurface(Modifier.padding(bottom = 8.dp)) {
        Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp)) {
            Column(Modifier.weight(1f)) {
                Text("${post.authorName} · ${t.postTime(post.createdAt)}", color = ArticleMuted, fontSize = 12.sp, lineHeight = 16.sp)
                if (hidden) Text(t["screen.group.hidden"], color = ArticleMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                else SelectionContainer { Text(post.text, color = ArticleCream, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 4.dp)) }
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, t["screen.group.more"], tint = ArticleMuted) }
                DropdownMenu(menu, onDismissRequest = { menu = false }) {
                    if (mine || leader) DropdownMenuItem(text = { Text(t["screen.intentions.delete"]) }, onClick = { menu = false; onDelete() })
                    if (!mine) {
                        DropdownMenuItem(text = { Text(t["screen.group.report"]) }, onClick = { menu = false; onReport() })
                        DropdownMenuItem(
                            text = { Text(t[if (hidden) "screen.group.unhide" else "screen.group.hide"]) },
                            onClick = { menu = false; onHide(!hidden) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberRow(
    member: MemberDoc,
    isMe: Boolean,
    leader: Boolean,
    hidden: Boolean,
    onRole: (String) -> Unit,
    onRemove: () -> Unit,
    onHide: (Boolean) -> Unit,
) {
    val t = LocalScreenText.current
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                member.name + if (isMe) " (${t["screen.group.you"]})" else "",
                color = ArticleCream, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium,
            )
            Text(
                "${t["screen.group.role.${member.role}"]} · ${t["screen.group.coming.${member.coming}"]}",
                color = if (member.coming == Coming.GOING) ArticleGold else ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp,
            )
        }
        if (!isMe && member.role != GroupRole.LEADER) Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, t["screen.group.more"], tint = ArticleMuted) }
            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                if (leader) {
                    val next = if (member.role == GroupRole.HELPER) GroupRole.PILGRIM else GroupRole.HELPER
                    DropdownMenuItem(
                        text = { Text(t[if (next == GroupRole.HELPER) "screen.group.make_helper" else "screen.group.make_pilgrim"]) },
                        onClick = { menu = false; onRole(next) },
                    )
                    DropdownMenuItem(text = { Text(t["screen.group.remove"]) }, onClick = { menu = false; onRemove() })
                }
                DropdownMenuItem(
                    text = { Text(t[if (hidden) "screen.group.unhide" else "screen.group.hide"]) },
                    onClick = { menu = false; onHide(!hidden) },
                )
            }
        }
    }
}

@Composable
private fun InviteCard(doc: GroupDoc, onShare: () -> Unit, onNewCode: () -> Unit) {
    val t = LocalScreenText.current
    val qr = rememberQrCodePainter(JoinLinks.url(doc.joinCode))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PlanHeading(t["screen.group.invite"])
        GroupNote(t["screen.group.invite_desc"])
        GroupSurface {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Dark squares on white whatever the theme, so every camera can read it.
                Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp)) {
                    Image(qr, t["screen.group.qr"], Modifier.size(200.dp))
                }
                CodeWithCopy(doc.joinCode)
                ActionButton(Res.drawable.ic_share, t["screen.group.invite_share"], Modifier.fillMaxWidth(), onShare)
                TextButton(onClick = onNewCode) { Text(t["screen.group.invite_new"], color = ArticleMuted, fontSize = 14.sp) }
            }
        }
    }
}

/** The leader's invitation code where it is easy to find: copy it, or send the whole invitation. */
@Composable
private fun InviteStrip(code: String, onShare: () -> Unit) {
    val t = LocalScreenText.current
    GroupSurface(Modifier.padding(top = 14.dp)) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp)) {
            Text(t["screen.group.join_code"], color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { CodeWithCopy(code, centered = false) }
                IconButton(onClick = onShare) { Image(themedPainter(Res.drawable.ic_share), t["screen.group.invite_share"], modifier = Modifier.size(24.dp)) }
            }
        }
    }
}

/** The code in large letters with a copy button; says so for a moment once copied. */
@Suppress("DEPRECATION")
@Composable
private fun CodeWithCopy(code: String, centered: Boolean = true) {
    val t = LocalScreenText.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(2500); copied = false } }
    Column(horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SelectionContainer {
                Text(code, color = ArticleGold, fontFamily = FontFamily.Monospace, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 3.sp)
            }
            IconButton(onClick = { clipboard.setText(AnnotatedString(code)); copied = true }) {
                Image(themedPainter(Res.drawable.ic_copy), t["screen.group.copy_code"], modifier = Modifier.size(24.dp))
            }
        }
        if (copied) Text(t["screen.group.copied"], color = ArticleCream, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
internal fun ReportDialog(onSend: (String) -> Unit, onDismiss: () -> Unit) {
    val t = LocalScreenText.current
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t["screen.group.report_title"]) },
        text = { PlanField(reason, t["screen.group.report_reason"], 500, lines = 4) { reason = it } },
        confirmButton = { TextButton(onClick = { onSend(reason) }) { Text(t["screen.group.send"], color = ArticleGold, fontWeight = FontWeight.SemiBold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t["screen.profile.cancel"]) } },
    )
}

/** Shown while a group is being made from a plan; replaces itself with the group. */
@Composable
fun CreateGroupScreen(planId: String, repository: CathopediaRepository, onCreated: (String) -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    var failure by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableStateOf(0) }
    LaunchedEffect(attempt) {
        failure = null
        runCatching {
            val plan = repository.pilgrimage(planId) ?: error("No plan")
            plan.groupId?.let { existing -> if (Groups.get(existing) != null) return@runCatching existing }
            val name = PilgrimAccount.profile()?.name.orEmpty()
            val doc = Groups.create(plan, name)
            repository.savePilgrimage(plan.copy(groupId = doc.id))
            doc.id
        }.onSuccess(onCreated).onFailure { failure = it.message ?: "" }
    }
    ArticleScaffold(title = t["screen.group.make_group"], subtitle = t["screen.group.title"], backDescription = LocalStrings.current.back, onBack = onBack) {
        item(key = "state") {
            Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val reason = failure
                if (reason == null) Waiting() else {
                    FailureText(t, reason)
                    GroupButton(t["screen.group.try_again"]) { attempt++ }
                }
            }
        }
    }
}

/** Joins with a code typed or opened from an invitation link. */
@Composable
fun JoinGroupScreen(code: String?, onJoined: (String) -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val readClipboard = com.ynotlabs.cathopedia.groups.rememberClipboardReader()
    val scope = rememberCoroutineScope()
    var typed by remember { mutableStateOf(code.orEmpty()) }
    var invite by remember { mutableStateOf<com.ynotlabs.cathopedia.groups.InviteDoc?>(null) }
    var notFound by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }

    fun find() {
        val clean = JoinLinks.codeOf(typed) ?: run { notFound = true; return }
        busy = true; notFound = false; failure = null
        scope.launch {
            runCatching { Groups.invite(clean) }
                .onSuccess { invite = it; notFound = it == null }
                .onFailure { failure = it.message ?: "" }
            busy = false
        }
    }
    LaunchedEffect(code) { if (!code.isNullOrBlank()) find() }

    ArticleScaffold(
        title = t["screen.group.join"],
        subtitle = t["screen.group.title"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        listState = rememberKeyboardClosingListState(),
    ) {
        item(key = "code") {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GroupNote(t["screen.group.join_hint"])
                PlanField(typed, t["screen.group.join_code"], 60, plain = true) { typed = it; invite = null; notFound = false }
                val found = invite
                if (found == null) {
                    // Takes a code, a link or the whole invitation message as it was sent.
                    ActionButton(Res.drawable.ic_paste, t["screen.group.paste_code"], Modifier.fillMaxWidth()) {
                        val pasted = readClipboard().orEmpty()
                        if (pasted.isNotBlank()) {
                            typed = JoinLinks.codeOf(pasted) ?: pasted.trim().take(60)
                            invite = null
                            find()
                        }
                    }
                    GroupButton(t["screen.group.join_find"], enabled = typed.isNotBlank() && !busy) { find() }
                } else {
                    GroupSurface {
                        Text(
                            t["screen.group.join_confirm"].replace("{name}", found.groupName),
                            color = ArticleCream, fontSize = 17.sp, lineHeight = 24.sp, fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    GroupButton(t["screen.group.join_button"], enabled = !busy) {
                        busy = true
                        scope.launch {
                            runCatching {
                                val name = PilgrimAccount.profile()?.name.orEmpty()
                                val joined = JoinLinks.codeOf(typed)?.let { Groups.join(it, name) }
                                if (joined == null) notFound = true else onJoined(joined.id)
                            }.onFailure { failure = it.message ?: "" }
                            busy = false
                        }
                    }
                }
                if (busy) Waiting()
                if (notFound) GroupNote(t["screen.group.join_not_found"])
                failure?.let { FailureText(t, it) }
            }
        }
    }
}

/** The groups the reader belongs to, for the Pilgrimages page. Empty when signed out. */
@Composable
internal fun rememberMyGroups(): List<GroupDoc> {
    val user by PilgrimAccount.changes.collectAsState(PilgrimAccount.user)
    var groups by remember { mutableStateOf<List<GroupDoc>>(emptyList()) }
    LaunchedEffect(user?.uid) { groups = if (user == null) emptyList() else runCatching { Groups.mine() }.getOrDefault(emptyList()) }
    return groups
}

internal fun GroupDoc.planOrNull(): Pilgrimage? = PilgrimagePlans.fromShared(plan, id)

internal val ListingDoc.isLive get() = status == ListingStatus.APPROVED
