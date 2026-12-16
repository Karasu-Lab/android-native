package com.karasu256.karasulab

import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.karasu256.auth.OAuthClient
import com.karasu256.karasulab.ui.AppSurface
import com.karasu256.theme.ThemeRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @Inject lateinit var oauthClient: OAuthClient

    @Inject lateinit var themeRepository: ThemeRepository

    @Inject lateinit var startup: StartupState

    override fun onCreate(savedInstanceState: Bundle?) {
        val systemSplash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dispatchOAuthCallback(intent)
        if (savedInstanceState == null) startup.beginSplash()
        systemSplash.setKeepOnScreenCondition {
            startup.overlay.value && !startup.splashDrawn.value
        }
        setContent {
            AppSurface(themeRepository) {
                MainScreen(viewModel, startup)
            }
        }
        if (savedInstanceState == null) {
            startActivity(
                Intent(this, SplashActivity::class.java),
                ActivityOptions.makeCustomAnimation(this, 0, 0).toBundle(),
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchOAuthCallback(intent)
    }

    private fun dispatchOAuthCallback(intent: Intent?) {
        val uri = intent?.data ?: return
        intent.data = null
        if (oauthClient.isNativeCallback(uri.toString())) {
            viewModel.onOAuthCallback(uri.toString())
        } else {
            oauthClient.deliverRedirect(uri)
        }
    }
}
