package com.karasu256.accounts.pages.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.data.ConnectionInfo
import com.karasu256.accounts.data.ServerVersions
import com.karasu256.accounts.repository.ConnectionRepository
import com.karasu256.accounts.repository.DeveloperOptionsStore
import com.karasu256.auth.firebase.FirebaseProjectInfo
import com.karasu256.auth.firebase.FirebaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DebugViewModel
@Inject
constructor(
    connectionRepository: ConnectionRepository,
    private val developerOptionsStore: DeveloperOptionsStore,
    firebaseRepository: FirebaseRepository,
    private val apiClient: ApiClient,
    private val accountClient: AccountClient,
) : ViewModel() {
    val connection: StateFlow<ConnectionInfo?> =
        connectionRepository
            .observe()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val developerOptionsEnabled: StateFlow<Boolean> = developerOptionsStore.enabled

    val firebaseProjectInfo: FirebaseProjectInfo? = firebaseRepository.projectInfo()

    private val _serverVersions = MutableStateFlow(ServerVersions())
    val serverVersions: StateFlow<ServerVersions> = _serverVersions.asStateFlow()

    init {
        viewModelScope.launch {
            val apiVersion = async { fetchServerVersion { apiClient.serverVersion().version } }
            val authVersion = async { fetchServerVersion { accountClient.serverVersion().version } }
            launch { _serverVersions.update { it.copy(api = apiVersion.await()) } }
            launch { _serverVersions.update { it.copy(auth = authVersion.await()) } }
        }
    }

    private suspend fun fetchServerVersion(block: suspend () -> String): String? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    fun setDeveloperOptionsEnabled(enabled: Boolean) = developerOptionsStore.setEnabled(enabled)
}
