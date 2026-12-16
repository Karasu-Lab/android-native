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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class EmailVerificationViewModel
@Inject
constructor(
    session: Session,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    val activeAccount: StateFlow<Account?> =
        session.activeAccount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _messages = Channel<UiText>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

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
            _messages.send(message)
        }
    }
}
