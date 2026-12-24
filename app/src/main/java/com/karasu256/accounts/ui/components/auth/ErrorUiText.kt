package com.karasu256.accounts.ui.components.auth

import com.karasu256.accounts.ui.components.UiText
import com.karasu256.auth.credential.PasskeyException
import com.karasu256.auth.credential.PasskeyFailure
import com.karasu256.karasulab.R
import com.karasu256.utils.http.ApiException
import com.karasu256.utils.http.ServerErrorCode
import com.karasu256.utils.http.toApiException
import java.io.IOException
import retrofit2.HttpException

/** Maps a failure to the message that names its cause, so no case collapses into a generic one. */
fun Throwable.toCauseUiText(fallback: Int = R.string.error_unknown): UiText =
    when (this) {
        is IOException -> UiText(R.string.error_network)
        is PasskeyException -> UiText(failure.messageRes())
        is HttpException -> toApiException().toCauseUiText(fallback)
        is ApiException -> UiText(messageRes(status, code, fallback))
        else -> UiText(fallback)
    }

fun PasskeyFailure.messageRes(): Int =
    when (this) {
        PasskeyFailure.NoCredential -> R.string.error_passkey_no_credential
        PasskeyFailure.NoCreateOption -> R.string.error_passkey_no_create_option
        PasskeyFailure.ProviderUnavailable -> R.string.error_passkey_provider_unavailable
        PasskeyFailure.Interrupted -> R.string.error_passkey_interrupted
        PasskeyFailure.Unsupported -> R.string.error_passkey_unsupported
        PasskeyFailure.Rejected -> R.string.error_passkey_rejected
        PasskeyFailure.Unexpected -> R.string.error_passkey_unexpected
    }

fun messageRes(status: Int, code: ServerErrorCode?, fallback: Int): Int =
    when (code) {
        ServerErrorCode.ChallengeNotFound -> R.string.error_passkey_challenge_expired
        ServerErrorCode.PasskeyNotFound -> R.string.error_passkey_not_found
        ServerErrorCode.AuthenticationFailed,
        ServerErrorCode.FailedToVerifyRegistration -> R.string.error_passkey_verification_failed
        ServerErrorCode.AccountAlreadySignedIn -> R.string.error_account_already_signed_in
        ServerErrorCode.InvalidPassword -> R.string.security_wrong_password
        ServerErrorCode.PasswordTooShort -> R.string.security_weak_password
        ServerErrorCode.InvalidOtp -> R.string.code_invalid
        null ->
            when (status) {
                401 -> R.string.error_session_expired
                403 -> R.string.error_forbidden
                404 -> R.string.error_not_found
                429 -> R.string.error_rate_limited
                in 500..599 -> R.string.error_server
                else -> fallback
            }
    }
