package com.karasu256.utils.http

import kotlinx.serialization.Serializable

@Serializable
data class ServerVersion(
    val version: String,
)
