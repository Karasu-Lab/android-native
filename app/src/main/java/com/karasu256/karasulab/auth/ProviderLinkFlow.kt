package com.karasu256.karasulab.auth

import com.karasu256.karasulab.BuildConfig
import com.karasu256.karasulab.data.AuthRepository
import com.karasu256.karasulab.data.FirebaseRepository
import com.karasu256.karasulab.data.LinkedProviderRepository
import com.karasu256.karasulab.data.RemoteConfig

sealed interface LinkStart {
    data class Browser(val url: String) : LinkStart

    data class Credential(val value: String) : LinkStart

    data object Dialog : LinkStart

    data object Cancelled : LinkStart
}

open class ProviderLinkFlow(
    protected val authRepository: AuthRepository,
    protected val linkedProviderRepository: LinkedProviderRepository,
) {
    open suspend fun start(providerId: String, credentials: CredentialProvider): LinkStart =
        LinkStart.Browser(authRepository.startOAuthLink(providerId))

    open suspend fun save(providerId: String, credential: String) = Unit

    companion object {
        fun forProvider(
            providerId: String,
            authRepository: AuthRepository,
            linkedProviderRepository: LinkedProviderRepository,
            firebaseRepository: FirebaseRepository,
        ): ProviderLinkFlow =
            when (providerId) {
                "google" if BuildConfig.GMS_AVAILABLE &&
                    !firebaseRepository.remoteConfigValue(
                        RemoteConfig.IS_OAUTH_CLIENT_WEB_GOOGLE_ENABLED,
                        RemoteConfig().is_oauth_client_web_google_enabled,
                    ) ->
                    GoogleLinkFlow(authRepository, linkedProviderRepository)
                "minecraft" -> MinecraftLinkFlow(authRepository, linkedProviderRepository)
                else -> ProviderLinkFlow(authRepository, linkedProviderRepository)
            }
    }
}

class GoogleLinkFlow(authRepository: AuthRepository, linkedProviderRepository: LinkedProviderRepository) :
    ProviderLinkFlow(authRepository, linkedProviderRepository) {
    override suspend fun start(providerId: String, credentials: CredentialProvider): LinkStart {
        val idToken = credentials.requestGoogleIdToken() ?: return LinkStart.Cancelled
        return LinkStart.Credential(idToken)
    }

    override suspend fun save(providerId: String, credential: String) {
        linkedProviderRepository.linkGoogle(credential)
    }
}

class MinecraftLinkFlow(authRepository: AuthRepository, linkedProviderRepository: LinkedProviderRepository) :
    ProviderLinkFlow(authRepository, linkedProviderRepository) {
    override suspend fun start(providerId: String, credentials: CredentialProvider): LinkStart = LinkStart.Dialog

    override suspend fun save(providerId: String, credential: String) {
        linkedProviderRepository.verifyMinecraft(credential)
    }
}
