package com.karasu256.auth.credential

interface CredentialProvider {
    suspend fun requestGoogleIdToken(): String?

    suspend fun requestPasskeyAssertion(requestJson: String): String?

    suspend fun createPasskey(requestJson: String): String?
}
