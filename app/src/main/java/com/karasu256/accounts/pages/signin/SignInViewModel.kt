package com.karasu256.accounts.pages.signin

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.accounts.ui.components.UiText
import com.karasu256.accounts.ui.components.auth.ProviderMethod
import com.karasu256.accounts.ui.components.auth.toCauseUiText
import com.karasu256.accounts.ui.components.toUiText
import com.karasu256.auth.AuthClient
import com.karasu256.auth.OAuthClient
import com.karasu256.auth.Session
import com.karasu256.auth.credential.CredentialProvider
import com.karasu256.auth.firebase.FirebaseRepository
import com.karasu256.auth.flow.LoginStart
import com.karasu256.auth.flow.ProviderLoginFlow
import com.karasu256.auth.model.ChallengeOutcome
import com.karasu256.auth.model.EmailChallenge
import com.karasu256.auth.model.LookupOutcome
import com.karasu256.auth.model.SignInResult
import com.karasu256.karasulab.R
import com.karasu256.utils.logging.Log
import com.karasu256.utils.logging.attempt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SignInViewModel
@Inject
constructor(
    private val authClient: AuthClient,
    private val oauthClient: OAuthClient,
    private val session: Session,
    private val firebaseRepository: FirebaseRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { oauthClient.redirects.collect(::onOAuthCallback) }
    }

    private val _signedIn = Channel<Unit>(Channel.BUFFERED)
    val signedIn: Flow<Unit> = _signedIn.receiveAsFlow()

    private val _openBrowser = Channel<String>(Channel.BUFFERED)
    val openBrowser: Flow<String> = _openBrowser.receiveAsFlow()

    private var activeFlow: ProviderLoginFlow? = null
    private var challenge: EmailChallenge? = null
    private var previousAccountId: String? = null
    private var switchToNewAccount = false

    init {
        viewModelScope.launch {
            oauthClient.signInInProgress.collect { inProgress ->
                _uiState.update {
                    when {
                        inProgress -> it.copy(step = SignInStep.SigningIn)
                        it.step == SignInStep.SigningIn -> it.copy(step = SignInStep.Email)
                        else -> it
                    }
                }
            }
        }
        viewModelScope.launch {
            oauthClient.completions.collect { completion ->
                if (completion.isLinking) return@collect
                if (completion.result == SignInResult.Success) {
                    finish()
                } else {
                    Log.e(
                        "SignInViewModel",
                        "Native OAuth failed for ${completion.providerId}: ${completion.result}",
                    )
                    _uiState.update {
                        it.copy(
                            step = SignInStep.Email,
                            emailError = completion.result.toError(R.string.error_unknown),
                        )
                    }
                }
            }
        }
    }

    fun configure(addAccount: Boolean, switchToNew: Boolean) {
        if (!addAccount || _uiState.value.addingAccount) return
        switchToNewAccount = switchToNew
        _uiState.update { it.copy(addingAccount = true) }
        viewModelScope.launch { previousAccountId = session.activeAccountId() }
    }

    fun onEmailChange(email: String) = _uiState.update { it.copy(email = email, emailError = null) }

    fun onCodeChange(code: String) = _uiState.update { it.copy(code = code, codeError = null) }

    fun goBack(): Boolean {
        val state = _uiState.value
        if (state.busy) return true
        if (state.step == SignInStep.SigningIn) return true
        if (state.step == SignInStep.Email) return false
        _uiState.update { it.copy(step = SignInStep.Email) }
        return true
    }

    fun goToMethods() = _uiState.update { it.copy(step = SignInStep.Methods, methodsError = null) }

    fun submitEmail() {
        val state = _uiState.value
        if (state.email.isBlank() || state.step != SignInStep.Email) return
        launchBusy {
            _uiState.update { it.copy(emailError = null, passkeyError = null, methodsError = null) }
            val outcome = attempt {
                authClient.lookup(state.email.trim())
            }
                .getOrElse { error ->
                    _uiState.update { it.copy(emailError = error.toCauseUiText()) }
                    return@launchBusy
                }
            when (outcome) {
                is LookupOutcome.RateLimited ->
                    _uiState.update {
                        val message =
                            if (outcome.exact) R.string.error_rate_limited_within
                            else R.string.error_rate_limited_less_than
                        it.copy(emailError = UiText(message, listOf(outcome.minutes)))
                    }
                LookupOutcome.NotFound ->
                    _uiState.update {
                        it.copy(emailError = UiText(R.string.error_account_not_found))
                    }
                is LookupOutcome.Found ->
                    when {
                        outcome.lookup.sso ->
                            _uiState.update {
                                it.copy(emailError = UiText(R.string.error_sso_unsupported))
                            }
                        outcome.lookup.hasPasskey ->
                            _uiState.update { it.copy(step = SignInStep.Passkey) }
                        else -> beginChallenge(SignInStep.Email)
                    }
            }
        }
    }

    fun startCode() {
        val step = _uiState.value.step
        launchBusy { beginChallenge(step) }
    }

    fun signInWithPasskey(credentials: CredentialProvider, fromStep: Boolean) {
        val email = _uiState.value.email.takeIf { fromStep }
        val flow =
            ProviderLoginFlow.forProvider(
                "passkey",
                authClient,
                oauthClient,
                firebaseRepository,
                email,
            )
        launchBusy(if (fromStep) null else ProviderMethod.Passkey) {
            if (fromStep) _uiState.update { it.copy(passkeyError = null) }
            val start = attempt {
                flow.start("passkey", _uiState.value.addingAccount, credentials)
            }
                .getOrElse { error ->
                    reportPasskeyError(fromStep, error.toCauseUiText(R.string.error_passkey_failed))
                    return@launchBusy
                }
            if (start is LoginStart.Completed) {
                start.result.toError(R.string.error_passkey_failed)?.let {
                    reportPasskeyError(fromStep, it)
                }
                if (start.result == SignInResult.Success) finish()
            }
        }
    }

    fun signInWithGoogle(credentials: CredentialProvider) {
        val flow =
            ProviderLoginFlow.forProvider("google", authClient, oauthClient, firebaseRepository)
        activeFlow = flow
        launchBusy(ProviderMethod.Google) {
            val start = attempt {
                flow.start("google", _uiState.value.addingAccount, credentials)
            }
                .getOrElse { error ->
                    _uiState.update {
                        it.copy(emailError = error.toUiText(R.string.error_google_failed))
                    }
                    return@launchBusy
                }
            when (start) {
                is LoginStart.Browser -> _openBrowser.send(start.url)
                is LoginStart.Credential -> {
                    _uiState.update { it.copy(step = SignInStep.SigningIn) }
                    val outcome = attempt {
                        flow.finish(start.value, "", _uiState.value.addingAccount)
                    }
                        .getOrElse { error ->
                            _uiState.update {
                                it.copy(
                                    step = SignInStep.Email,
                                    emailError = error.toUiText(R.string.error_google_failed),
                                )
                            }
                            return@launchBusy
                        }
                    outcome.toError(R.string.error_google_failed)?.let { error ->
                        _uiState.update { it.copy(step = SignInStep.Email, emailError = error) }
                    }
                    if (outcome == SignInResult.Success) finish()
                }
                is LoginStart.Completed -> {
                    start.result.toError(R.string.error_google_failed)?.let { error ->
                        _uiState.update { it.copy(emailError = error) }
                    }
                    if (start.result == SignInResult.Success) finish()
                }
                LoginStart.Cancelled -> Unit
            }
        }
    }

    private fun onOAuthCallback(uri: Uri) {
        _uiState.update { it.copy(step = SignInStep.SigningIn) }
        val token = oauthClient.redirectToken(uri)
        val state = oauthClient.redirectState(uri)
        if (oauthClient.redirectError(uri) != null || token == null || state == null) {
            failOAuth()
            return
        }
        launchBusy {
            val flow = activeFlow ?: ProviderLoginFlow(oauthClient)
            val outcome = flow.finish(token, state, _uiState.value.addingAccount)
            outcome.toError(R.string.error_oauth_failed)?.let(::failOAuth)
            if (outcome == SignInResult.Success) finish()
        }
    }

    private fun failOAuth(error: UiText = UiText(R.string.error_oauth_failed)) = _uiState.update {
        it.copy(step = SignInStep.Email, emailError = error)
    }

    fun signInWithOAuth(providerId: String, credentials: CredentialProvider) {
        val flow =
            ProviderLoginFlow.forProvider(providerId, authClient, oauthClient, firebaseRepository)
        activeFlow = flow
        launchBusy(providerId = providerId) {
            val start = attempt {
                flow.start(providerId, _uiState.value.addingAccount, credentials)
            }
                .getOrElse { error ->
                    Log.e("SignInViewModel", "Could not start $providerId sign-in", error)
                    _uiState.update { it.copy(emailError = error.toUiText(R.string.error_unknown)) }
                    return@launchBusy
                }
            if (start is LoginStart.Browser) _openBrowser.send(start.url)
        }
    }

    fun submitCode() {
        val state = _uiState.value
        val current = challenge ?: return
        if (state.code.length != 6 || state.step != SignInStep.Code) return
        launchBusy {
            val result = attempt {
                authClient.verifyEmailOtp(current, state.code, state.addingAccount)
            }
                .getOrElse { error ->
                    _uiState.update { it.copy(codeError = error.toUiText()) }
                    return@launchBusy
                }
            _uiState.update { it.copy(codeError = result.toError(R.string.error_unknown)) }
            if (result == SignInResult.Success) finish()
        }
    }

    private suspend fun beginChallenge(from: SignInStep) {
        _uiState.update { it.copy(code = "", codeError = null, methodsError = null) }
        val error =
            when (val outcome = authClient.startEmailChallenge(_uiState.value.email.trim())) {
                is ChallengeOutcome.Started -> {
                    challenge = outcome.challenge
                    _uiState.update { it.copy(step = SignInStep.Code) }
                    return
                }
                ChallengeOutcome.RateLimited ->
                    UiText(R.string.error_rate_limited_less_than, listOf(1))
                ChallengeOutcome.Failed -> UiText(R.string.error_unknown)
            }
        _uiState.update {
            when (from) {
                SignInStep.Code -> it.copy(codeError = error)
                SignInStep.Methods -> it.copy(methodsError = error)
                else -> it.copy(emailError = error)
            }
        }
    }

    private fun reportPasskeyError(fromStep: Boolean, error: UiText) {
        _uiState.update {
            if (fromStep) it.copy(passkeyError = error) else it.copy(emailError = error)
        }
    }

    private suspend fun finish() {
        if (!switchToNewAccount && _uiState.value.addingAccount)
            previousAccountId?.let { session.switchTo(it) }
        _signedIn.send(Unit)
    }

    private fun launchBusy(
        method: ProviderMethod? = null,
        providerId: String? = null,
        block: suspend () -> Unit,
    ) {
        if (_uiState.value.busy) return
        _uiState.update { it.copy(busy = true, busyMethod = method, busyProviderId = providerId) }
        viewModelScope.launch {
            try {
                block()
            } finally {
                _uiState.update { it.copy(busy = false, busyMethod = null, busyProviderId = null) }
            }
        }
    }
}
