package com.karasu256.accounts.repository

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class DeveloperOptionsStore
@Inject
constructor(
    @ApplicationContext context: Context,
) {
    private val settings: Settings =
        SharedPreferencesSettings.Factory(context).create("developer_options")

    private val _enabled = MutableStateFlow(settings.getBoolean(ENABLED_KEY, false))
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun setEnabled(enabled: Boolean) {
        settings.putBoolean(ENABLED_KEY, enabled)
        _enabled.value = enabled
    }

    companion object {
        private const val ENABLED_KEY = "enabled"
    }
}
