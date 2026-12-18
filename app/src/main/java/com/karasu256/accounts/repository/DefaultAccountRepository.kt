package com.karasu256.accounts.repository

import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.data.Account
import com.karasu256.auth.Session
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.logging.attempt
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class DefaultAccountRepository
@Inject
constructor(
    private val apiClient: ApiClient,
    private val session: Session,
) : AccountRepository {
    override val accounts: Flow<List<Account>> = channelFlow {
        launch {
            session.activeAccount
                .map { it?.id }
                .filterNotNull()
                .distinctUntilChanged()
                .collect { attempt { refresh() } }
        }
        session.accounts.collect { send(it) }
    }

    override suspend fun refresh() {
        val profile = apiCall { apiClient.profile() }
        session.updateProfile(profile.id, profile.name, profile.image)
    }
}
