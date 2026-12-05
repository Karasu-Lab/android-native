package com.karasu256.karasulab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.auth.OAuthClient
import com.karasu256.auth.Session
import com.karasu256.auth.model.NativeOAuthCallbackUri
import com.karasu256.auth.model.SignInResult
import com.karasu256.utils.logging.Log
import com.karasu256.utils.logging.attempt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MainViewModel
@Inject
constructor(
    private val oauthClient: OAuthClient,
    session: Session,
) : ViewModel() {
    val isSignedIn: StateFlow<Boolean?> =
        session.isSignedIn.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch { attempt { session.ensureActiveAccount() } }
    }

    fun onOAuthCallback(uri: String?) {
        if (uri == null || NativeOAuthCallbackUri.parse(uri) == null) return
        viewModelScope.launch {
            attempt { oauthClient.completeCallback(uri) }
                .onSuccess { result ->
                    if (result != SignInResult.Success)
                        Log.e(
                            "MainViewModel",
                            "Native OAuth callback did not complete successfully: $result",
                        )
                }
                .onFailure { error ->
                    Log.e("MainViewModel", "Could not complete native OAuth callback", error)
                }
        }
    }
}
