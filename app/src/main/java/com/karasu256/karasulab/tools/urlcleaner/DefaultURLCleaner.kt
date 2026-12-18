package com.karasu256.karasulab.tools.urlcleaner

import android.net.Uri

internal object DefaultURLCleaner : IURLCleaner {
    override fun hosts() = emptyList<String>()

    override fun clean(uri: Uri): Uri = uri.buildUpon().clearQuery().build()
}
