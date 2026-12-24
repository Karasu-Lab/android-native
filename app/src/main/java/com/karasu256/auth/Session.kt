package com.karasu256.auth

import com.karasu256.accounts.data.Account
import com.karasu256.accounts.data.ActiveSession
import com.karasu256.auth.dto.RevokeSessionRequest
import com.karasu256.auth.internal.ActiveSessionCookie
import com.karasu256.auth.internal.AuthService
import com.karasu256.auth.internal.CustomTokenAuthenticator
import com.karasu256.auth.internal.CustomTokenInterceptor
import com.karasu256.auth.internal.SessionCookie
import com.karasu256.auth.internal.SessionTokenExchanger
import com.karasu256.auth.internal.local.AccountEntity
import com.karasu256.auth.internal.local.SessionStore
import com.karasu256.auth.internal.local.requireAccount
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.ensureSuccess
import com.karasu256.utils.logging.Log
import dagger.Lazy
import java.net.URLDecoder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient

@Singleton
class Session
@Inject
internal constructor(
    private val service: AuthService,
    private val store: SessionStore,
    private val exchanger: SessionTokenExchanger,
    private val sessionCookie: ActiveSessionCookie,
    private val interceptor: Lazy<CustomTokenInterceptor>,
    private val authenticator: Lazy<CustomTokenAuthenticator>,
) {
    val isSignedIn: Flow<Boolean> = store.token.map { it != null }.distinctUntilChanged()

    val accounts: Flow<List<Account>> = store.accounts.map { list -> list.map { it.toAccount() } }

    val activeAccount: Flow<Account?> = store.activeAccount.map { it?.toAccount() }

    suspend fun activeAccountId(): String? = store.currentAccount()?.id

    suspend fun requireAccountId(): String = store.requireAccount().id

    suspend fun updateProfile(id: String, name: String?, image: String?) =
        store.updateProfile(id, name, image)

    suspend fun cookieHeader(): String = sessionCookie.header()

    suspend fun refreshToken() {
        exchanger.reexchange(staleToken = null)
    }

    fun authenticate(builder: OkHttpClient.Builder): OkHttpClient.Builder =
        builder.addInterceptor(interceptor.get()).authenticator(authenticator.get())

    suspend fun ensureActiveAccount() {
        val token = store.currentToken() ?: return
        if (store.currentAccount() != null) return
        val cookie =
            SessionCookie(
                token.sessionCookieName,
                token.sessionCookieValue,
                token.sessionExpiresAtMs,
            )
        if (exchanger.exchange(cookie) == null) store.clearActive()
    }

    suspend fun switchTo(id: String): Boolean {
        val account = store.account(id) ?: return false
        val cookie =
            SessionCookie(
                account.sessionCookieName,
                account.sessionCookieValue,
                account.sessionExpiresAtMs,
            )
        if (exchanger.exchange(cookie) != null) return true
        store.removeAccount(id)
        return false
    }

    suspend fun remove(id: String) {
        val account = store.account(id) ?: return
        revoke(account)
        if (!account.isActive) {
            store.removeAccount(id)
            return
        }
        store.clearActive()
        for (next in store.allAccounts()) {
            if (switchTo(next.id)) return
        }
    }

    suspend fun signOutActive() {
        val id = activeAccountId() ?: return
        remove(id)
    }

    suspend fun signOutAll() {
        store.allAccounts().forEach { revoke(it) }
        store.clear()
    }

    suspend fun activeSessions(): List<ActiveSession> {
        val cookie = sessionCookie.header()
        val tokens = apiCall { service.listSessions(cookie) }.associateBy { it.id }
        return apiCall { service.sessionOverviews(cookie) }
            .mapNotNull { overview ->
                val entry = tokens[overview.id] ?: return@mapNotNull null
                ActiveSession(
                    id = overview.id,
                    token = entry.token,
                    createdAt = overview.createdAt,
                    ipAddress = overview.ipAddress,
                    client = overview.client,
                    current = overview.current,
                )
            }
    }

    suspend fun revokeSession(session: ActiveSession): Boolean {
        if (isCurrent(session.token)) return false
        service
            .revokeSession(sessionCookie.header(), RevokeSessionRequest(session.token))
            .ensureSuccess()
        return true
    }

    private suspend fun isCurrent(token: String): Boolean {
        val currentToken =
            withContext(Dispatchers.IO) {
                    URLDecoder.decode(sessionCookie.value(), "UTF-8")
                }
                .substringBefore('.')
        return token == currentToken
    }

    private suspend fun revoke(account: AccountEntity) {
        try {
            val cookie =
                SessionCookie(
                    account.sessionCookieName,
                    account.sessionCookieValue,
                    account.sessionExpiresAtMs,
                )
            service.signOut(cookie.toHeader()).also {
                it.body()?.close()
                it.errorBody()?.close()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("AccountRepository", "Could not revoke the session of ${account.id}", e)
        }
    }

    private fun AccountEntity.toAccount() =
        Account(
            id = id,
            name = name,
            email = email,
            emailVerified = emailVerified,
            image = image,
            isActive = isActive,
        )
}
