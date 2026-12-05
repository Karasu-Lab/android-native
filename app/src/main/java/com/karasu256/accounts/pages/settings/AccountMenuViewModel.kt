package com.karasu256.accounts.pages.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.accounts.data.Account
import com.karasu256.accounts.repository.ProfileRepository
import com.karasu256.accounts.ui.components.UiText
import com.karasu256.auth.Session
import com.karasu256.karasulab.R
import com.karasu256.utils.http.ApiException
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AccountMenuBusy {
    None,
    Switching,
    SigningOut,
}

data class AccountMenuUiState(
    val busy: AccountMenuBusy = AccountMenuBusy.None,
    val removingId: String? = null,
    val message: UiText? = null,
    val signOutDialogOpen: Boolean = false,
)

@HiltViewModel
class AccountMenuViewModel
@Inject
constructor(
    private val session: Session,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    val accounts: StateFlow<List<Account>> =
        session.accounts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeAccount: StateFlow<Account?> =
        session.activeAccount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _uiState = MutableStateFlow(AccountMenuUiState())
    val uiState: StateFlow<AccountMenuUiState> = _uiState.asStateFlow()

    private val _switched = Channel<Unit>(Channel.BUFFERED)
    val switched: Flow<Unit> = _switched.receiveAsFlow()

    fun switchTo(id: String) {
        if (_uiState.value.busy != AccountMenuBusy.None || id == activeAccount.value?.id) return
        _uiState.update { it.copy(busy = AccountMenuBusy.Switching) }
        viewModelScope.launch {
            val switched = attempt { session.switchTo(id) }.getOrDefault(false)
            _uiState.update {
                it.copy(
                    busy = AccountMenuBusy.None,
                    message = if (switched) null else UiText(R.string.account_switch_failed),
                )
            }
            if (switched) _switched.send(Unit)
        }
    }

    fun remove(id: String) {
        if (_uiState.value.busy != AccountMenuBusy.None || _uiState.value.removingId != null) return
        val wasActive = id == activeAccount.value?.id
        _uiState.update { it.copy(removingId = id) }
        viewModelScope.launch {
            attempt { session.remove(id) }
            _uiState.update { it.copy(removingId = null) }
            if (wasActive && session.activeAccountId() != null) _switched.send(Unit)
        }
    }

    fun requestSignOut() = _uiState.update { it.copy(signOutDialogOpen = true) }

    fun dismissSignOut() = _uiState.update { it.copy(signOutDialogOpen = false) }

    fun signOut() = signOutWith { session.signOutActive() }

    fun signOutAll() = signOutWith { session.signOutAll() }

    private fun signOutWith(action: suspend () -> Unit) {
        dismissSignOut()
        if (_uiState.value.busy != AccountMenuBusy.None) return
        _uiState.update { it.copy(busy = AccountMenuBusy.SigningOut) }
        viewModelScope.launch {
            attempt { action() }
            _uiState.update { it.copy(busy = AccountMenuBusy.None) }
            if (session.activeAccountId() != null) _switched.send(Unit)
        }
    }

    fun resendVerification() {
        viewModelScope.launch {
            val message = attempt {
                profileRepository.resendVerificationEmail()
            }
                .fold(
                    onSuccess = { UiText(R.string.email_unverified_sent) },
                    onFailure = { error ->
                        if (error is ApiException && error.status == 429) {
                            UiText(R.string.email_unverified_rate_limited)
                        } else {
                            UiText(R.string.email_unverified_failed)
                        }
                    },
                )
            _uiState.update { it.copy(message = message) }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }
}
