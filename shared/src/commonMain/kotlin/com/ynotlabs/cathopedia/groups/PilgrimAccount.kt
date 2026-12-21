package com.ynotlabs.cathopedia.groups

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.GoogleAuthProvider
import dev.gitlive.firebase.auth.OAuthProvider
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow

/**
 * The account used only for pilgrimage groups and public pilgrimages. Everything else in the app works without one.
 * Signing in is with Google or Apple, so the app never sees or stores a password.
 */
object PilgrimAccount {
    val user: FirebaseUser? get() = runCatching { Firebase.auth.currentUser }.getOrNull()
    val uid: String? get() = user?.uid
    val signedIn: Boolean get() = uid != null
    val changes: Flow<FirebaseUser?> get() = Firebase.auth.authStateChanged

    private fun users() = Firebase.firestore.collection("users")

    /** "apple.com" or "google.com": how this account signs in. */
    val provider: String?
        get() = runCatching { user?.providerData?.map { it.providerId }?.firstOrNull { it == APPLE || it == GOOGLE } }.getOrNull()

    const val APPLE = "apple.com"
    const val GOOGLE = "google.com"

    private fun credentialOf(result: SignInResult) = when (result) {
        is SignInResult.Google -> GoogleAuthProvider.credential(result.idToken, result.accessToken)
        is SignInResult.Apple -> OAuthProvider.credential(providerId = APPLE, idToken = result.idToken, rawNonce = result.rawNonce)
        else -> null
    }

    /** Signs in with what the native sheet returned. Returns the name the provider offered, if any. */
    suspend fun signIn(result: SignInResult): String? {
        val credential = credentialOf(result) ?: return null
        Firebase.auth.signInWithCredential(credential)
        return (result as? SignInResult.Google)?.name ?: (result as? SignInResult.Apple)?.name ?: user?.displayName
    }

    /** Confirms it is still the same person, as Firebase asks before deleting an account. */
    suspend fun reauthenticate(result: SignInResult): Boolean {
        val credential = credentialOf(result) ?: return false
        val current = user ?: return false
        current.reauthenticate(credential)
        return true
    }

    /** The name and consent saved for this account, or null when it has not agreed yet. */
    suspend fun profile(): UserDoc? {
        val id = uid ?: return null
        val doc = users().document(id).get()
        return if (doc.exists) doc.data(UserDoc.serializer()) else null
    }

    /** Records the name shown to the group and the moment the person agreed to share it. */
    suspend fun agree(name: String) {
        val id = uid ?: return
        users().document(id).set(UserDoc(name = name.cleanName(), agreedAt = nowMillis()))
    }

    suspend fun rename(name: String) {
        val id = uid ?: return
        users().document(id).update("name" to name.cleanName())
    }

    suspend fun signOut() = Firebase.auth.signOut()

    /**
     * Deletes everything this account put on the server, then the account itself: it leaves every group,
     * deletes the groups it leads (with their listings and invites), and removes its profile.
     * Throws if the server wants a fresh sign-in first; the caller signs in again and retries.
     */
    suspend fun deleteEverything() {
        val id = uid ?: return
        Groups.deleteAllFor(id)
        runCatching { users().document(id).delete() }
        Firebase.auth.currentUser?.delete()
    }

    /** True for the error Firebase gives when deleting needs a recent sign-in. */
    fun needsFreshSignIn(e: Throwable): Boolean =
        e::class.simpleName.orEmpty().contains("RecentLogin") || e.message.orEmpty().contains("recent", ignoreCase = true)
}

internal fun String.cleanName(): String = replace(Regex("\\s+"), " ").trim().take(40)
