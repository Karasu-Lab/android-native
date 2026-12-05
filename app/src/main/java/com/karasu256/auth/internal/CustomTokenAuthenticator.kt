package com.karasu256.auth.internal

import com.karasu256.utils.blockingIo
import com.karasu256.utils.withBearer
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

internal class CustomTokenAuthenticator @Inject constructor(
    private val exchanger: SessionTokenExchanger,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null
        val staleToken = response.request.header("Authorization")?.removePrefix("Bearer ")
        val token = blockingIo { exchanger.reexchange(staleToken) } ?: return null
        return response.request.withBearer(token)
    }
}
