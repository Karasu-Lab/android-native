package com.karasu256.utils.http

import com.karasu256.utils.logging.Log
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

class ApiException(
    val status: Int,
    val code: String?,
    val detail: String?,
    cause: Throwable? = null,
) : Exception(detail, cause)

private val errorJson = Json { ignoreUnknownKeys = true }

private fun ErrorBody.detail(): String? = reason ?: message ?: error

private fun parseErrorBody(raw: String?): ErrorBody? =
    raw?.takeIf { it.isNotBlank() }
        ?.let {
            runCatching { errorJson.decodeFromString<ErrorBody>(it) }
                .onFailure { error -> Log.e("ApiException", "Unreadable error body: $it", error) }
                .getOrNull()
        }

fun HttpException.toApiException(): ApiException {
    val body = parseErrorBody(response()?.errorBody()?.use { it.string() })
    return ApiException(code(), body?.code, body?.detail(), this)
}

fun Response<ResponseBody>.ensureSuccess() {
    if (isSuccessful) {
        body()?.close()
        return
    }
    val body = parseErrorBody(errorBody()?.use { it.string() })
    throw ApiException(code(), body?.code, body?.detail())
}

fun Response<ResponseBody>.bodyString(): String =
    body()?.use { it.string() } ?: throw ApiException(code(), null, null)

suspend fun <T> apiCall(block: suspend () -> T): T =
    try {
        block()
    } catch (e: HttpException) {
        throw e.toApiException()
    }
