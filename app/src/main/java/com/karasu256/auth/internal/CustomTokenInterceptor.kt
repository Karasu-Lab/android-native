package com.karasu256.auth.internal

import com.karasu256.utils.blockingIo
import com.karasu256.utils.withBearer
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

internal class CustomTokenInterceptor
@Inject
constructor(
    private val exchanger: SessionTokenExchanger,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = blockingIo { exchanger.validToken() } ?: return chain.proceed(chain.request())
        return chain.proceed(chain.request().withBearer(token))
    }
}
