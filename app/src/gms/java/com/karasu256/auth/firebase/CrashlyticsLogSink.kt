package com.karasu256.auth.firebase

import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics
import com.karasu256.utils.logging.LogSink
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrashlyticsLogSink @Inject constructor() : LogSink {
    override fun log(message: String) {
        Firebase.crashlytics.log(message)
    }

    override fun recordException(throwable: Throwable) {
        Firebase.crashlytics.recordException(throwable)
    }
}
