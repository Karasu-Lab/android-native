package com.karasu256.accounts.data

data class ProviderClient(
    val providerId: String,
    val clientId: String?,
    val iconUrl: String,
) {
    val label: String
        get() = providerId.replaceFirstChar { it.uppercase() }
}

data class CachedProviderProfile(
    val iconUrl: String?,
    val name: String?,
    val description: String?,
)

data class ProviderIconOption(
    val provider: OAuthProvider,
    val accountName: String?,
    val iconUrl: String,
)
