package com.ynotlabs.cathopedia.groups

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Swift installs the native sheets here at launch (iOSApp.swift). Each callback gets exactly one shape:
 * a token on success, nothing at all when cancelled, or only a reason when it failed.
 */
object IosSignIn {
    /** (idToken, accessToken, name, failure) */
    var google: ((onResult: (String?, String?, String?, String?) -> Unit) -> Unit)? = null
    /** (idToken, rawNonce, name, failure) */
    var apple: ((onResult: (String?, String?, String?, String?) -> Unit) -> Unit)? = null
    /** Revokes the token of the latest Apple sign-in and says whether that worked. */
    var revokeApple: ((onResult: (Boolean) -> Unit) -> Unit)? = null
}

actual class SocialSignIn {
    actual val appleAvailable: Boolean get() = IosSignIn.apple != null

    actual suspend fun google(): SignInResult = suspendCancellableCoroutine { cont ->
        val sheet = IosSignIn.google
        if (sheet == null) cont.resume(SignInResult.Failed("Google sign-in is not set up in this build"))
        else sheet { token, access, name, failure ->
            if (cont.isActive) cont.resume(
                when {
                    token != null -> SignInResult.Google(token, access, name)
                    failure != null -> SignInResult.Failed(failure)
                    else -> SignInResult.Cancelled
                },
            )
        }
    }

    actual suspend fun apple(): SignInResult = suspendCancellableCoroutine { cont ->
        val sheet = IosSignIn.apple
        if (sheet == null) cont.resume(SignInResult.Failed("Sign in with Apple is not set up in this build"))
        else sheet { token, nonce, name, failure ->
            if (cont.isActive) cont.resume(
                when {
                    token != null && nonce != null -> SignInResult.Apple(token, nonce, name)
                    failure != null -> SignInResult.Failed(failure)
                    else -> SignInResult.Cancelled
                },
            )
        }
    }

    actual suspend fun revokeApple(): Boolean = suspendCancellableCoroutine { cont ->
        val revoke = IosSignIn.revokeApple
        if (revoke == null) cont.resume(false) else revoke { ok -> if (cont.isActive) cont.resume(ok) }
    }
}

@Composable
actual fun rememberSocialSignIn(): SocialSignIn = remember { SocialSignIn() }
