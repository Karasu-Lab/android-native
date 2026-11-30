package com.karasu256.karasulab.api.client

import kotlinx.serialization.Serializable

@Serializable
data class OAuthProvidersResponse(
    val providers: List<OAuthProviderResponse>,
)

@Serializable
data class OAuthProviderResponse(
    val id: String,
    val label: String,
    val kind: String,
    val signIn: Boolean,
    val link: Boolean,
    val backgroundColor: OAuthProviderColors,
    val foregroundColor: OAuthProviderColors,
    val iconUrl: String,
)

@Serializable
data class OAuthProviderColors(
    val default: String,
    val dark: String,
)

@Serializable
data class MetaResponse(
    val apiUrl: String,
    val gitBranch: String,
)

@Serializable
data class ProfileResponse(
    val id: String,
    val name: String? = null,
    val image: String? = null,
)

@Serializable
data class StoreAvatarRequest(
    val source: String,
)

@Serializable
data class StoredAvatarResponse(
    val url: String,
)

@Serializable
data class UploadTicketRequest(
    val path: String,
    val ttlSeconds: Int,
)

@Serializable
data class UploadTicketResponse(
    val ticket: String,
)

@Serializable
data class UploadVerifyRequest(
    val path: String,
    val sha256: String,
    val contentType: String,
    val size: Long,
    val uploaderId: String,
)

@Serializable
data class UploadVerifyResponse(
    val url: String,
    val sha256: String,
    val contentType: String,
    val size: Long,
)
