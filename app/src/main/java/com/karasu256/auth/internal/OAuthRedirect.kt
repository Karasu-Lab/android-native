package com.karasu256.auth.internal

import android.net.Uri
import com.karasu256.auth.dto.OneTimeTokenRequest
import com.karasu256.karasulab.BuildConfig
import com.karasu256.utils.http.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

internal object OAuthCallback {
    private const val PATH = "/auth/app/callback"

    val url: String
        get() = "https://${BuildConfig.ACCOUNTS_HOST}$PATH"

    fun matches(uri: Uri): Boolean =
        uri.scheme == "https" &&
            uri.host?.endsWith(BuildConfig.ACCOUNTS_HOST) == true &&
            uri.path?.startsWith(
                PATH,
            ) == true

    fun error(uri: Uri): String? = uri.getQueryParameter("error")

    fun token(uri: Uri): String? = uri.getQueryParameter("token")

    fun state(uri: Uri): String? = uri.getQueryParameter("state")
}

@Singleton
internal class OAuthCallbackHub @Inject constructor() {
    private val _callbacks =
        MutableSharedFlow<Uri>(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
    val callbacks: SharedFlow<Uri> = _callbacks.asSharedFlow()

    fun deliver(uri: Uri) {
        if (OAuthCallback.matches(uri)) _callbacks.tryEmit(uri)
    }
}

@Singleton
internal class OAuthRedirect
@Inject
constructor(
    private val service: AuthService,
) {
    suspend fun exchangeToken(token: String, state: String): SessionCookie? {
        val response = service.verifyOneTimeToken(state, OneTimeTokenRequest(token))
        response.ensureSuccess()
        return SessionCookie.from(response)
    }
}
