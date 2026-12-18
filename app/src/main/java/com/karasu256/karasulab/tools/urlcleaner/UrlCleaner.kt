package com.karasu256.karasulab.tools.urlcleaner

import android.net.Uri
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal object UrlCleaner {
    data class Result(val url: String, val changed: Boolean)

    private val link = Regex("""https?://[^\s\p{Z}<>"「」『』【】（）]+""", RegexOption.IGNORE_CASE)

    private val cleaners: List<IURLCleaner> = listOf(URLCleanerXRepository)

    fun clean(text: String): Result? {
        for (match in link.findAll(text)) {
            val url =
                match.value.trimEnd('.', ',', '!', '。', '、', '！', '？', '”', '’').let {
                    if (it.endsWith(')') && '(' !in it) it.dropLast(1) else it
                }
            val parsed = url.toHttpUrlOrNull() ?: continue
            val host = parsed.host.trimEnd('.')
            val fragment = url.indexOf('#').let { if (it < 0) url.length else it }
            val query = url.indexOf('?')
            if (query !in 0 until fragment) return Result(url, false)

            val cleaner = cleaners.firstOrNull { it.matches(host) } ?: DefaultURLCleaner
            val cleaned = cleaner.clean(Uri.parse(url)).toString()
            return Result(cleaned, cleaned != url)
        }
        return null
    }
}
