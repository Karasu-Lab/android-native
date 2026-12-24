package com.karasu256.accounts.ui.components.auth

import com.karasu256.accounts.ui.components.UiText
import com.karasu256.auth.credential.PasskeyException
import com.karasu256.auth.credential.PasskeyFailure
import com.karasu256.karasulab.R
import com.karasu256.utils.http.ApiException
import com.karasu256.utils.http.toApiException
import java.io.IOException
import retrofit2.HttpException

/** Maps a failure to the message that names its cause, so no case collapses into a generic one. */
fun Throwable.toCauseUiText(fallback: Int = R.string.error_unknown): UiText =
    when (this) {
        is IOException -> UiText(R.string.error_network)
        is PasskeyException -> UiText(failure.messageRes())
        is HttpException -> toApiException().toCauseUiText(fallback)
        is ApiException -> serverUiText(status, detail, fallback)
        else -> UiText(fallback)
    }

/** Shows the message the server sent, and falls back to the status when it sent none. */
fun serverUiText(status: Int, detail: String?, fallback: Int): UiText =
    if (detail != null) UiText(R.string.error_server_message, listOf(detail))
    else UiText(statusMessageRes(status, fallback))

fun PasskeyFailure.messageRes(): Int =
    when (this) {
        PasskeyFailure.NoCredential -> R.string.error_passkey_no_credential
        PasskeyFailure.NoCreateOption -> R.string.error_passkey_no_create_option
        PasskeyFailure.ProviderUnavailable -> R.string.error_passkey_provider_unavailable
        PasskeyFailure.Interrupted -> R.string.error_passkey_interrupted
        PasskeyFailure.Unsupported -> R.string.error_passkey_unsupported
        PasskeyFailure.Rejected -> R.string.error_passkey_rejected
        PasskeyFailure.NotRegistered -> R.string.error_passkey_not_found
        PasskeyFailure.Unexpected -> R.string.error_passkey_unexpected
    }

private fun statusMessageRes(status: Int, fallback: Int): Int =
    when (status) {
        401 -> R.string.error_session_expired
        403 -> R.string.error_forbidden
        404 -> R.string.error_not_found
        429 -> R.string.error_rate_limited
        in 500..599 -> R.string.error_server
        else -> fallback
    }
