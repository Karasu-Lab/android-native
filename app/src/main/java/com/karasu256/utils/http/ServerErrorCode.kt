package com.karasu256.utils.http

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ServerErrorCode {
    @SerialName("CHALLENGE_NOT_FOUND") ChallengeNotFound,
    @SerialName("PASSKEY_NOT_FOUND") PasskeyNotFound,
    @SerialName("AUTHENTICATION_FAILED") AuthenticationFailed,
    @SerialName("FAILED_TO_VERIFY_REGISTRATION") FailedToVerifyRegistration,
    @SerialName("account_already_signed_in") AccountAlreadySignedIn,
    @SerialName("INVALID_PASSWORD") InvalidPassword,
    @SerialName("PASSWORD_TOO_SHORT") PasswordTooShort,
    @SerialName("INVALID_OTP") InvalidOtp,
}
