package com.karasu256.accounts.data

import kotlinx.serialization.json.JsonElement

data class PendingPasskey(
    val defaultName: String,
    val response: JsonElement,
    val cookieHeader: String,
)
