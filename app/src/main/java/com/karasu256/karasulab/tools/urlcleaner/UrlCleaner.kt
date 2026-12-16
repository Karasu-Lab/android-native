package com.karasu256.karasulab.tools.urlcleaner

import android.net.Uri
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal object UrlCleaner {
    data class Result(val url: String, val changed: Boolean)

    private val link = Regex("""https?://[^\s\p{Z}<>"「」『』【】（）]+""", RegexOption.IGNORE_CASE)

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

            // Preserve the original encoding, parameter order, duplicates and fragment.
            val fields = url.substring(query + 1, fragment).split('&')
            val retained = fields.filterNot {
                val key = Uri.decode(it.substringBefore('=')).lowercase()
                isTrackingParameter(host, key)
            }
            if (retained.size == fields.size) return Result(url, false)
            val remaining = retained.joinToString("&")
            val cleaned =
                url.take(query) +
                    (if (remaining.isEmpty()) "" else "?" + remaining) +
                    url.substring(fragment)
            return Result(cleaned, true)
        }
        return null
    }

    private fun isTrackingParameter(host: String, key: String): Boolean {
        fun matches(domain: String) = host == domain || host.endsWith(".$domain")
        return when {
            key.startsWith("utm_") || key == "fbclid" || key == "gclid" || key == "msclkid" -> true
            matches("youtube.com") || matches("youtu.be") -> key == "si" || key == "feature"
            matches("x.com") || matches("twitter.com") -> key == "s" || key == "t"
            matches("instagram.com") -> key == "igsh" || key == "igshid"
            matches("spotify.com") -> key == "si"
            else -> false
        }
    }
}
