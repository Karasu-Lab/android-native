package com.karasu256.karasulab.api

interface CredentialProvider {
    suspend fun requestGoogleIdToken(): String?

    suspend fun requestPasskeyAssertion(requestJson: String): String?

    suspend fun createPasskey(requestJson: String): String?
}
