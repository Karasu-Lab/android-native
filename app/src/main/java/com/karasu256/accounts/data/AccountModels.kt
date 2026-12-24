package com.karasu256.accounts.data

import com.karasu256.auth.model.SignInResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class Account(
    val id: String,
    val name: String?,
    val email: String,
    val emailVerified: Boolean,
    val image: String?,
    val isActive: Boolean,
) {
    val displayName: String
        get() = name?.takeIf { it.isNotBlank() } ?: email
}

data class Passkey(
    val id: String,
    val name: String?,
    val createdOn: String?,
)

data class SecuritySettings(
    val hasPassword: Boolean,
    val passkeys: List<Passkey>,
)

data class ProviderProfile(
    val name: String?,
    val email: String?,
    val accountId: String?,
    val avatarUrl: String?,
)

data class OAuthProvider(
    val id: String,
    val label: String,
    val kind: String,
    val signIn: Boolean,
    val link: Boolean,
    val backgroundColor: ProviderColors,
    val foregroundColor: ProviderColors,
    val iconUrl: String,
)

data class ProviderColors(
    val default: String,
    val dark: String,
)

data class NativeOAuthCompletion(
    val providerId: String,
    val result: SignInResult,
    val isLinking: Boolean,
)

data class AuthorizedApp(
    val id: String,
    val clientId: String,
    val clientName: String?,
    val createdAt: String,
)

data class AuthorizedAppDetail(
    val id: String,
    val clientId: String,
    val clientName: String?,
    val logoUri: String?,
    val scopes: List<String>,
    val createdAt: String,
)

@Serializable
enum class SessionPlatform {
    @SerialName("android") Android,
    @SerialName("ios") Ios,
    @SerialName("windows") Windows,
    @SerialName("macos") Macos,
    @SerialName("linux") Linux,
}

@Serializable
enum class SessionApplication {
    @SerialName("karasulab") KarasuLab,
    @SerialName("edge") Edge,
    @SerialName("firefox") Firefox,
    @SerialName("chrome") Chrome,
    @SerialName("safari") Safari,
}

@Serializable
data class SessionClient(
    val platform: SessionPlatform? = null,
    val application: SessionApplication? = null,
)

data class ActiveSession(
    val id: String,
    val token: String,
    val createdAt: String,
    val ipAddress: String?,
    val client: SessionClient,
    val current: Boolean,
)
