package com.karasu256.accounts.repository

import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.api.CdnClient
import com.karasu256.accounts.data.dto.UploadTicketRequest
import com.karasu256.accounts.data.dto.UploadVerifyRequest
import com.karasu256.accounts.data.dto.UploadVerifyResponse
import com.karasu256.utils.HashUtils
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class CdnUploadRepository
@Inject
constructor(
    private val cdnClient: CdnClient,
    private val apiClient: ApiClient,
) {
    suspend fun upload(
        path: String,
        bytes: ByteArray,
        mimeType: String,
        uploaderId: String,
    ): UploadVerifyResponse {
        val sha256 = HashUtils.sha256Hex(bytes)
        val ticket = apiCall { cdnClient.uploadTicket(UploadTicketRequest(path, 300)) }.ticket
        cdnClient
            .uploadSigned(path, ticket, bytes.toRequestBody(mimeType.toMediaType()))
            .ensureSuccess()
        return apiCall {
            apiClient.verifyUpload(
                UploadVerifyRequest(path, sha256, mimeType, bytes.size.toLong(), uploaderId),
            )
        }
    }
}
