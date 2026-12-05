package com.karasu256.accounts.repository

import com.karasu256.auth.OAuthClient
import com.karasu256.auth.credential.CredentialProvider
import com.karasu256.auth.firebase.FirebaseRepository
import com.karasu256.auth.firebase.RemoteConfig
import com.karasu256.karasulab.BuildConfig

sealed interface LinkStart {
    data class Browser(val url: String) : LinkStart

    data class Credential(val value: String) : LinkStart

    data object Dialog : LinkStart

    data object Cancelled : LinkStart
}

open class ProviderLinkFlow(
    protected val oauthClient: OAuthClient,
    protected val linkedProviderRepository: LinkedProviderRepository,
) {
    open suspend fun start(providerId: String, credentials: CredentialProvider): LinkStart =
        LinkStart.Browser(oauthClient.startLink(providerId))

    open suspend fun save(providerId: String, credential: String) = Unit

    companion object {
        fun forProvider(
            providerId: String,
            oauthClient: OAuthClient,
            linkedProviderRepository: LinkedProviderRepository,
            firebaseRepository: FirebaseRepository,
        ): ProviderLinkFlow =
            when (providerId) {
                "google" if
                    BuildConfig.GMS_AVAILABLE &&
                        !firebaseRepository.remoteConfigValue(
                            RemoteConfig.IS_OAUTH_CLIENT_WEB_GOOGLE_ENABLED,
                            RemoteConfig().is_oauth_client_web_google_enabled,
                        )
                 -> GoogleLinkFlow(oauthClient, linkedProviderRepository)
                "minecraft" -> MinecraftLinkFlow(oauthClient, linkedProviderRepository)
                else -> ProviderLinkFlow(oauthClient, linkedProviderRepository)
            }
    }
}

class GoogleLinkFlow(oauthClient: OAuthClient, linkedProviderRepository: LinkedProviderRepository) :
    ProviderLinkFlow(oauthClient, linkedProviderRepository) {
    override suspend fun start(providerId: String, credentials: CredentialProvider): LinkStart {
        val idToken = credentials.requestGoogleIdToken() ?: return LinkStart.Cancelled
        return LinkStart.Credential(idToken)
    }

    override suspend fun save(providerId: String, credential: String) {
        linkedProviderRepository.linkGoogle(credential)
    }
}

class MinecraftLinkFlow(
    oauthClient: OAuthClient,
    linkedProviderRepository: LinkedProviderRepository,
) : ProviderLinkFlow(oauthClient, linkedProviderRepository) {
    override suspend fun start(providerId: String, credentials: CredentialProvider): LinkStart =
        LinkStart.Dialog

    override suspend fun save(providerId: String, credential: String) {
        linkedProviderRepository.verifyMinecraft(credential)
    }
}
