package com.karasu256.auth.internal

import com.karasu256.karasulab.BuildConfig
import com.karasu256.utils.setCookies
import retrofit2.Response

internal data class SessionCookie(
    val name: String,
    val value: String,
    val expiresAtMillis: Long,
) {
    fun toHeader(): String = "$name=$value"

    companion object {
        fun from(response: Response<*>): SessionCookie? =
            response
                .setCookies()
                .firstOrNull {
                    it.name.endsWith("${BuildConfig.COOKIE_PREFIX}.session_token") &&
                        it.value.isNotEmpty()
                }
                ?.let { SessionCookie(it.name, it.value, it.expiresAt) }
    }
}
