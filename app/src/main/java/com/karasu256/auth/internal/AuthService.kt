package com.karasu256.auth.internal

import com.karasu256.auth.dto.EmailChallengeRequest
import com.karasu256.auth.dto.OAuthLinkRequest
import com.karasu256.auth.dto.OneTimeTokenRequest
import com.karasu256.auth.dto.PasskeyVerifyRequest
import com.karasu256.auth.dto.RevokeSessionRequest
import com.karasu256.auth.dto.SessionEntryResponse
import com.karasu256.auth.dto.SessionOverviewResponse
import com.karasu256.auth.dto.SocialSignInRequest
import com.karasu256.auth.dto.VerifyOtpRequest
import kotlinx.serialization.json.JsonObject
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

internal interface AuthService {
    @POST("api/auth/sign-in/social")
    suspend fun signInSocial(@Body body: SocialSignInRequest): Response<ResponseBody>

    @POST("api/auth/one-time-token/verify")
    suspend fun verifyOneTimeToken(
        @Query("state") state: String,
        @Body body: OneTimeTokenRequest,
    ): Response<ResponseBody>

    @POST("api/oauth/link")
    suspend fun startOAuthLink(
        @Header("Cookie") cookie: String,
        @Body body: OAuthLinkRequest,
    ): Response<ResponseBody>

    @POST("api/oauth/sign-in")
    suspend fun startOAuthSignIn(
        @Body body: OAuthLinkRequest,
    ): Response<ResponseBody>

    @GET("api/sign-in/lookup")
    suspend fun lookupSignIn(@Query("email") email: String): Response<ResponseBody>

    @POST("api/auth/sign-in/email-challenge")
    suspend fun startEmailChallenge(@Body body: EmailChallengeRequest): Response<ResponseBody>

    @POST("api/auth/email-challenge/verify-otp")
    suspend fun verifyEmailOtp(
        @Header("Cookie") cookie: String,
        @Body body: VerifyOtpRequest,
    ): Response<ResponseBody>

    @GET("api/auth/passkey/generate-authenticate-options")
    suspend fun generatePasskeyAuthenticateOptions(): Response<ResponseBody>

    @POST("api/auth/passkey/verify-authentication")
    suspend fun verifyPasskeyAuthentication(
        @Header("Cookie") cookie: String,
        @Body body: PasskeyVerifyRequest,
    ): Response<ResponseBody>

    @GET("api/auth/get-session")
    suspend fun getSession(@Header("Cookie") cookie: String): Response<ResponseBody>

    @POST("api/auth/sign-out")
    suspend fun signOut(
        @Header("Cookie") cookie: String,
        @Body body: JsonObject = JsonObject(emptyMap()),
    ): Response<ResponseBody>

    @GET("api/users/me/sessions")
    suspend fun sessionOverviews(@Header("Cookie") cookie: String): List<SessionOverviewResponse>

    @GET("api/auth/list-sessions")
    suspend fun listSessions(@Header("Cookie") cookie: String): List<SessionEntryResponse>

    @POST("api/auth/revoke-session")
    suspend fun revokeSession(
        @Header("Cookie") cookie: String,
        @Body body: RevokeSessionRequest,
    ): Response<ResponseBody>
}
