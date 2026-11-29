package com.karasu256.karasulab.api.client

import kotlinx.serialization.Serializable

@Serializable
data class ServerVersion(
    val version: String,
)
