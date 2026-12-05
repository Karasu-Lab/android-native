package com.karasu256.auth.flow

import com.karasu256.auth.AuthClient
import com.karasu256.auth.OAuthClient
import com.karasu256.auth.credential.CredentialProvider
import com.karasu256.auth.firebase.FirebaseRepository
import com.karasu256.auth.firebase.RemoteConfig
import com.karasu256.auth.model.SignInResult
import com.karasu256.karasulab.BuildConfig

sealed interface LoginStart {
    data class Browser(val url: String) : LoginStart

    data class Credential(val value: String) : LoginStart

    data class Completed(val result: SignInResult) : LoginStart

    data object Cancelled : LoginStart
}

open class ProviderLoginFlow(
    protected val oauthClient: OAuthClient,
) {
    protected var completedResult: SignInResult? = null

    open suspend fun start(
        providerId: String,
        addingAccount: Boolean,
        credentials: CredentialProvider,
    ): LoginStart = LoginStart.Browser(oauthClient.startSignIn(providerId, addingAccount))

    open suspend fun finish(token: String, state: String, addingAccount: Boolean): SignInResult =
        oauthClient.completeSocialSignIn(token, state, addingAccount)

    protected fun complete(result: SignInResult): LoginStart {
        completedResult = result
        return LoginStart.Completed(result)
    }

    companion object {
        fun forProvider(
            providerId: String,
            authClient: AuthClient,
            oauthClient: OAuthClient,
            firebaseRepository: FirebaseRepository,
            email: String? = null,
        ): ProviderLoginFlow =
            when (providerId) {
                "google" if
                    BuildConfig.GMS_AVAILABLE &&
                        !firebaseRepository.remoteConfigValue(
                            RemoteConfig.IS_OAUTH_CLIENT_WEB_GOOGLE_ENABLED,
                            RemoteConfig().is_oauth_client_web_google_enabled,
                        )
                 -> GoogleLoginFlow(authClient, oauthClient)
                "passkey" -> PasskeyLoginFlow(authClient, oauthClient, email)
                else -> ProviderLoginFlow(oauthClient)
            }
    }
}

class GoogleLoginFlow(private val authClient: AuthClient, oauthClient: OAuthClient) :
    ProviderLoginFlow(oauthClient) {
    override suspend fun start(
        providerId: String,
        addingAccount: Boolean,
        credentials: CredentialProvider,
    ): LoginStart {
        val idToken = credentials.requestGoogleIdToken() ?: return LoginStart.Cancelled
        return LoginStart.Credential(idToken)
    }

    override suspend fun finish(
        token: String,
        state: String,
        addingAccount: Boolean,
    ): SignInResult = authClient.signInWithGoogle(token, addingAccount)
}

class PasskeyLoginFlow(
    private val authClient: AuthClient,
    oauthClient: OAuthClient,
    private val email: String?,
) : ProviderLoginFlow(oauthClient) {
    override suspend fun start(
        providerId: String,
        addingAccount: Boolean,
        credentials: CredentialProvider,
    ): LoginStart {
        val challenge = authClient.requestPasskeyChallenge()
        val assertion =
            credentials.requestPasskeyAssertion(challenge.optionsJson)
                ?: return LoginStart.Cancelled
        return complete(authClient.signInWithPasskey(challenge, assertion, email, addingAccount))
    }

    override suspend fun finish(
        token: String,
        state: String,
        addingAccount: Boolean,
    ): SignInResult =
        checkNotNull(completedResult) { "The passkey sign-in completes in the start flow" }
}
