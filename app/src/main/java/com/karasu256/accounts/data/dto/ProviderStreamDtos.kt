package com.karasu256.accounts.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProviderProfileEvent(
    val providerId: String,
    val profile: ProviderProfileResponse? = null,
)

@Serializable
data class ProviderLinkStateEvent(
    val providerId: String,
    val providerUserId: String,
    val linkable: Boolean,
)

@Serializable
data class ProviderClientResponse(
    val providerId: String,
    val clientId: String? = null,
    val iconPath: String,
)

@Serializable
data class ProviderClientsEvent(
    val clients: List<ProviderClientResponse>,
)

sealed interface ProviderStreamEvent {
    data class Clients(val clients: List<ProviderClientResponse>) : ProviderStreamEvent

    data class Profile(val providerId: String, val profile: ProviderProfileResponse?) :
        ProviderStreamEvent

    data class LinkState(
        val providerId: String,
        val providerUserId: String,
        val linkable: Boolean,
    ) : ProviderStreamEvent
}
