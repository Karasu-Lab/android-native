package com.karasu256.auth.credential

import android.app.Activity
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.CreateCredentialCancellationException
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.CreateCredentialInterruptedException
import androidx.credentials.exceptions.CreateCredentialNoCreateOptionException
import androidx.credentials.exceptions.CreateCredentialProviderConfigurationException
import androidx.credentials.exceptions.CreateCredentialUnsupportedException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import androidx.credentials.exceptions.publickeycredential.CreatePublicKeyCredentialDomException
import androidx.credentials.exceptions.publickeycredential.GetPublicKeyCredentialDomException

open class BaseCredentialAuthenticator(protected val activity: Activity) : CredentialProvider {
    protected val credentialManager: CredentialManager = CredentialManager.create(activity)

    override suspend fun requestGoogleIdToken(): String? = null

    override suspend fun requestPasskeyAssertion(requestJson: String): String? {
        val credential =
            try {
                request(GetPublicKeyCredentialOption(requestJson))
            } catch (e: GetCredentialCancellationException) {
                return null
            } catch (e: GetCredentialException) {
                throw e.toPasskeyException()
            }
        if (credential !is PublicKeyCredential) throw PasskeyException(PasskeyFailure.Unexpected)
        return credential.authenticationResponseJson
    }

    override suspend fun createPasskey(requestJson: String): String? {
        val response =
            try {
                credentialManager.createCredential(
                    activity,
                    CreatePublicKeyCredentialRequest(requestJson),
                )
            } catch (e: CreateCredentialCancellationException) {
                return null
            } catch (e: CreateCredentialException) {
                throw e.toPasskeyException()
            }
        if (response !is CreatePublicKeyCredentialResponse) {
            throw PasskeyException(PasskeyFailure.Unexpected)
        }
        return response.registrationResponseJson
    }

    protected suspend fun request(option: CredentialOption): Credential =
        credentialManager.getCredential(activity, GetCredentialRequest(listOf(option))).credential

    private fun GetCredentialException.toPasskeyException(): PasskeyException {
        val failure =
            when (this) {
                is NoCredentialException -> PasskeyFailure.NoCredential
                is GetCredentialProviderConfigurationException -> PasskeyFailure.ProviderUnavailable
                is GetCredentialInterruptedException -> PasskeyFailure.Interrupted
                is GetCredentialUnsupportedException -> PasskeyFailure.Unsupported
                is GetPublicKeyCredentialDomException -> PasskeyFailure.Rejected
                else -> PasskeyFailure.Unexpected
            }
        return PasskeyException(failure, this)
    }

    private fun CreateCredentialException.toPasskeyException(): PasskeyException {
        val failure =
            when (this) {
                is CreateCredentialNoCreateOptionException -> PasskeyFailure.NoCreateOption
                is CreateCredentialProviderConfigurationException ->
                    PasskeyFailure.ProviderUnavailable
                is CreateCredentialInterruptedException -> PasskeyFailure.Interrupted
                is CreateCredentialUnsupportedException -> PasskeyFailure.Unsupported
                is CreatePublicKeyCredentialDomException -> PasskeyFailure.Rejected
                else -> PasskeyFailure.Unexpected
            }
        return PasskeyException(failure, this)
    }
}
