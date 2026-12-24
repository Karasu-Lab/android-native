package com.karasu256.utils.http

import kotlinx.serialization.Serializable

@Serializable
data class RateLimitBody(
    val retryAfterSeconds: Int? = null,
)

@Serializable
data class ErrorBody(
    val code: ServerErrorCode? = null,
    val message: String? = null,
    val error: String? = null,
    val reason: String? = null,
)
