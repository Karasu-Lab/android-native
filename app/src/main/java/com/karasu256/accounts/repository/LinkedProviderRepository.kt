package com.karasu256.accounts.repository

import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.api.ProviderStreamClient
import com.karasu256.accounts.data.ProviderProfile
import com.karasu256.accounts.data.dto.LinkSocialRequest
import com.karasu256.accounts.data.dto.ProviderProfileResponse
import com.karasu256.accounts.data.dto.ProviderStreamEvent
import com.karasu256.accounts.data.dto.UnlinkAccountRequest
import com.karasu256.auth.Session
import com.karasu256.auth.dto.IdTokenPayload
import com.karasu256.karasulab.BuildConfig
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.ensureSuccess
import com.karasu256.utils.logging.Log
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

@Singleton
class LinkedProviderRepository
@Inject
constructor(
    private val accountClient: AccountClient,
    private val session: Session,
    private val json: Json,
    private val streamClient: ProviderStreamClient,
    private val profileCache: ProviderProfileCacheRepository,
    private val clientRepository: ProviderClientRepository,
) {
    private val _linkable = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val linkable: StateFlow<Map<String, Boolean>> = _linkable.asStateFlow()

    private var streamJob: Job? = null

    suspend fun profiles(): Map<String, ProviderProfile?> {
        val userId = session.activeAccountId()
        val profiles = apiCall {
            accountClient.linkedProviders(session.cookieHeader())
        }
            .mapValues { (providerId, value) ->
                (value as? JsonObject)
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { json.decodeFromJsonElement<ProviderProfileResponse>(it) }
                    ?.let {
                        ProviderProfile(
                            it.name,
                            it.email,
                            it.accountId,
                            AvatarUtils.avatarUrl(userId, providerId, it.avatarUrl),
                        )
                    }
            }
        profiles.forEach { (providerId, profile) ->
            profileCache.apply(userId, providerId, profile)
        }
        return profiles
    }

    fun startStream(scope: CoroutineScope) {
        if (streamJob?.isActive == true) return
        streamJob = scope.launch {
            try {
                streamClient.events().collect { event ->
                    when (event) {
                        is ProviderStreamEvent.Clients -> clientRepository.apply(event.clients)
                        is ProviderStreamEvent.Profile ->
                            profileCache.apply(
                                session.activeAccountId(),
                                event.providerId,
                                event.profile?.let {
                                    ProviderProfile(it.name, it.email, it.accountId, it.avatarUrl)
                                },
                            )
                        is ProviderStreamEvent.LinkState ->
                            _linkable.update { it + (event.providerId to event.linkable) }
                    }
                }
            } catch (error: Exception) {
                Log.e("LinkedProviderRepository", "The provider stream ended", error)
            }
        }
    }

    suspend fun linkGoogle(idToken: String) {
        accountClient
            .linkSocial(
                session.cookieHeader(),
                LinkSocialRequest("google", IdTokenPayload(idToken)),
            )
            .ensureSuccess()
        session.refreshToken()
    }

    suspend fun verifyMinecraft(code: String) {
        accountClient
            .verifyMinecraft(
                "https://${BuildConfig.MC_AUTH_HOST}/api/mc/verify",
                session.cookieHeader(),
                code,
            )
            .ensureSuccess()
    }

    suspend fun unlink(providerId: String) {
        runCatching {
            accountClient
                .unlinkAccount(session.cookieHeader(), UnlinkAccountRequest(providerId))
                .ensureSuccess()
        }
            .onFailure { Log.e("LinkedProviderRepository", "Unlinking $providerId failed", it) }
            .getOrThrow()
    }
}
