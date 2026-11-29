package com.karasu256.karasulab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.karasu256.karasulab.components.ui.theme.AppTheme
import com.karasu256.karasulab.data.auth.NativeOAuthCallbackUri
import com.karasu256.karasulab.data.auth.OAuthCallbackHub
import com.karasu256.karasulab.routes.AppRoutes
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @Inject
    lateinit var oauthCallbackHub: OAuthCallbackHub

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dispatchOAuthCallback(intent)
        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppRoutes(viewModel)
                }
            }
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
        if (NativeOAuthCallbackUri.parse(uri.toString()) != null) {
            viewModel.onOAuthCallback(uri.toString())
        } else {
            oauthCallbackHub.deliver(uri)
        }
    }
}
