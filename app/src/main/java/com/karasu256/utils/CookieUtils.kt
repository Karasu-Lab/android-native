package com.karasu256.utils

import okhttp3.Cookie
import retrofit2.Response

fun Response<*>.cookieHeader(): String =
    setCookies()
        .filter { it.value.isNotEmpty() }
        .associateBy { it.name }
        .values
        .joinToString("; ") { "${it.name}=${it.value}" }

fun String.withoutCookieDomain(): String =
    replace(Regex(";\\s*Domain=[^;]*", RegexOption.IGNORE_CASE), "")

fun Response<*>.setCookies(): List<Cookie> {
    val url = raw().request.url
    return headers().values("Set-Cookie").mapNotNull { header ->
        Cookie.parse(url, header) ?: Cookie.parse(url, header.withoutCookieDomain())
    }
}
