package com.karasu256.karasulab.data

import com.karasu256.karasulab.api.client.ApiClient
import com.karasu256.karasulab.api.client.CdnClient
import com.karasu256.karasulab.api.client.UploadTicketRequest
import com.karasu256.karasulab.api.client.UploadVerifyRequest
import com.karasu256.karasulab.api.client.UploadVerifyResponse
import com.karasu256.karasulab.errors.apiCall
import com.karasu256.karasulab.errors.ensureSuccess
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CdnUploadRepository @Inject constructor(
    private val cdnClient: CdnClient,
    private val apiClient: ApiClient,
) {
    suspend fun upload(path: String, bytes: ByteArray, mimeType: String, uploaderId: String): UploadVerifyResponse {
        val sha256 = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val ticket = apiCall { cdnClient.uploadTicket(UploadTicketRequest(path, 300)) }.ticket
        cdnClient.uploadSigned(path, ticket, bytes.toRequestBody(mimeType.toMediaType())).ensureSuccess()
        return apiCall { apiClient.verifyUpload(UploadVerifyRequest(path, sha256, mimeType, bytes.size.toLong(), uploaderId)) }
    }
}
