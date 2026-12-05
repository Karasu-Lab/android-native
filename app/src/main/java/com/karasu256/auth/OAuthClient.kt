package com.karasu256.auth

import android.net.Uri
import com.karasu256.accounts.data.NativeOAuthCompletion
import com.karasu256.auth.dto.OAuthLinkRequest
import com.karasu256.auth.dto.OAuthLinkResponse
import com.karasu256.auth.dto.OneTimeTokenRequest
import com.karasu256.auth.internal.AccountAlreadySignedInException
import com.karasu256.auth.internal.ActiveSessionCookie
import com.karasu256.auth.internal.AuthService
import com.karasu256.auth.internal.NativeOAuthStateStore
import com.karasu256.auth.internal.OAuthCallback
import com.karasu256.auth.internal.OAuthCallbackHub
import com.karasu256.auth.internal.OAuthRedirect
import com.karasu256.auth.internal.SessionCookie
import com.karasu256.auth.internal.SessionTokenExchanger
import com.karasu256.auth.internal.SignInCompleter
import com.karasu256.auth.model.NativeOAuthCallbackUri
import com.karasu256.auth.model.SignInResult
import com.karasu256.utils.logging.Log
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@Singleton
class OAuthClient
@Inject
internal constructor(
    private val service: AuthService,
    private val exchanger: SessionTokenExchanger,
    private val sessionCookie: ActiveSessionCookie,
    private val oauthStateStore: NativeOAuthStateStore,
    private val json: Json,
    private val oauthRedirect: OAuthRedirect,
    private val completer: SignInCompleter,
    private val callbackHub: OAuthCallbackHub,
) {
    private val _completions = MutableSharedFlow<NativeOAuthCompletion>(extraBufferCapacity = 1)
    val completions: SharedFlow<NativeOAuthCompletion> = _completions

    private val _signInInProgress = MutableStateFlow(false)
    val signInInProgress: StateFlow<Boolean> = _signInInProgress.asStateFlow()

    val redirects: SharedFlow<Uri>
        get() = callbackHub.callbacks

    fun deliverRedirect(uri: Uri) = callbackHub.deliver(uri)

    fun redirectError(uri: Uri): String? = OAuthCallback.error(uri)

    fun redirectToken(uri: Uri): String? = OAuthCallback.token(uri)

    fun redirectState(uri: Uri): String? = OAuthCallback.state(uri)

    fun isNativeCallback(rawUri: String): Boolean = NativeOAuthCallbackUri.parse(rawUri) != null

    suspend fun completeSocialSignIn(
        token: String,
        state: String,
        rejectKnown: Boolean,
    ): SignInResult =
        try {
            val cookie = oauthRedirect.exchangeToken(token, state)
            if (cookie == null) {
                Log.e("AuthRepository", "The one-time token response set no session cookie")
                SignInResult.Failed
            } else {
                completer.exchange(cookie, rejectKnown)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("AuthRepository", "Social sign-in failed on the network: $e", e)
            SignInResult.NetworkError
        } catch (e: Exception) {
            Log.e("AuthRepository", "Social sign-in failed: $e", e)
            SignInResult.Failed
        }

    suspend fun startSignIn(providerId: String, rejectKnown: Boolean = false): String {
        val state = NativeOAuthCallbackUri.newState()
        val callbackURL = NativeOAuthCallbackUri.callback(providerId, state)
        val response =
            service.startOAuthSignIn(
                OAuthLinkRequest(provider = providerId, callbackURL = callbackURL),
            )
        val body = response.body()?.string()
        val errorBody = response.errorBody()?.string()
        if (!response.isSuccessful) {
            Log.e(
                "AuthRepository",
                "OAuth sign-in initiation failed for $providerId: ${errorBody ?: "HTTP ${response.code()}"}",
            )
            throw HttpException(response)
        }

        val url =
            body?.let { json.decodeFromString<OAuthLinkResponse>(it).url }
                ?: throw IOException("OAuth sign-in initiation returned no authorization URL")
        if (!url.startsWith("https://"))
            throw IOException("OAuth sign-in initiation returned an invalid authorization URL")

        oauthStateStore.save(state, providerId, rejectKnown, isLinking = false)
        return url
    }

    suspend fun startLink(providerId: String): String {
        val state = NativeOAuthCallbackUri.newState()
        val callbackURL = NativeOAuthCallbackUri.callback(providerId, state)
        val response =
            service.startOAuthLink(
                sessionCookie.header(),
                OAuthLinkRequest(provider = providerId, callbackURL = callbackURL),
            )
        val body = response.body()?.string()
        val errorBody = response.errorBody()?.string()
        if (!response.isSuccessful) {
            Log.e(
                "AuthRepository",
                "OAuth link initiation failed for $providerId: ${errorBody ?: "HTTP ${response.code()}"}",
            )
            throw HttpException(response)
        }

        val url =
            body?.let { json.decodeFromString<OAuthLinkResponse>(it).url }
                ?: throw IOException("OAuth link initiation returned no authorization URL")
        if (!url.startsWith("https://"))
            throw IOException("OAuth link initiation returned an invalid authorization URL")

        oauthStateStore.save(state, providerId, rejectKnown = false, isLinking = true)
        return url
    }

    suspend fun completeCallback(rawUri: String): SignInResult {
        val callback = NativeOAuthCallbackUri.parse(rawUri) ?: return SignInResult.Failed
        val pending =
            oauthStateStore.consume(callback.state, callback.providerId)
                ?: return SignInResult.Failed
        if (!pending.isLinking) _signInInProgress.value = true
        try {
            val result =
                when {
                    callback.error != null -> {
                        Log.e(
                            "AuthRepository",
                            "Native OAuth failed for ${callback.providerId}: ${callback.error}",
                        )
                        SignInResult.Failed
                    }
                    pending.isLinking -> {
                        if (callback.token == null && callback.linked == callback.providerId)
                            SignInResult.Success
                        else SignInResult.Failed
                    }
                    callback.token == null -> SignInResult.Failed
                    else ->
                        completeNativeSignIn(callback.state, callback.token, pending.rejectKnown)
                }
            _completions.emit(NativeOAuthCompletion(callback.providerId, result, pending.isLinking))
            return result
        } finally {
            if (!pending.isLinking) _signInInProgress.value = false
        }
    }

    private suspend fun completeNativeSignIn(
        state: String,
        token: String,
        rejectKnown: Boolean,
    ): SignInResult {
        return try {
            val response = service.verifyOneTimeToken(state, OneTimeTokenRequest(token))
            response.body()?.close()
            response.errorBody()?.close()
            if (!response.isSuccessful) {
                Log.e(
                    "AuthRepository",
                    "Native OAuth token verification failed with ${response.code()}",
                )
                return SignInResult.Failed
            }
            val cookie =
                SessionCookie.from(response)
                    ?: run {
                        Log.e(
                            "AuthRepository",
                            "Native OAuth token verification returned no session cookie",
                        )
                        return SignInResult.Failed
                    }
            exchanger.exchange(cookie, rejectKnown)?.let { SignInResult.Success }
                ?: SignInResult.Failed
        } catch (e: AccountAlreadySignedInException) {
            completer.revoke(e.cookie)
            SignInResult.AccountAlreadySignedIn
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("AuthRepository", "Native OAuth session exchange failed on the network: $e", e)
            SignInResult.NetworkError
        } catch (e: HttpException) {
            Log.e("AuthRepository", "Native OAuth session exchange failed with ${e.code()}", e)
            SignInResult.Failed
        }
    }
}
