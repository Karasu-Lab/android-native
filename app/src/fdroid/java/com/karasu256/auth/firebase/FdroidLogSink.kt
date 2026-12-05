package com.karasu256.auth.firebase

import com.karasu256.utils.logging.LogSink
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FdroidLogSink @Inject constructor() : LogSink {
    override fun log(message: String) = Unit

    override fun recordException(throwable: Throwable) = Unit
}
