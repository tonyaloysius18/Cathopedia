package com.ynotlabs.cathopedia.groups

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

actual class SocialSignIn(private val context: Context) {
    actual val appleAvailable: Boolean = false

    /** The web client id the google-services plugin writes into the app's resources. */
    private val webClientId: String?
        get() = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            .takeIf { it != 0 }?.let(context::getString)

    actual suspend fun google(): SignInResult {
        val clientId = webClientId ?: return SignInResult.Failed("Google sign-in is not set up in this build")
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        return try {
            val result = CredentialManager.create(context).getCredential(context, request)
            val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
            SignInResult.Google(credential.idToken, null, credential.displayName)
        } catch (e: GetCredentialCancellationException) {
            SignInResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.w("SocialSignIn", "Google sign-in: ${e.type} ${e.message}")
            SignInResult.Failed(e.message ?: e.type)
        } catch (e: Exception) {
            Log.w("SocialSignIn", "Google sign-in", e)
            SignInResult.Failed(e.message ?: e::class.simpleName.orEmpty())
        }
    }

    actual suspend fun apple(): SignInResult = SignInResult.Failed("Sign in with Apple is only on iPhone")

    actual suspend fun revokeApple(): Boolean = true
}

@Composable
actual fun rememberSocialSignIn(): SocialSignIn {
    val context = LocalContext.current
    return remember(context) { SocialSignIn(context) }
}
