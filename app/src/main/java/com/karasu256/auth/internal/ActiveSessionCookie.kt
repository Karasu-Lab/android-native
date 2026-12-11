package com.karasu256.auth.internal

import com.karasu256.auth.internal.local.SessionStore
import com.karasu256.auth.internal.local.requireToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ActiveSessionCookie
@Inject
constructor(
    private val store: SessionStore,
) {
    suspend fun header(): String = cookie().toHeader()

    suspend fun value(): String = cookie().value

    private suspend fun cookie(): SessionCookie {
        val token = store.requireToken()
        return SessionCookie(
            token.sessionCookieName,
            token.sessionCookieValue,
            token.sessionExpiresAtMs,
        )
    }
}
