package com.karasu256.accounts.repository

import com.karasu256.accounts.data.CachedProviderProfile
import com.karasu256.accounts.data.ProviderProfile
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class ProviderProfileCacheRepository @Inject constructor() {
    private val _profiles = MutableStateFlow<Map<String, CachedProviderProfile>>(emptyMap())
    val profiles: StateFlow<Map<String, CachedProviderProfile>> = _profiles.asStateFlow()

    fun apply(userId: String?, providerId: String, profile: ProviderProfile?) {
        _profiles.update { current ->
            if (profile == null) {
                if (providerId in current) current - providerId else current
            } else {
                current +
                    (providerId to
                        CachedProviderProfile(
                            iconUrl = AvatarUtils.avatarUrl(userId, providerId, profile.avatarUrl),
                            name = profile.name,
                            description = profile.email ?: profile.accountId,
                        ))
            }
        }
    }
}
