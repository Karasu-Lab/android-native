package com.karasu256.accounts.api

import com.karasu256.accounts.data.dto.AuthorizedAppDetailResponse
import com.karasu256.accounts.data.dto.AuthorizedAppSummaryResponse
import com.karasu256.accounts.data.dto.ChangePasswordRequest
import com.karasu256.accounts.data.dto.DeleteConsentRequest
import com.karasu256.accounts.data.dto.DeletePasskeyRequest
import com.karasu256.accounts.data.dto.DeleteUserRequest
import com.karasu256.accounts.data.dto.LinkSocialRequest
import com.karasu256.accounts.data.dto.PasskeyRegisterRequest
import com.karasu256.accounts.data.dto.PasskeyResponse
import com.karasu256.accounts.data.dto.SecuritySettingsResponse
import com.karasu256.accounts.data.dto.SetPasswordRequest
import com.karasu256.accounts.data.dto.UnlinkAccountRequest
import com.karasu256.accounts.data.dto.UpdateImageRequest
import com.karasu256.accounts.data.dto.UpdateNameRequest
import com.karasu256.utils.http.ServerVersion
import kotlinx.serialization.json.JsonElement
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface AccountClient {
    @GET
    suspend fun verifyMinecraft(
        @Url url: String,
        @Header("Cookie") cookie: String,
        @Query("code") code: String,
    ): Response<ResponseBody>

    @GET("api/auth/passkey/generate-register-options")
    suspend fun generatePasskeyRegisterOptions(
        @Header("Cookie") cookie: String,
        @Query("name") name: String? = null,
    ): Response<ResponseBody>

    @POST("api/auth/passkey/verify-registration")
    suspend fun verifyPasskeyRegistration(
        @Header("Cookie") cookie: String,
        @Body body: PasskeyRegisterRequest,
    ): Response<ResponseBody>

    @GET("api/auth/passkey/list-user-passkeys")
    suspend fun listPasskeys(@Header("Cookie") cookie: String): List<PasskeyResponse>

    @POST("api/auth/passkey/delete-passkey")
    suspend fun deletePasskey(
        @Header("Cookie") cookie: String,
        @Body body: DeletePasskeyRequest,
    ): Response<ResponseBody>

    @GET("api/auth/ok")
    suspend fun ok()

    @GET("api/version")
    suspend fun serverVersion(): ServerVersion

    @POST("api/auth/update-user")
    suspend fun updateUserName(
        @Header("Cookie") cookie: String,
        @Body body: UpdateNameRequest,
    ): Response<ResponseBody>

    @POST("api/auth/update-user")
    suspend fun updateUserImage(
        @Header("Cookie") cookie: String,
        @Body body: UpdateImageRequest,
    ): Response<ResponseBody>

    @POST("api/auth/change-password")
    suspend fun changePassword(
        @Header("Cookie") cookie: String,
        @Body body: ChangePasswordRequest,
    ): Response<ResponseBody>

    @POST("api/auth/set-password")
    suspend fun setPassword(
        @Header("Cookie") cookie: String,
        @Body body: SetPasswordRequest,
    ): Response<ResponseBody>

    @POST("api/auth/delete-user")
    suspend fun deleteUser(
        @Header("Cookie") cookie: String,
        @Body body: DeleteUserRequest,
    ): Response<ResponseBody>

    @POST("api/email-verification/resend")
    suspend fun resendVerificationEmail(@Header("Cookie") cookie: String): Response<ResponseBody>

    @GET("api/users/me/security")
    suspend fun securitySettings(@Header("Cookie") cookie: String): SecuritySettingsResponse

    @GET("api/users/me/authorized-apps")
    suspend fun authorizedApps(@Header("Cookie") cookie: String): List<AuthorizedAppSummaryResponse>

    @GET("api/users/me/authorized-apps/{id}")
    suspend fun authorizedApp(
        @Header("Cookie") cookie: String,
        @Path("id") id: String,
    ): AuthorizedAppDetailResponse

    @POST("api/auth/oauth2/delete-consent")
    suspend fun deleteConsent(
        @Header("Cookie") cookie: String,
        @Body body: DeleteConsentRequest,
    ): Response<ResponseBody>

    @GET("api/users/me/providers")
    suspend fun linkedProviders(@Header("Cookie") cookie: String): Map<String, JsonElement>

    @POST("api/auth/unlink-account")
    suspend fun unlinkAccount(
        @Header("Cookie") cookie: String,
        @Body body: UnlinkAccountRequest,
    ): Response<ResponseBody>

    @POST("api/auth/link-social")
    suspend fun linkSocial(
        @Header("Cookie") cookie: String,
        @Body body: LinkSocialRequest,
    ): Response<ResponseBody>
}
