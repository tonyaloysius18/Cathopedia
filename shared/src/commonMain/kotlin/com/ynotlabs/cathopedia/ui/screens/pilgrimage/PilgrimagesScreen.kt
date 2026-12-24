package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import com.ynotlabs.cathopedia.ui.components.LocalToast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.backup.rememberBackupFilePicker
import com.ynotlabs.cathopedia.data.CathopediaRepository
import com.ynotlabs.cathopedia.groups.Listings
import com.ynotlabs.cathopedia.groups.PilgrimAccount
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.liturgical.LiturgicalCalendar
import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.ui.screens.bible.PlanButton
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.screens.prayers.RefreshReminders
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import com.ynotlabs.cathopedia.ui.theme.themedPainter
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import com.ynotlabs.cathopedia.resources.ic_group_join
import com.ynotlabs.cathopedia.resources.ic_public_pilgrimages
import com.ynotlabs.cathopedia.resources.Res
import org.jetbrains.compose.resources.DrawableResource

/** The pilgrimages the reader is planning. They are kept on the phone and sent nowhere. */
@Composable
fun PilgrimagesScreen(
    repository: CathopediaRepository,
    language: String,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onOpenGroup: (String) -> Unit,
    onJoin: () -> Unit,
    onPublic: () -> Unit,
    onReview: () -> Unit,
    onAccount: () -> Unit,
    onRemindersChanged: RefreshReminders,
    onBack: () -> Unit,
) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val files = rememberBackupFilePicker()
    val today = remember { LiturgicalCalendar.today() }
    var plans by remember { mutableStateOf<List<Pilgrimage>?>(null) }
    var openFailed by remember { mutableStateOf(false) }
    val toast = LocalToast.current
    LaunchedEffect(toast.undoCount) { plans = repository.listPilgrimages() }
    val groups = rememberMyGroups()
    var admin by remember { mutableStateOf(false) }
    LaunchedEffect(groups) { admin = PilgrimAccount.signedIn && Listings.isAdmin() }

    ArticleScaffold(
        title = t["screen.pilgrimage.title"],
        subtitle = t["screen.pilgrimage.subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
    ) {
        item(key = "intro") { ArticleIntroCard(t["screen.pilgrimage.intro"]) }
        item(key = "new") { PlanButton(t["screen.pilgrimage.new"], Modifier.padding(top = 14.dp), onClick = onNew) }
        val all = plans ?: return@ArticleScaffold
        val (past, coming) = all.partition { it.isOver(today) }
        if (all.isEmpty()) {
            item(key = "empty") {
                Text(t["screen.pilgrimage.empty"], color = ArticleMuted, fontSize = 15.sp, modifier = Modifier.padding(top = 18.dp, start = 4.dp))
            }
        }
        if (coming.isNotEmpty()) {
            item(key = "coming") { PlanHeading(t["screen.pilgrimage.upcoming"]) }
            items(coming, key = { it.id }) { PlanCard(it, today) { onOpen(it.id) } }
        }
        if (past.isNotEmpty()) {
            item(key = "past") { PlanHeading(t["screen.pilgrimage.past"]) }
            items(past.asReversed(), key = { it.id }) { PlanCard(it, today) { onOpen(it.id) } }
        }
        item(key = "groups") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanHeading(t["screen.group.groups"])
                GroupNote(t["screen.group.groups_desc"])
            }
        }
        items(groups, key = { "g-${it.id}" }) { group ->
            val plan = remember(group.plan) { group.planOrNull() }
            val role = t["screen.group.role.${group.roleOf(PilgrimAccount.uid)}"]
            if (plan != null) PlanCard(plan, today, title = group.name, badge = role) { onOpenGroup(group.id) }
            else PlanRow(role, group.name, Modifier.padding(top = 10.dp)) { onOpenGroup(group.id) }
        }
        item(key = "group-actions") {
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    GroupTile(Res.drawable.ic_group_join, t["screen.group.join"], Modifier.weight(1f).fillMaxHeight(), onJoin)
                    GroupTile(Res.drawable.ic_public_pilgrimages, t["screen.group.public_title"], Modifier.weight(1f).fillMaxHeight(), onPublic)
                }
                if (admin) GroupOutline(t["screen.group.review_title"], onReview)
                if (PilgrimAccount.signedIn) TextButton(onClick = onAccount) { Text(t["screen.group.account_title"] + " ›", color = ArticleMuted, fontSize = 14.sp) }
            }
        }
        item(key = "open") {
            Column(Modifier.padding(top = 28.dp)) {
                OutlinedButton(
                    onClick = {
                        openFailed = false
                        files.open { text ->
                            scope.launch {
                                val plan = text?.let { repository.importPilgrimage(it, language) }
                                if (plan == null) openFailed = true else {
                                    onRemindersChanged {}
                                    onOpen(plan.id)
                                }
                            }
                        }
                    },
                    border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                ) { Text(t["screen.pilgrimage.open_plan"], color = ArticleGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                Text(
                    t[if (openFailed) "screen.pilgrimage.open_failed" else "screen.pilgrimage.open_hint"],
                    color = if (openFailed) ArticleGold else ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun GroupOutline(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
    ) { Text(label, color = ArticleGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

/** A square-ish button with an icon above its label, two to a row. */
@Composable
private fun GroupTile(icon: DrawableResource, label: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
    ) {
        Column(
            Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            Image(themedPainter(icon), null, modifier = Modifier.size(30.dp))
            Text(label, color = ArticleGold, fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PlanCard(plan: Pilgrimage, today: LocalDate, title: String = plan.name, badge: String? = null, onClick: () -> Unit) {
    val t = LocalScreenText.current
    Surface(
        modifier = Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            PlaceThumbnail(plan.place, Modifier.size(72.dp))
            Column(Modifier.weight(1f)) {
                if (badge != null) Text(badge.uppercase(), color = ArticleGold, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(bottom = 3.dp))
                Text(title, color = ArticleCream, fontFamily = FontFamily.Serif, fontSize = 19.sp, lineHeight = 24.sp)
                Text(t.datesOf(plan), color = ArticleMuted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 3.dp))
                Text(t.statusOf(plan, today), color = ArticleGold, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
}
