package com.karasu256.auth

import com.karasu256.auth.dto.EmailChallengeRequest
import com.karasu256.auth.dto.IdTokenPayload
import com.karasu256.auth.dto.PasskeyVerifyRequest
import com.karasu256.auth.dto.SignInLookupResponse
import com.karasu256.auth.dto.SocialSignInRequest
import com.karasu256.auth.dto.VerifyOtpRequest
import com.karasu256.auth.internal.AuthService
import com.karasu256.auth.internal.SessionCookie
import com.karasu256.auth.internal.SignInCompleter
import com.karasu256.auth.internal.local.SessionStore
import com.karasu256.auth.model.ChallengeOutcome
import com.karasu256.auth.model.EmailChallenge
import com.karasu256.auth.model.LookupOutcome
import com.karasu256.auth.model.PasskeyChallenge
import com.karasu256.auth.model.SignInLookup
import com.karasu256.auth.model.SignInResult
import com.karasu256.utils.cookieHeader
import com.karasu256.utils.http.ApiException
import com.karasu256.utils.http.ErrorBody
import com.karasu256.utils.http.RateLimitBody
import com.karasu256.utils.http.bodyString
import com.karasu256.utils.http.ensureSuccess
import com.karasu256.utils.logging.Log
import java.io.IOException
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

@Singleton
class AuthClient
@Inject
internal constructor(
    private val service: AuthService,
    private val store: SessionStore,
    private val completer: SignInCompleter,
    private val json: Json,
) {
    suspend fun lookup(email: String): LookupOutcome {
        val response = service.lookupSignIn(email)
        return when {
            response.code() == 404 -> {
                response.errorBody()?.close()
                LookupOutcome.NotFound
            }

            response.code() == 429 -> {
                val seconds =
                    response.errorBody()?.use { body ->
                        runCatching {
                            json.decodeFromString<RateLimitBody>(body.string()).retryAfterSeconds
                        }
                            .onFailure { Log.e("AuthRepository", "Unreadable rate limit body", it) }
                            .getOrNull()
                    } ?: response.headers()["Retry-After"]?.toIntOrNull()?.takeIf { it > 0 } ?: 60
                LookupOutcome.RateLimited(
                    minutes = maxOf(1, (seconds + 59) / 60),
                    exact = seconds % 60 == 0,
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
            service.signInSocial(
                SocialSignInRequest(
                    provider = "google",
                    idToken = IdTokenPayload(idToken),
                ),
            )
        }

    suspend fun requestPasskeyChallenge(): PasskeyChallenge {
        val response = service.generatePasskeyAuthenticateOptions()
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
        val result =
            signIn("Passkey", rejectKnown) {
                service.verifyPasskeyAuthentication(
                    cookie = challenge.cookieHeader,
                    body = PasskeyVerifyRequest(json.parseToJsonElement(responseJson)),
                )
            }
        if (result != SignInResult.Success || expectedEmail == null) return result
        val account =
            store.currentAccount()
                ?: run {
                    Log.e("AuthRepository", "No active account after the passkey sign-in")
                    return SignInResult.Failed
                }
        if (account.email.equals(expectedEmail.trim(), ignoreCase = true)) return result
        completer.revoke(
            SessionCookie(
                account.sessionCookieName,
                account.sessionCookieValue,
                account.sessionExpiresAtMs,
            ),
        )
        store.removeAccount(account.id)
        return SignInResult.PasskeyMismatch
    }

    suspend fun verifyPasskeyAssertion(challenge: PasskeyChallenge, responseJson: String) {
        val response =
            service.verifyPasskeyAuthentication(
                cookie = challenge.cookieHeader,
                body = PasskeyVerifyRequest(json.parseToJsonElement(responseJson)),
            )
        val created = SessionCookie.from(response)
        try {
            response.ensureSuccess()
        } catch (e: ApiException) {
            if (e.status == HttpURLConnection.HTTP_CONFLICT) return
            throw e
        }
        val cookie = created ?: throw ApiException(response.code(), null, null)
        service.signOut(cookie.toHeader()).ensureSuccess()
    }

    suspend fun startEmailChallenge(email: String): ChallengeOutcome =
        try {
            val response = service.startEmailChallenge(EmailChallengeRequest(email))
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
        rejectKnown: Boolean = false,
    ): SignInResult {
        val response =
            try {
                service.verifyEmailOtp(
                    challenge.cookieHeader,
                    VerifyOtpRequest(otp.trim().uppercase()),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.e("AuthRepository", "Could not verify the email code: $e", e)
                return SignInResult.NetworkError
            }
        if (!response.isSuccessful) {
            val code =
                response.errorBody()?.use { body ->
                    runCatching { json.decodeFromString<ErrorBody>(body.string()).code }
                        .onFailure {
                            Log.e("AuthRepository", "Unreadable email code error body", it)
                        }
                        .getOrNull()
                }
            return when (response.code()) {
                400,
                401,
                429 ->
                    if (code == "INVALID_OTP") SignInResult.InvalidCode
                    else SignInResult.ExpiredCode
                else -> SignInResult.Failed
            }
        }
        response.body()?.close()
        return completer.finish(response, rejectKnown)
    }

    private suspend fun signIn(
        method: String,
        rejectKnown: Boolean,
        request: suspend () -> Response<ResponseBody>,
    ): SignInResult =
        try {
            val response = request()
            response.body()?.close()
            if (response.isSuccessful) completer.finish(response, rejectKnown)
            else rejection(method, response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("AuthRepository", "$method sign-in failed on the network: $e", e)
            SignInResult.NetworkError
        }

    private fun rejection(method: String, response: Response<ResponseBody>): SignInResult {
        val status = response.code()
        val body =
            response.errorBody()?.use { raw ->
                runCatching { json.decodeFromString<ErrorBody>(raw.string()) }
                    .onFailure { Log.e("AuthRepository", "Unreadable $method error body", it) }
                    .getOrNull()
            }
        val detail = body?.reason ?: body?.message ?: body?.error
        Log.e("AuthRepository", "$method sign-in was refused with $status $detail")
        return when (status) {
            429 -> SignInResult.RateLimited
            in 500..599 -> SignInResult.ServerError
            in 400..403 -> SignInResult.Rejected(status, detail)
            else -> SignInResult.Failed
        }
    }
}
