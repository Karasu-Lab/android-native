package com.karasu256.accounts.repository

import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.data.AuthorizedApp
import com.karasu256.accounts.data.AuthorizedAppDetail
import com.karasu256.accounts.data.dto.DeleteConsentRequest
import com.karasu256.auth.Session
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthorizedAppRepository
@Inject
constructor(
    private val accountClient: AccountClient,
    private val session: Session,
) {
    suspend fun list(): List<AuthorizedApp> = apiCall {
        accountClient.authorizedApps(session.cookieHeader())
    }
        .map {
            AuthorizedApp(it.id, it.clientId, it.clientName, it.createdAt)
        }

    suspend fun detail(id: String): AuthorizedAppDetail {
        val response = apiCall { accountClient.authorizedApp(session.cookieHeader(), id) }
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
        accountClient
            .deleteConsent(session.cookieHeader(), DeleteConsentRequest(id))
            .ensureSuccess()
    }
}
