package com.karasu256.accounts.pages.signin

import com.karasu256.accounts.ui.components.UiText
import com.karasu256.accounts.ui.components.auth.ProviderMethod
import com.karasu256.accounts.ui.components.auth.messageRes
import com.karasu256.auth.model.SignInResult
import com.karasu256.karasulab.R

enum class SignInStep {
    Email,
    Passkey,
    Methods,
    Code,
    SigningIn,
}

data class SignInUiState(
    val step: SignInStep = SignInStep.Email,
    val addingAccount: Boolean = false,
    val email: String = "",
    val code: String = "",
    val busy: Boolean = false,
    val busyMethod: ProviderMethod? = null,
    val busyProviderId: String? = null,
    val emailError: UiText? = null,
    val passkeyError: UiText? = null,
    val methodsError: UiText? = null,
    val codeError: UiText? = null,
)

fun SignInResult.toError(fallback: Int): UiText? =
    when (this) {
        SignInResult.Success -> null
        SignInResult.NetworkError -> UiText(R.string.error_network)
        SignInResult.AccountAlreadySignedIn -> UiText(R.string.error_account_already_signed_in)
        SignInResult.PasskeyMismatch -> UiText(R.string.error_passkey_mismatch)
        SignInResult.InvalidCode -> UiText(R.string.code_invalid)
        SignInResult.ExpiredCode -> UiText(R.string.code_expired)
        is SignInResult.Rejected -> UiText(messageRes(status, code, fallback))
        SignInResult.RateLimited -> UiText(R.string.error_rate_limited)
        SignInResult.ServerError -> UiText(R.string.error_server)
        SignInResult.Failed -> UiText(fallback)
    }
