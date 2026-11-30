package com.karasu256.karasulab.data

import com.karasu256.karasulab.data.auth.ActiveSessionCookie
import com.karasu256.karasulab.data.local.SessionStore
import com.karasu256.karasulab.data.local.requireAccount
import com.karasu256.karasulab.api.client.ApiClient
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.api.client.StoreAvatarRequest
import com.karasu256.karasulab.api.client.UpdateImageRequest
import com.karasu256.karasulab.api.client.UpdateNameRequest
import com.karasu256.karasulab.errors.apiCall
import com.karasu256.karasulab.errors.ensureSuccess
import com.karasu256.karasulab.utils.AvatarUtils
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val authClient: AuthClient,
    private val apiClient: ApiClient,
    private val uploads: CdnUploadRepository,
    private val store: SessionStore,
    private val sessionCookie: ActiveSessionCookie,
) {
    suspend fun refresh() {
        val profile = apiCall { apiClient.profile() }
        store.updateProfile(profile.id, profile.name, profile.image)
    }

    suspend fun updateName(name: String) {
        authClient.updateUserName(sessionCookie.header(), UpdateNameRequest(name)).ensureSuccess()
        refresh()
    }

    suspend fun uploadIcon(bytes: ByteArray, mimeType: String) {
        require(mimeType in setOf("image/jpeg", "image/png", "image/webp") && bytes.size in 1..5 * 1024 * 1024) {
            "Unsupported icon file"
        }
        val account = store.requireAccount()
        val path = AvatarUtils.defaultAvatarPath(account.id)
        val uploaded = uploads.upload(path, bytes, mimeType, account.id)
        updateImage(JsonPrimitive(AvatarUtils.versionedUrl(path, uploaded.sha256)))
    }

    suspend fun copyIcon(sourceUrl: String) {
        val account = store.requireAccount()
        val stored = apiCall { apiClient.storeAvatar(account.id, StoreAvatarRequest(sourceUrl)) }
        updateImage(JsonPrimitive(stored.url))
    }

    suspend fun deleteIcon() {
        val account = store.requireAccount()
        apiClient.deleteAvatar(account.id).ensureSuccess()
        updateImage(JsonNull)
    }

    private suspend fun updateImage(image: JsonElement) {
        authClient.updateUserImage(sessionCookie.header(), UpdateImageRequest(image)).ensureSuccess()
        refresh()
    }

    suspend fun resendVerificationEmail() {
        authClient.resendVerificationEmail(sessionCookie.header()).ensureSuccess()
    }
}
