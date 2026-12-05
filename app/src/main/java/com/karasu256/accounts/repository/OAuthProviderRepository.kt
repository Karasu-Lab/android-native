package com.karasu256.accounts.repository

import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.data.OAuthProvider
import com.karasu256.accounts.data.ProviderColors
import com.karasu256.accounts.data.dto.OAuthProviderColors
import com.karasu256.accounts.data.dto.OAuthProviderResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OAuthProviderRepository
@Inject
constructor(
    private val apiClient: ApiClient,
) {
    suspend fun list(usage: String): List<OAuthProvider> =
        apiClient.oauthProviders(usage).providers.map(OAuthProviderResponse::toModel)
}

internal fun OAuthProviderResponse.toModel() =
    OAuthProvider(
        id = id,
        label = label,
        kind = kind,
        signIn = signIn,
        link = link,
        backgroundColor = backgroundColor.toModel(),
        foregroundColor = foregroundColor.toModel(),
        iconUrl = iconUrl,
    )

private fun OAuthProviderColors.toModel() = ProviderColors(default = default, dark = dark)
