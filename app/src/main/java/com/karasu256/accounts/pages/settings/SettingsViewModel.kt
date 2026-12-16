package com.karasu256.accounts.pages.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.accounts.data.Account
import com.karasu256.accounts.repository.DeveloperOptionsStore
import com.karasu256.accounts.repository.ProfileRepository
import com.karasu256.accounts.ui.components.UiText
import com.karasu256.auth.Session
import com.karasu256.karasulab.R
import com.karasu256.utils.logging.attempt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel
@Inject
constructor(
    session: Session,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    val activeAccount: StateFlow<Account?> =
        session.activeAccount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    init {
        viewModelScope.launch {
            attempt { profileRepository.refresh() }
            _loading.value = false
        }
    }
}

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val developerOptionsStore: DeveloperOptionsStore,
) : ViewModel() {
    val developerOptionsEnabled: StateFlow<Boolean> = developerOptionsStore.enabled

    private val _toast = Channel<UiText>(Channel.BUFFERED)
    val toast: Flow<UiText> = _toast.receiveAsFlow()

    private var versionTapCount = 0
    private var lastVersionTapAt = 0L

    fun onVersionTapped() {
        if (developerOptionsStore.enabled.value) {
            _toast.trySend(UiText(R.string.developer_options_already_enabled))
            return
        }
        val now = System.currentTimeMillis()
        versionTapCount = if (now - lastVersionTapAt <= 1_000L) versionTapCount + 1 else 1
        lastVersionTapAt = now
        when {
            versionTapCount >= 5 -> {
                versionTapCount = 0
                developerOptionsStore.setEnabled(true)
                _toast.trySend(UiText(R.string.developer_options_enabled))
            }
            versionTapCount >= 2 -> {
                _toast.trySend(
                    UiText(R.string.developer_options_tap_remaining, listOf(5 - versionTapCount)),
                )
            }
        }
    }
}
