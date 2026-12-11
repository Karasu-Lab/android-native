package com.karasu256.karasulab

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LandingStage {
    New,
    Notifications,
    Account,
    Complete,
}

data class SplashState(
    val first: Boolean = false,
    val ready: Boolean = false,
)

@Singleton
class StartupState @Inject constructor(@ApplicationContext context: Context) {
    private val preferences = context.getSharedPreferences("launch", 0)

    private val _stage =
        MutableStateFlow(LandingStage.valueOf(preferences.getString("stage", null) ?: "New"))
    val stage: StateFlow<LandingStage> = _stage.asStateFlow()

    private val _splash = MutableStateFlow(SplashState())
    val splash: StateFlow<SplashState> = _splash.asStateFlow()

    private val _overlay = MutableStateFlow(false)
    val overlay: StateFlow<Boolean> = _overlay.asStateFlow()

    private val _splashDrawn = MutableStateFlow(false)
    val splashDrawn: StateFlow<Boolean> = _splashDrawn.asStateFlow()

    fun move(next: LandingStage) {
        preferences.edit().putString("stage", next.name).apply()
        _stage.value = next
    }

    fun beginSplash() {
        _splash.value = SplashState()
        _splashDrawn.value = false
        _overlay.value = true
    }

    fun updateSplash(state: SplashState) {
        _splash.value = state
    }

    fun onSplashDrawn() {
        _splashDrawn.value = true
    }

    fun finishSplash() {
        if (_stage.value == LandingStage.New) move(LandingStage.Notifications)
        _overlay.value = false
    }
}
