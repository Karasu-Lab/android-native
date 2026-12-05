package com.karasu256.accounts.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import com.karasu256.accounts.data.dto.OAuthProvidersResponse
import com.karasu256.accounts.data.dto.MetaResponse
import com.karasu256.accounts.data.dto.ProfileResponse
import com.karasu256.accounts.data.dto.StoreAvatarRequest
import com.karasu256.accounts.data.dto.StoredAvatarResponse
import com.karasu256.accounts.data.dto.UploadVerifyRequest
import com.karasu256.accounts.data.dto.UploadVerifyResponse
import com.karasu256.utils.http.ServerVersion

interface ApiClient {
    @GET("oauth/providers")
    suspend fun oauthProviders(@Query("usage") usage: String): OAuthProvidersResponse

    @GET("user/profile")
    suspend fun profile(): ProfileResponse

    @GET("meta")
    suspend fun meta(): MetaResponse

    @GET("/api/version")
    suspend fun serverVersion(): ServerVersion

    @POST("upload/verify")
    suspend fun verifyUpload(@Body body: UploadVerifyRequest): UploadVerifyResponse

    @POST("users/{userId}/avatar")
    suspend fun storeAvatar(
        @Path("userId") userId: String,
        @Body body: StoreAvatarRequest,
    ): StoredAvatarResponse

    @DELETE("users/{userId}/avatar")
    suspend fun deleteAvatar(@Path("userId") userId: String): Response<ResponseBody>
}
