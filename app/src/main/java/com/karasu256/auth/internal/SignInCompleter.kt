package com.karasu256.auth.internal

import com.karasu256.auth.model.SignInResult
import com.karasu256.utils.logging.Log
import com.karasu256.utils.setCookies
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import okhttp3.ResponseBody
import retrofit2.Response

@Singleton
internal class SignInCompleter
@Inject
constructor(
    private val service: AuthService,
    private val exchanger: SessionTokenExchanger,
) {
    suspend fun finish(response: Response<ResponseBody>, rejectKnown: Boolean): SignInResult {
        val cookie =
            SessionCookie.from(response)
                ?: run {
                    Log.e(
                        "AuthRepository",
                        "The sign-in response set no session cookie: ${response.code()} " +
                            "set-cookie names=${response.headers().values("Set-Cookie").map { it.substringBefore('=') }} " +
                            "parsed names=${response.setCookies().map { it.name }}",
                    )
                    return SignInResult.Failed
                }
        return exchange(cookie, rejectKnown)
    }

    suspend fun exchange(cookie: SessionCookie, rejectKnown: Boolean): SignInResult =
        try {
            exchanger.exchange(cookie, rejectKnown)?.let { SignInResult.Success }
                ?: run {
                    Log.e("AuthRepository", "The session could not be exchanged for a custom token")
                    SignInResult.Failed
                }
        } catch (e: AccountAlreadySignedInException) {
            revoke(e.cookie)
            SignInResult.AccountAlreadySignedIn
        }

    suspend fun revoke(cookie: SessionCookie) {
        try {
            service.signOut(cookie.toHeader()).also {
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
