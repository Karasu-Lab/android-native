package com.karasu256.karasulab.components.pages.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.karasulab.api.FirebaseProjectInfo
import com.karasu256.karasulab.api.FirebaseRepository
import com.karasu256.karasulab.api.client.ApiClient
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.data.ConnectionInfo
import com.karasu256.karasulab.data.ConnectionRepository
import com.karasu256.karasulab.data.DeveloperOptionsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

data class ServerVersions(
    val api: String? = null,
    val auth: String? = null,
)

@HiltViewModel
class DebugViewModel @Inject constructor(
    connectionRepository: ConnectionRepository,
    private val developerOptionsStore: DeveloperOptionsStore,
    firebaseRepository: FirebaseRepository,
    private val apiClient: ApiClient,
    private val authClient: AuthClient,
) : ViewModel() {
    val connection: StateFlow<ConnectionInfo?> = connectionRepository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val developerOptionsEnabled: StateFlow<Boolean> = developerOptionsStore.enabled

    val firebaseProjectInfo: FirebaseProjectInfo? = firebaseRepository.projectInfo()

    private val _serverVersions = MutableStateFlow(ServerVersions())
    val serverVersions: StateFlow<ServerVersions> = _serverVersions.asStateFlow()

    init {
        viewModelScope.launch {
            val apiVersion = async { fetchServerVersion { apiClient.serverVersion().version } }
            val authVersion = async { fetchServerVersion { authClient.serverVersion().version } }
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
