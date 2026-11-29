package com.karasu256.karasulab.data

import com.karasu256.karasulab.logging.Log
import com.karasu256.karasulab.errors.AccountAlreadySignedInException
import com.karasu256.karasulab.data.auth.OAuthRedirect
import com.karasu256.karasulab.data.auth.ActiveSessionCookie
import com.karasu256.karasulab.data.auth.NativeOAuthCallbackUri
import com.karasu256.karasulab.data.auth.NativeOAuthStateStore
import com.karasu256.karasulab.data.auth.SessionTokenExchanger
import com.karasu256.karasulab.data.local.SessionStore
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.api.client.EmailChallengeRequest
import com.karasu256.karasulab.api.client.ErrorBody
import com.karasu256.karasulab.api.client.IdTokenPayload
import com.karasu256.karasulab.api.client.OAuthLinkRequest
import com.karasu256.karasulab.api.client.OAuthLinkResponse
import com.karasu256.karasulab.api.client.OneTimeTokenRequest
import com.karasu256.karasulab.api.client.PasskeyVerifyRequest
import com.karasu256.karasulab.api.client.RateLimitBody
import com.karasu256.karasulab.api.client.SignInLookupResponse
import com.karasu256.karasulab.api.client.SocialSignInRequest
import com.karasu256.karasulab.api.client.VerifyOtpRequest
import com.karasu256.karasulab.data.remote.SessionCookie
import com.karasu256.karasulab.errors.bodyString
import com.karasu256.karasulab.data.remote.cookieHeader
import com.karasu256.karasulab.data.remote.setCookies
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class AuthRepository @Inject constructor(
    private val authClient: AuthClient,
    private val store: SessionStore,
    private val exchanger: SessionTokenExchanger,
    private val sessionCookie: ActiveSessionCookie,
    private val oauthStateStore: NativeOAuthStateStore,
    private val json: Json,
    private val oauthRedirect: OAuthRedirect,
) {
    private val _oauthCompletions = MutableSharedFlow<NativeOAuthCompletion>(extraBufferCapacity = 1)
    val oauthCompletions: SharedFlow<NativeOAuthCompletion> = _oauthCompletions

    private val _oauthSignInInProgress = MutableStateFlow(false)
    val oauthSignInInProgress: StateFlow<Boolean> = _oauthSignInInProgress.asStateFlow()

    val isSignedIn: Flow<Boolean> = store.token.map { it != null }.distinctUntilChanged()

    suspend fun lookup(email: String): LookupOutcome {
        val response = authClient.lookupSignIn(email)
        return when {
            response.code() == 404 -> {
                response.errorBody()?.close()
                LookupOutcome.NotFound
            }

            response.code() == 429 -> {
                val seconds = response.errorBody()?.use { body ->
                    runCatching { json.decodeFromString<RateLimitBody>(body.string()).retryAfterSeconds }
                        .onFailure { Log.e("AuthRepository", "Unreadable rate limit body", it) }
                        .getOrNull()
                } ?: response.headers()["Retry-After"]?.toIntOrNull()?.takeIf { it > 0 } ?: 60
                LookupOutcome.RateLimited(
                    minutes = maxOf(1, (seconds + 59) / 60),
                    exact = seconds % 60 == 0
                )
            }

            !response.isSuccessful -> {
                response.errorBody()?.close()
                throw HttpException(response)
            }

            else -> {
                val parsed = json.decodeFromString<SignInLookupResponse>(response.bodyString())
                LookupOutcome.Found(SignInLookup(parsed.sso, parsed.hasPassword, parsed.hasPasskey))
            }
        }
    }

    suspend fun signInWithGoogle(idToken: String, rejectKnown: Boolean = false): SignInResult =
        signIn("Google", rejectKnown) {
            authClient.signInSocial(
                SocialSignInRequest(
                    provider = "google",
                    idToken = IdTokenPayload(idToken)
                )
            )
        }

    suspend fun completeSocialSignIn(
        token: String,
        state: String,
        rejectKnown: Boolean
    ): SignInResult = try {
        val cookie = oauthRedirect.exchangeToken(token, state)
        if (cookie == null) {
            Log.e("AuthRepository", "The one-time token response set no session cookie")
            SignInResult.Failed
        } else {
            exchangeSession(cookie, rejectKnown)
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

    suspend fun startOAuthSignIn(providerId: String, rejectKnown: Boolean = false): String {
        val state = NativeOAuthCallbackUri.newState()
        val callbackURL = NativeOAuthCallbackUri.callback(providerId, state)
        val response = authClient.startOAuthSignIn(
            OAuthLinkRequest(provider = providerId, callbackURL = callbackURL),
        )
        val body = response.body()?.string()
        val errorBody = response.errorBody()?.string()
        if (!response.isSuccessful) {
            Log.e("AuthRepository", "OAuth sign-in initiation failed for $providerId: ${errorBody ?: "HTTP ${response.code()}"}")
            throw HttpException(response)
        }

        val url = body?.let { json.decodeFromString<OAuthLinkResponse>(it).url }
            ?: throw IOException("OAuth sign-in initiation returned no authorization URL")
        if (!url.startsWith("https://")) throw IOException("OAuth sign-in initiation returned an invalid authorization URL")

        oauthStateStore.save(state, providerId, rejectKnown, isLinking = false)
        return url
    }

    suspend fun startOAuthLink(providerId: String): String {
        val state = NativeOAuthCallbackUri.newState()
        val callbackURL = NativeOAuthCallbackUri.callback(providerId, state)
        val response = authClient.startOAuthLink(
            sessionCookie.header(),
            OAuthLinkRequest(provider = providerId, callbackURL = callbackURL),
        )
        val body = response.body()?.string()
        val errorBody = response.errorBody()?.string()
        if (!response.isSuccessful) {
            Log.e("AuthRepository", "OAuth link initiation failed for $providerId: ${errorBody ?: "HTTP ${response.code()}"}")
            throw HttpException(response)
        }

        val url = body?.let { json.decodeFromString<OAuthLinkResponse>(it).url }
            ?: throw IOException("OAuth link initiation returned no authorization URL")
        if (!url.startsWith("https://")) throw IOException("OAuth link initiation returned an invalid authorization URL")

        oauthStateStore.save(state, providerId, rejectKnown = false, isLinking = true)
        return url
    }

    suspend fun completeOAuthCallback(rawUri: String): SignInResult {
        val callback = NativeOAuthCallbackUri.parse(rawUri) ?: return SignInResult.Failed
        val pending = oauthStateStore.consume(callback.state, callback.providerId) ?: return SignInResult.Failed
        if (!pending.isLinking) _oauthSignInInProgress.value = true
        try {
            val result = when {
                callback.error != null -> {
                    Log.e("AuthRepository", "Native OAuth failed for ${callback.providerId}: ${callback.error}")
                    SignInResult.Failed
                }
                pending.isLinking -> {
                    if (callback.token == null && callback.linked == callback.providerId) SignInResult.Success else SignInResult.Failed
                }
                callback.token == null -> SignInResult.Failed
                else -> completeNativeSignIn(callback.state, callback.token, pending.rejectKnown)
            }
            _oauthCompletions.emit(NativeOAuthCompletion(callback.providerId, result, pending.isLinking))
            return result
        } finally {
            if (!pending.isLinking) _oauthSignInInProgress.value = false
        }
    }

    private suspend fun completeNativeSignIn(state: String, token: String, rejectKnown: Boolean): SignInResult {
        return try {
            val response = authClient.verifyOneTimeToken(state, OneTimeTokenRequest(token))
            response.body()?.close()
            response.errorBody()?.close()
            if (!response.isSuccessful) {
                Log.e("AuthRepository", "Native OAuth token verification failed with ${response.code()}")
                return SignInResult.Failed
            }
            val cookie = SessionCookie.from(response) ?: run {
                Log.e("AuthRepository", "Native OAuth token verification returned no session cookie")
                return SignInResult.Failed
            }
            exchanger.exchange(cookie, rejectKnown)?.let { SignInResult.Success } ?: SignInResult.Failed
        } catch (e: AccountAlreadySignedInException) {
            revoke(e.cookie)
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

    suspend fun requestPasskeyChallenge(): PasskeyChallenge {
        val response = authClient.generatePasskeyAuthenticateOptions()
        if (!response.isSuccessful) throw HttpException(response)
        val options = response.bodyString()
        return PasskeyChallenge(optionsJson = options, cookieHeader = response.cookieHeader())
    }

    suspend fun signInWithPasskey(
        challenge: PasskeyChallenge,
        responseJson: String,
        expectedEmail: String? = null,
        rejectKnown: Boolean = false,
    ): SignInResult {
        val result = signIn("Passkey", rejectKnown) {
            authClient.verifyPasskeyAuthentication(
                cookie = challenge.cookieHeader,
                body = PasskeyVerifyRequest(json.parseToJsonElement(responseJson)),
            )
        }
        if (result != SignInResult.Success || expectedEmail == null) return result
        val account = store.currentAccount() ?: run {
            Log.e("AuthRepository", "No active account after the passkey sign-in")
            return SignInResult.Failed
        }
        if (account.email.equals(expectedEmail.trim(), ignoreCase = true)) return result
        revoke(
            SessionCookie(
                account.sessionCookieName,
                account.sessionCookieValue,
                account.sessionExpiresAtMs
            )
        )
        store.removeAccount(account.id)
        return SignInResult.PasskeyMismatch
    }

    suspend fun startEmailChallenge(email: String): ChallengeOutcome = try {
        val response = authClient.startEmailChallenge(EmailChallengeRequest(email))
        when {
            response.code() == 429 -> {
                response.errorBody()?.close()
                ChallengeOutcome.RateLimited
            }

            !response.isSuccessful -> {
                response.errorBody()?.close()
                ChallengeOutcome.Failed
            }

            else -> {
                response.body()?.close()
                ChallengeOutcome.Started(EmailChallenge(response.cookieHeader()))
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("AuthRepository", "Could not start the email challenge: $e", e)
        ChallengeOutcome.Failed
    }

    suspend fun verifyEmailOtp(
        challenge: EmailChallenge,
        otp: String,
        rejectKnown: Boolean = false
    ): SignInResult {
        val response = try {
            authClient.verifyEmailOtp(challenge.cookieHeader, VerifyOtpRequest(otp.trim().uppercase()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("AuthRepository", "Could not verify the email code: $e", e)
            return SignInResult.NetworkError
        }
        if (!response.isSuccessful) {
            val code = response.errorBody()?.use { body ->
                runCatching { json.decodeFromString<ErrorBody>(body.string()).code }
                    .onFailure { Log.e("AuthRepository", "Unreadable email code error body", it) }
                    .getOrNull()
            }
            return when (response.code()) {
                400, 401, 429 -> if (code == "INVALID_OTP") SignInResult.InvalidCode else SignInResult.ExpiredCode
                else -> SignInResult.Failed
            }
        }
        response.body()?.close()
        return finish(response, rejectKnown)
    }

    private suspend fun signIn(
        method: String,
        rejectKnown: Boolean,
        request: suspend () -> Response<ResponseBody>
    ): SignInResult = try {
        val response = request()
        response.body()?.close()
        response.errorBody()?.close()
        when {
            response.code() in 400..403 -> {
                Log.e("AuthRepository", "$method sign-in was rejected with ${response.code()}")
                SignInResult.InvalidCredentials
            }

            !response.isSuccessful -> {
                Log.e("AuthRepository", "$method sign-in failed with ${response.code()}")
                SignInResult.Failed
            }

            else -> finish(response, rejectKnown)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Log.e("AuthRepository", "$method sign-in failed on the network: $e", e)
        SignInResult.NetworkError
    } catch (e: Exception) {
        Log.e("AuthRepository", "$method sign-in failed: $e", e)
        SignInResult.Failed
    }

    private suspend fun finish(
        response: Response<ResponseBody>,
        rejectKnown: Boolean
    ): SignInResult {
        val cookie = SessionCookie.from(response) ?: run {
            Log.e(
                "AuthRepository",
                "The sign-in response set no session cookie: ${response.code()} " +
                    "set-cookie names=${response.headers().values("Set-Cookie").map { it.substringBefore('=') }} " +
                    "parsed names=${response.setCookies().map { it.name }}"
            )
            return SignInResult.Failed
        }
        return exchangeSession(cookie, rejectKnown)
    }

    private suspend fun exchangeSession(cookie: SessionCookie, rejectKnown: Boolean): SignInResult =
        try {
            exchanger.exchange(cookie, rejectKnown)?.let { SignInResult.Success } ?: run {
                Log.e("AuthRepository", "The session could not be exchanged for a custom token")
                SignInResult.Failed
            }
        } catch (e: AccountAlreadySignedInException) {
            revoke(e.cookie)
            SignInResult.AccountAlreadySignedIn
        }

    private suspend fun revoke(cookie: SessionCookie) {
        try {
            authClient.signOut(cookie.toHeader()).also {
                it.body()?.close()
                it.errorBody()?.close()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("AuthRepository", "Could not revoke the session: $e", e)
        }
    }
}
