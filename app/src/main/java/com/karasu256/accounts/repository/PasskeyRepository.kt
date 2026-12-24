package com.karasu256.accounts.repository

import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.data.PendingPasskey
import com.karasu256.accounts.data.dto.DeletePasskeyRequest
import com.karasu256.accounts.data.dto.PasskeyRegisterOptions
import com.karasu256.accounts.data.dto.PasskeyRegisterRequest
import com.karasu256.auth.AuthClient
import com.karasu256.auth.Session
import com.karasu256.auth.credential.CredentialProvider
import com.karasu256.utils.http.ApiException
import com.karasu256.utils.http.ServerErrorCode
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.bodyString
import com.karasu256.utils.http.ensureSuccess
import com.karasu256.utils.setCookies
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import retrofit2.HttpException

@Singleton
class PasskeyRepository
@Inject
constructor(
    private val accountClient: AccountClient,
    private val authClient: AuthClient,
    private val session: Session,
    private val json: Json,
) {
    suspend fun begin(credentials: CredentialProvider): PendingPasskey? {
        val cookie = session.cookieHeader()
        val options = accountClient.generatePasskeyRegisterOptions(cookie)
        if (!options.isSuccessful) throw HttpException(options)
        val optionsJson = options.bodyString()
        val challenge = options.setCookies().joinToString("; ") { "${it.name}=${it.value}" }
        val registration = credentials.createPasskey(optionsJson) ?: return null
        val user = json.decodeFromString<PasskeyRegisterOptions>(optionsJson).user
        val defaultName = user.displayName ?: user.name.orEmpty()
        return PendingPasskey(
            defaultName,
            json.decodeFromString<JsonElement>(registration),
            "$cookie; $challenge",
        )
    }

    suspend fun complete(pending: PendingPasskey, name: String) {
        accountClient
            .verifyPasskeyRegistration(
                cookie = pending.cookieHeader,
                body = PasskeyRegisterRequest(response = pending.response, name = name),
            )
            .ensureSuccess()
    }

    suspend fun test(id: String, credentials: CredentialProvider): Boolean {
        val passkey =
            apiCall { accountClient.listPasskeys(session.cookieHeader()) }.firstOrNull {
                it.id == id
            } ?: throw ApiException(404, ServerErrorCode.PasskeyNotFound, null)
        val credentialId =
            passkey.credentialID ?: throw ApiException(404, ServerErrorCode.PasskeyNotFound, null)
        val challenge = authClient.requestPasskeyChallenge()
        val allowCredentials = buildJsonArray {
            add(
                buildJsonObject {
                    put("id", credentialId)
                    put("type", "public-key")
                },
            )
        }
        val request =
            JsonObject(
                json.parseToJsonElement(challenge.optionsJson).jsonObject +
                    ("allowCredentials" to allowCredentials),
            )
        val assertion = credentials.requestPasskeyAssertion(request.toString()) ?: return false
        authClient.verifyPasskeyAssertion(challenge, assertion)
        return true
    }

    suspend fun delete(id: String) {
        accountClient
            .deletePasskey(session.cookieHeader(), DeletePasskeyRequest(id))
            .ensureSuccess()
    }
}
