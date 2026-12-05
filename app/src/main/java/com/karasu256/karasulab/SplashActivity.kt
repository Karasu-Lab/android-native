package com.karasu256.karasulab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karasu256.theme.AppTheme
import com.karasu256.theme.ThemePreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : ComponentActivity() {
    @Inject
    lateinit var startup: StartupState

    @Inject
    lateinit var themePreferences: ThemePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!startup.overlay.value) {
            close()
            return
        }
        enableEdgeToEdge()
        setContent {
            AppTheme(containerStyle = themePreferences.style.collectAsStateWithLifecycle().value) {
                val splash by startup.splash.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    withFrameNanos {}
                    startup.onSplashDrawn()
                }
                key(splash.first) {
                    SplashScreen(splash.first, splash.ready) {
                        startup.finishSplash()
                        close()
                    }
                }
                BackHandler {}
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun close() {
        finish()
        overridePendingTransition(0, 0)
    }
}
