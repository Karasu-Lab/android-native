package com.karasu256.karasulab.tools.urlcleaner

import android.net.Uri

internal object URLCleanerXRepository : IURLCleaner {
    override fun hosts() = listOf("x.com")

    override fun clean(uri: Uri) = uri.withoutQueryParameters { it == "a" || it == "s" }
}
