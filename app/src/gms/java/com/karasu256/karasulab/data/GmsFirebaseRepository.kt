package com.karasu256.karasulab.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue
import com.google.firebase.remoteconfig.remoteConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

@Singleton
class GmsFirebaseRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
) : FirebaseRepository {
    override fun initialize() {
        FirebaseApp.initializeApp(context)
        FirebaseAuth.getInstance()
        FirebaseCrashlytics.getInstance()
        FirebaseAnalytics.getInstance(context)
        Firebase.remoteConfig.fetchAndActivate()
    }

    override fun setCrashlyticsCollectionEnabled(enabled: Boolean) {
        Firebase.crashlytics.isCrashlyticsCollectionEnabled = enabled
    }

    override fun log(message: String) {
        Firebase.crashlytics.log(message)
    }

    override fun recordException(throwable: Throwable) {
        Firebase.crashlytics.recordException(throwable)
    }

    override fun projectInfo(): FirebaseProjectInfo? =
        runCatching { FirebaseApp.getInstance().options }.getOrNull()?.let { options ->
            FirebaseProjectInfo(
                projectId = options.projectId,
                projectNumber = options.gcmSenderId,
                appId = options.applicationId,
            )
        }

    override fun <T : Any> remoteConfigValue(key: String, defaultValue: T): T {
        val value = Firebase.remoteConfig.getValue(key)
        if (value.source == FirebaseRemoteConfigValue.VALUE_SOURCE_STATIC) return defaultValue
        val raw = value.asString()
        if (raw.isBlank()) return defaultValue
        @Suppress("UNCHECKED_CAST")
        return json.decodeFromString(serializer(defaultValue::class.java), raw) as T
    }
}
