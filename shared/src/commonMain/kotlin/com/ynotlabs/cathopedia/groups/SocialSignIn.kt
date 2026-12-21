package com.ynotlabs.cathopedia.groups

import androidx.compose.runtime.Composable

/** What a native sign-in sheet hands back. Cancelling stays silent; a failure is shown. */
sealed interface SignInResult {
    /** [rawNonce] is set for Apple, [accessToken] sometimes for Google. [name] is what the provider offered, if anything. */
    data class Google(val idToken: String, val accessToken: String?, val name: String?) : SignInResult
    data class Apple(val idToken: String, val rawNonce: String, val name: String?) : SignInResult
    data object Cancelled : SignInResult
    data class Failed(val reason: String) : SignInResult
}

/** The phone's own Google and Apple sign-in sheets. Apple is offered on iPhone only. */
expect class SocialSignIn {
    val appleAvailable: Boolean
    suspend fun google(): SignInResult
    suspend fun apple(): SignInResult

    /** Apple asks apps to revoke the Sign in with Apple token when the account is deleted. Needs a fresh [apple] sign-in first. */
    suspend fun revokeApple(): Boolean
}

@Composable
expect fun rememberSocialSignIn(): SocialSignIn
