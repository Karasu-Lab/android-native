package com.karasu256.karasulab.data

import com.karasu256.karasulab.data.auth.ActiveSessionCookie
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.api.client.DeleteConsentRequest
import com.karasu256.karasulab.errors.apiCall
import com.karasu256.karasulab.errors.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthorizedAppRepository @Inject constructor(
    private val authClient: AuthClient,
    private val sessionCookie: ActiveSessionCookie,
) {
    suspend fun list(): List<AuthorizedApp> =
        apiCall { authClient.authorizedApps(sessionCookie.header()) }.map {
            AuthorizedApp(it.id, it.clientId, it.clientName, it.createdAt)
        }

    suspend fun detail(id: String): AuthorizedAppDetail {
        val response = apiCall { authClient.authorizedApp(sessionCookie.header(), id) }
        return AuthorizedAppDetail(
            id = response.id,
            clientId = response.clientId,
            clientName = response.clientName,
            logoUri = response.logoUri,
            scopes = response.scopes,
            createdAt = response.createdAt,
        )
    }

    suspend fun revoke(id: String) {
        authClient.deleteConsent(sessionCookie.header(), DeleteConsentRequest(id)).ensureSuccess()
    }
}
