package com.karasu256.karasulab.data

import com.karasu256.karasulab.data.auth.ActiveSessionCookie
import com.karasu256.karasulab.data.local.SessionStore
import com.karasu256.karasulab.data.local.requireAccount
import com.karasu256.karasulab.api.client.ApiClient
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.api.client.UpdateImageRequest
import com.karasu256.karasulab.api.client.UpdateNameRequest
import com.karasu256.karasulab.errors.apiCall
import com.karasu256.karasulab.errors.ensureSuccess
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val authClient: AuthClient,
    private val apiClient: ApiClient,
    private val store: SessionStore,
    private val sessionCookie: ActiveSessionCookie,
) {
    suspend fun refresh() {
        val profile = apiCall { apiClient.profile() }
        store.updateProfile(profile.id, profile.name, profile.image)
    }

    suspend fun updateName(name: String) {
        val account = store.requireAccount()
        authClient.updateUserName(sessionCookie.header(), UpdateNameRequest(name)).ensureSuccess()
        store.updateProfile(account.id, name, account.image)
    }

    suspend fun uploadIcon(bytes: ByteArray, mimeType: String) {
        val account = store.requireAccount()
        val part = MultipartBody.Part.createFormData(
            "file",
            "avatar",
            bytes.toRequestBody(mimeType.toMediaType())
        )
        val response = apiCall { apiClient.uploadProfileImage(part) }
        store.updateProfile(account.id, account.name, response.image)
    }

    suspend fun setIcon(url: String?) {
        val account = store.requireAccount()
        authClient.updateUserImage(
            sessionCookie.header(),
            UpdateImageRequest(if (url == null) JsonNull else JsonPrimitive(url))
        ).ensureSuccess()
        store.updateProfile(account.id, account.name, url)
    }

    suspend fun resendVerificationEmail() {
        authClient.resendVerificationEmail(sessionCookie.header()).ensureSuccess()
    }
}
