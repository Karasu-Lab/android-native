package com.karasu256.karasulab.auth

import com.karasu256.karasulab.BuildConfig
import com.karasu256.karasulab.data.AuthRepository
import com.karasu256.karasulab.data.FirebaseRepository
import com.karasu256.karasulab.data.RemoteConfig
import com.karasu256.karasulab.data.SignInResult

sealed interface LoginStart {
    data class Browser(val url: String) : LoginStart

    data class Credential(val value: String) : LoginStart

    data class Completed(val result: SignInResult) : LoginStart

    data object Cancelled : LoginStart
}

open class ProviderLoginFlow(
    protected val authRepository: AuthRepository,
) {
    protected var completedResult: SignInResult? = null

    open suspend fun start(providerId: String, addingAccount: Boolean, credentials: CredentialProvider): LoginStart =
        LoginStart.Browser(authRepository.startOAuthSignIn(providerId, addingAccount))

    open suspend fun finish(token: String, state: String, addingAccount: Boolean): SignInResult =
        authRepository.completeSocialSignIn(token, state, addingAccount)

    protected fun complete(result: SignInResult): LoginStart {
        completedResult = result
        return LoginStart.Completed(result)
    }

    companion object {
        fun forProvider(
            providerId: String,
            authRepository: AuthRepository,
            firebaseRepository: FirebaseRepository,
            email: String? = null,
        ): ProviderLoginFlow =
            when (providerId) {
                "google" if BuildConfig.GMS_AVAILABLE &&
                    !firebaseRepository.remoteConfigValue(
                        RemoteConfig.IS_OAUTH_CLIENT_WEB_GOOGLE_ENABLED,
                        RemoteConfig().is_oauth_client_web_google_enabled,
                    ) ->
                    GoogleLoginFlow(authRepository)
                "passkey" -> PasskeyLoginFlow(authRepository, email)
                else -> ProviderLoginFlow(authRepository)
            }
    }
}

class GoogleLoginFlow(authRepository: AuthRepository) : ProviderLoginFlow(authRepository) {
    override suspend fun start(providerId: String, addingAccount: Boolean, credentials: CredentialProvider): LoginStart {
        val idToken = credentials.requestGoogleIdToken() ?: return LoginStart.Cancelled
        return LoginStart.Credential(idToken)
    }

    override suspend fun finish(token: String, state: String, addingAccount: Boolean): SignInResult =
        authRepository.signInWithGoogle(token, addingAccount)
}

class PasskeyLoginFlow(authRepository: AuthRepository, private val email: String?) : ProviderLoginFlow(authRepository) {
    override suspend fun start(providerId: String, addingAccount: Boolean, credentials: CredentialProvider): LoginStart {
        val challenge = authRepository.requestPasskeyChallenge()
        val assertion = credentials.requestPasskeyAssertion(challenge.optionsJson) ?: return LoginStart.Cancelled
        return complete(authRepository.signInWithPasskey(challenge, assertion, email, addingAccount))
    }

    override suspend fun finish(token: String, state: String, addingAccount: Boolean): SignInResult =
        checkNotNull(completedResult) { "The passkey sign-in completes in the start flow" }
}
