package com.karasu256.karasulab.tools.urlcleaner

import android.net.Uri

internal interface IURLCleaner {
    fun hosts(): List<String>

    fun matches(host: String): Boolean {
        val lowerHost = host.lowercase()
        return hosts().any { lowerHost == it || lowerHost.endsWith(".$it") }
    }

    fun clean(uri: Uri): Uri
}

internal fun Uri.withoutQueryParameters(shouldRemove: (String) -> Boolean): Uri {
    val builder = buildUpon().clearQuery()
    for (name in queryParameterNames) {
        if (shouldRemove(name)) continue
        for (value in getQueryParameters(name)) builder.appendQueryParameter(name, value)
    }
    return builder.build()
}
