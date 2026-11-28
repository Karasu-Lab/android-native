package com.karasu256.karasulab.data

data class FirebaseProjectInfo(
    val projectId: String?,
    val projectNumber: String?,
    val appId: String?,
)

data class RemoteConfig(
    val is_oauth_client_web_google_enabled: Boolean = true,
) {
    companion object {
        const val IS_OAUTH_CLIENT_WEB_GOOGLE_ENABLED: String = "is_oauth_client_web_google_enabled"
    }
}

interface FirebaseRepository {
    fun initialize()

    fun setCrashlyticsCollectionEnabled(enabled: Boolean)

    fun log(message: String)

    fun recordException(throwable: Throwable)

    fun projectInfo(): FirebaseProjectInfo?

    fun <T : Any> remoteConfigValue(key: String, defaultValue: T): T
}
