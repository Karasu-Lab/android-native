package com.karasu256.auth.firebase

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FdroidFirebaseRepository @Inject constructor() : FirebaseRepository {
    override fun initialize() = Unit

    override fun setCrashlyticsCollectionEnabled(enabled: Boolean) = Unit

    override fun projectInfo(): FirebaseProjectInfo? = null

    override fun <T : Any> remoteConfigValue(key: String, defaultValue: T): T = defaultValue
}
