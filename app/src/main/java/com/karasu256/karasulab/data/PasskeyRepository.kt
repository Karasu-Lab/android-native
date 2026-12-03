package com.karasu256.karasulab.data

import com.karasu256.karasulab.api.CredentialProvider
import com.karasu256.karasulab.data.auth.ActiveSessionCookie
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.api.client.DeletePasskeyRequest
import com.karasu256.karasulab.api.client.PasskeyRegisterOptions
import com.karasu256.karasulab.api.client.PasskeyRegisterRequest
import com.karasu256.karasulab.api.client.PasskeyVerifyRequest
import com.karasu256.karasulab.errors.bodyString
import com.karasu256.karasulab.errors.ensureSuccess
import com.karasu256.karasulab.data.remote.SessionCookie
import com.karasu256.karasulab.data.remote.cookieHeader
import com.karasu256.karasulab.data.remote.setCookies
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

data class PendingPasskey(
    val defaultName: String,
    val response: JsonElement,
    val cookieHeader: String,
)

@Singleton
class PasskeyRepository @Inject constructor(
    private val authClient: AuthClient,
    private val sessionCookie: ActiveSessionCookie,
    private val json: Json,
) {
    suspend fun begin(credentials: CredentialProvider): PendingPasskey? {
        val session = sessionCookie.header()
        val options = authClient.generatePasskeyRegisterOptions(session)
        if (!options.isSuccessful) throw HttpException(options)
        val optionsJson = options.bodyString()
        val challenge = options.setCookies().joinToString("; ") { "${it.name}=${it.value}" }
        val registration = credentials.createPasskey(optionsJson) ?: return null
        val user = json.decodeFromString<PasskeyRegisterOptions>(optionsJson).user
        val defaultName = user.displayName ?: user.name.orEmpty()
        return PendingPasskey(
            defaultName,
            json.decodeFromString<JsonElement>(registration),
            "$session; $challenge"
        )
    }

    suspend fun complete(pending: PendingPasskey, name: String) {
        authClient.verifyPasskeyRegistration(
            cookie = pending.cookieHeader,
            body = PasskeyRegisterRequest(response = pending.response, name = name),
        ).ensureSuccess()
    }

    /**
     * Verifies one passkey through the sign-in endpoints. The session the verification creates is
     * signed out right away, so the accounts on this device stay as they were.
     *
     * Returns false when the user cancelled before signing.
     */
    suspend fun test(id: String, credentials: CredentialProvider): Boolean {
        val credentialId = checkNotNull(authClient.listPasskeys(sessionCookie.header()).first { it.id == id }.credentialID)
        val options = authClient.generatePasskeyAuthenticateOptions()
        if (!options.isSuccessful) throw HttpException(options)
        val allowCredentials = buildJsonArray {
            add(buildJsonObject {
                put("id", credentialId)
                put("type", "public-key")
            })
        }
        val request = JsonObject(json.parseToJsonElement(options.bodyString()).jsonObject + ("allowCredentials" to allowCredentials))
        val assertion = credentials.requestPasskeyAssertion(request.toString()) ?: return false
        val response = authClient.verifyPasskeyAuthentication(
            cookie = options.cookieHeader(),
            body = PasskeyVerifyRequest(json.parseToJsonElement(assertion)),
        )
        val created = SessionCookie.from(response)
        response.ensureSuccess()
        authClient.signOut(checkNotNull(created).toHeader()).ensureSuccess()
        return true
    }

    suspend fun delete(id: String) {
        authClient.deletePasskey(sessionCookie.header(), DeletePasskeyRequest(id)).ensureSuccess()
    }
}
