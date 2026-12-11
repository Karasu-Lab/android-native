package com.karasu256.accounts.repository

import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.data.dto.StoreAvatarRequest
import com.karasu256.accounts.data.dto.UpdateImageRequest
import com.karasu256.accounts.data.dto.UpdateNameRequest
import com.karasu256.auth.Session
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive

@Singleton
class ProfileRepository
@Inject
constructor(
    private val accountClient: AccountClient,
    private val apiClient: ApiClient,
    private val uploads: CdnUploadRepository,
    private val session: Session,
) {
    suspend fun refresh() {
        val profile = apiCall { apiClient.profile() }
        session.updateProfile(profile.id, profile.name, profile.image)
    }

    suspend fun updateName(name: String) {
        accountClient
            .updateUserName(session.cookieHeader(), UpdateNameRequest(name))
            .ensureSuccess()
        refresh()
    }

    suspend fun uploadIcon(bytes: ByteArray, mimeType: String) {
        require(
            mimeType in setOf("image/jpeg", "image/png", "image/webp") &&
                bytes.size in 1..5 * 1024 * 1024,
        ) {
            "Unsupported icon file"
        }
        val accountId = session.requireAccountId()
        val path = AvatarUtils.defaultAvatarPath(accountId)
        val uploaded = uploads.upload(path, bytes, mimeType, accountId)
        updateImage(JsonPrimitive(AvatarUtils.versionedUrl(path, uploaded.sha256)))
    }

    suspend fun copyIcon(sourceUrl: String) {
        val accountId = session.requireAccountId()
        val stored = apiCall { apiClient.storeAvatar(accountId, StoreAvatarRequest(sourceUrl)) }
        updateImage(JsonPrimitive(stored.url))
    }

    suspend fun deleteIcon() {
        apiClient.deleteAvatar(session.requireAccountId()).ensureSuccess()
        updateImage(JsonNull)
    }

    private suspend fun updateImage(image: JsonElement) {
        accountClient
            .updateUserImage(session.cookieHeader(), UpdateImageRequest(image))
            .ensureSuccess()
        refresh()
    }

    suspend fun resendVerificationEmail() {
        accountClient.resendVerificationEmail(session.cookieHeader()).ensureSuccess()
    }
}
