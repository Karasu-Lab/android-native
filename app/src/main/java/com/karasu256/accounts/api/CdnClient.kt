package com.karasu256.accounts.api

import com.karasu256.accounts.data.dto.UploadTicketRequest
import com.karasu256.accounts.data.dto.UploadTicketResponse
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface CdnClient {
    @POST("upload/ticket")
    suspend fun uploadTicket(@Body body: UploadTicketRequest): UploadTicketResponse

    @PUT("upload/signed")
    suspend fun uploadSigned(
        @Query("path") path: String,
        @Query("ticket") ticket: String,
        @Body body: RequestBody,
    ): Response<ResponseBody>
}
