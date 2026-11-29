package com.karasu256.karasulab.routes

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.karasu256.karasulab.MainViewModel
import com.karasu256.karasulab.components.pages.loading.LoadingScreen
import com.karasu256.karasulab.components.pages.splash.SplashScreen
import com.karasu256.karasulab.components.ui.navigation.PushPopTransitions
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SignInScreenDestination
import com.ramcosta.composedestinations.utils.rememberDestinationsNavigator

private enum class LaunchPhase {
    Splash,
    Loading,
    Content,
}

@Composable
fun AppRoutes(viewModel: MainViewModel) {
    var phase by rememberSaveable { mutableStateOf(LaunchPhase.Splash) }

    Crossfade(targetState = phase, label = "launch") { current ->
        when (current) {
            LaunchPhase.Splash -> SplashScreen(onFinished = { phase = LaunchPhase.Loading })
            LaunchPhase.Loading -> LoadingScreen(onFinished = { phase = LaunchPhase.Content })
            LaunchPhase.Content -> AppContent(viewModel)
        }
    }
}

@Composable
private fun AppContent(viewModel: MainViewModel) {
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    val signedInAtLaunch = isSignedIn ?: return
    val start = remember { if (signedInAtLaunch) SettingsScreenDestination else SignInScreenDestination() }
    val navController = rememberNavController()
    val navigator = navController.rememberDestinationsNavigator()

    LaunchedEffect(isSignedIn) {
        when {
            isSignedIn == false && navController.currentDestination?.route != SignInScreenDestination.route -> {
                navigator.navigate(SignInScreenDestination()) {
                    popUpTo(NavGraphs.root) { inclusive = true }
                }
            }
        }
    }

    DestinationsNavHost(
        navGraph = NavGraphs.root,
        start = start,
        navController = navController,
        defaultTransitions = PushPopTransitions,
    )
}
