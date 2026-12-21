package com.ynotlabs.cathopedia.ui.screens.pilgrimage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ynotlabs.cathopedia.groups.Groups
import com.ynotlabs.cathopedia.groups.PilgrimAccount
import com.ynotlabs.cathopedia.groups.SignInResult
import com.ynotlabs.cathopedia.groups.SocialSignIn
import com.ynotlabs.cathopedia.groups.UserDoc
import com.ynotlabs.cathopedia.groups.rememberSocialSignIn
import com.ynotlabs.cathopedia.i18n.LocalScreenText
import com.ynotlabs.cathopedia.i18n.LocalStrings
import com.ynotlabs.cathopedia.i18n.ScreenText
import com.ynotlabs.cathopedia.ui.screens.common.ArticleCream
import com.ynotlabs.cathopedia.ui.screens.common.ArticleGold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleMuted
import com.ynotlabs.cathopedia.ui.screens.common.ArticleScaffold
import com.ynotlabs.cathopedia.ui.screens.common.ArticleSurface
import com.ynotlabs.cathopedia.ui.theme.CardBorder
import kotlinx.coroutines.launch

internal const val PRIVACY_URL = "https://tonyaloysius18.github.io/Cathopedia/privacy/"

/** Dark enough for white text in both themes. */
internal val GroupRed = Color(0xFFB3261E)

/**
 * The door to pilgrimage groups: what is shared and where it is kept, then Google or Apple sign-in, then the name the
 * group will see and a clear yes. Being in a pilgrimage group reveals religious belief, a special category under
 * GDPR Article 9, so that yes is explicit and recorded. Once someone has said yes, this page just passes them on.
 */
@Composable
fun GroupSignInScreen(language: String, onReady: () -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val sheets = rememberSocialSignIn()
    val user by PilgrimAccount.changes.collectAsState(PilgrimAccount.user)
    var profile by remember { mutableStateOf<UserDoc?>(null) }
    var checked by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(user?.uid) {
        if (user == null) { checked = true; return@LaunchedEffect }
        checked = false
        profile = runCatching { PilgrimAccount.profile() }.getOrNull()
        checked = true
        if ((profile?.agreedAt ?: 0) > 0) onReady()
        else if (name.isBlank()) name = user?.displayName.orEmpty()
    }

    fun signIn(sheet: suspend SocialSignIn.() -> SignInResult) {
        failure = null
        busy = true
        scope.launch {
            when (val result = sheets.sheet()) {
                is SignInResult.Failed -> failure = result.reason
                SignInResult.Cancelled -> Unit
                else -> runCatching { PilgrimAccount.signIn(result) }
                    .onSuccess { offered -> if (name.isBlank()) name = offered.orEmpty() }
                    .onFailure { failure = it.message ?: "" }
            }
            busy = false
        }
    }

    ArticleScaffold(
        title = t["screen.group.title"],
        subtitle = t["screen.group.subtitle"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        listState = rememberKeyboardClosingListState(),
    ) {
        if (!checked) {
            item(key = "wait") { Waiting() }
            return@ArticleScaffold
        }
        item(key = "intro") { com.ynotlabs.cathopedia.ui.screens.common.ArticleIntroCard(t["screen.group.intro"]) }
        item(key = "shared") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanHeading(t["screen.group.what_shared"])
                GroupNote(t["screen.group.shared_list"])
                GroupNote(t["screen.group.faith_note"])
                GroupNote(t["screen.group.where_stored"])
                GroupNote(t["screen.group.adults"])
                GroupNote(t["screen.group.rules"])
                PrivacyLink(language)
            }
        }
        if (user == null) {
            item(key = "sign-in") {
                Column(Modifier.padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GroupButton(t["screen.group.signin_google"], enabled = !busy) { signIn { google() } }
                    if (sheets.appleAvailable) GroupButton(t["screen.group.signin_apple"], enabled = !busy, dark = true) { signIn { apple() } }
                    if (busy) Waiting()
                    failure?.let { FailureText(t, it) }
                }
            }
        } else {
            item(key = "consent") {
                Column(Modifier.padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PlanField(name, t["screen.group.your_name"], 40) { name = it }
                    Row(
                        Modifier.fillMaxWidth().toggleable(agreed, role = Role.Checkbox) { agreed = it }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(agreed, null, colors = CheckboxDefaults.colors(checkedColor = ArticleGold, uncheckedColor = ArticleMuted))
                        Text(t["screen.group.agree"], color = ArticleCream, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                    GroupButton(t["screen.group.continue"], enabled = agreed && name.isNotBlank() && !busy) {
                        busy = true
                        failure = null
                        scope.launch {
                            runCatching { PilgrimAccount.agree(name) }
                                .onSuccess { onReady() }
                                .onFailure { failure = it.message ?: "" }
                            busy = false
                        }
                    }
                    failure?.let { FailureText(t, it) }
                    TextButton(onClick = { scope.launch { PilgrimAccount.signOut() } }) {
                        Text(t["screen.group.sign_out"], color = ArticleMuted, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

/** Who is signed in, the name groups see, signing out, and deleting the account and everything it posted. */
@Composable
fun GroupAccountScreen(language: String, onDeleted: () -> Unit, onBack: () -> Unit) {
    val t = LocalScreenText.current
    val scope = rememberCoroutineScope()
    val sheets = rememberSocialSignIn()
    var profile by remember { mutableStateOf<UserDoc?>(null) }
    var name by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        profile = runCatching { PilgrimAccount.profile() }.getOrNull()
        name = profile?.name.orEmpty()
    }

    /** Signs in again with the same provider (Firebase and Apple both ask for it), then erases everything. */
    fun deleteAll() {
        busy = true
        failure = null
        scope.launch {
            val apple = PilgrimAccount.provider == PilgrimAccount.APPLE
            when (val again = if (apple) sheets.apple() else sheets.google()) {
                SignInResult.Cancelled -> Unit
                is SignInResult.Failed -> failure = again.reason
                else -> runCatching {
                    PilgrimAccount.reauthenticate(again)
                    if (apple) sheets.revokeApple()
                    PilgrimAccount.deleteEverything()
                }.onSuccess { onDeleted() }.onFailure { failure = it.message ?: "" }
            }
            busy = false
        }
    }

    ArticleScaffold(
        title = t["screen.group.account_title"],
        subtitle = t["screen.group.title"],
        backDescription = LocalStrings.current.back,
        onBack = onBack,
        listState = rememberKeyboardClosingListState(),
    ) {
        item(key = "name") {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GroupNote(t["screen.group.signed_in_with"].replace("{provider}", if (PilgrimAccount.provider == PilgrimAccount.APPLE) "Apple" else "Google"))
                PlanField(name, t["screen.group.your_name"], 40, supporting = if (saved) t["screen.group.saved"] else null) { name = it; saved = false }
                GroupButton(t["screen.group.save"], enabled = name.isNotBlank() && name.trim() != profile?.name && !busy) {
                    scope.launch {
                        runCatching {
                            PilgrimAccount.rename(name)
                            Groups.mine().forEach { Groups.rename(it.id, name) }
                            profile = profile?.copy(name = name.trim())
                        }.onSuccess { saved = true }.onFailure { failure = it.message ?: "" }
                    }
                }
            }
        }
        item(key = "privacy") { Column(Modifier.padding(top = 18.dp)) { PrivacyLink(language) } }
        item(key = "out") {
            Column(Modifier.padding(top = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { scope.launch { PilgrimAccount.signOut(); onBack() } },
                    border = BorderStroke(1.dp, ArticleGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                ) { Text(t["screen.group.sign_out"], color = ArticleGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                GroupButton(t["screen.group.delete_account"], enabled = !busy, color = GroupRed) { confirming = true }
                if (busy) Waiting()
                failure?.let { FailureText(t, it) }
            }
        }
    }

    if (confirming) {
        ConfirmDialog(
            title = t["screen.group.delete_account"],
            text = t["screen.group.delete_account_confirm"] + "\n\n" + t["screen.group.delete_signin_again"],
            confirm = t["screen.intentions.delete"],
            onConfirm = { confirming = false; deleteAll() },
            onDismiss = { confirming = false },
        )
    }
}

// ---- Small parts shared by the group pages ----

@Composable
internal fun GroupNote(text: String, modifier: Modifier = Modifier) {
    Text(text, color = ArticleMuted, fontSize = 14.sp, lineHeight = 20.sp, modifier = modifier.padding(horizontal = 4.dp))
}

@Composable
internal fun PrivacyLink(language: String) {
    val uri = LocalUriHandler.current
    TextButton(onClick = { runCatching { uri.openUri(if (language == "fr") PRIVACY_URL + "fr/" else PRIVACY_URL) } }) {
        Text(LocalScreenText.current["screen.group.privacy_link"] + " ›", color = ArticleGold, fontSize = 14.sp)
    }
}

@Composable
internal fun GroupButton(label: String, enabled: Boolean = true, dark: Boolean = false, color: Color = ArticleGold, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        colors = if (dark) ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
        else ButtonDefaults.buttonColors(containerColor = color, contentColor = if (color == ArticleGold) androidx.compose.material3.MaterialTheme.colorScheme.onPrimary else Color.White),
    ) { Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
internal fun Waiting() {
    Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center) {
        CircularProgressIndicator(color = ArticleGold)
    }
}

@Composable
internal fun FailureText(t: ScreenText, reason: String) {
    // The technical reason goes to the log, never on screen: readers only need to know to retry.
    if (reason.isNotBlank()) println("Groups: $reason")
    Text(
        t["screen.group.error"],
        color = ArticleGold, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
internal fun GroupSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ArticleSurface,
        border = BorderStroke(1.dp, CardBorder),
        content = content,
    )
}

@Composable
internal fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = GroupRed, fontWeight = FontWeight.SemiBold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(LocalScreenText.current["screen.profile.cancel"]) } },
    )
}
