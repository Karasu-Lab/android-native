package com.karasu256.auth.dto

import com.karasu256.accounts.data.SessionClient
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class SocialSignInRequest(
    val provider: String,
    val idToken: IdTokenPayload,
)

@Serializable
data class OneTimeTokenRequest(
    val token: String,
)

@Serializable
data class OAuthLinkRequest(
    val provider: String,
    @SerialName("callbackURL") val callbackURL: String,
)

@Serializable
data class OAuthLinkResponse(
    val url: String,
    val redirect: Boolean = false,
)

@Serializable
data class IdTokenPayload(
    val token: String,
)

@Serializable
data class PasskeyVerifyRequest(
    val response: JsonElement,
)

@Serializable
data class GetSessionResponse(
    val user: SessionUser,
)

@Serializable
data class SessionUser(
    val id: String,
    val name: String? = null,
    val email: String = "",
    val emailVerified: Boolean = true,
    val image: String? = null,
)

@Serializable
data class SignInLookupResponse(
    val sso: Boolean = false,
    val hasPassword: Boolean = false,
    val hasPasskey: Boolean = false,
)

@Serializable
data class EmailChallengeRequest(
    val email: String,
)

@Serializable
data class VerifyOtpRequest(
    val otp: String,
)

@Serializable
data class SessionOverviewResponse(
    val id: String,
    val current: Boolean,
    val createdAt: String,
    val ipAddress: String? = null,
    val client: SessionClient = SessionClient(),
)

@Serializable
data class SessionEntryResponse(
    val id: String,
    val token: String,
    val createdAt: String,
    val ipAddress: String? = null,
    val userAgent: String? = null,
)

@Serializable
data class RevokeSessionRequest(
    val token: String,
)
