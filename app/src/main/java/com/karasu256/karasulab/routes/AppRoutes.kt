package com.karasu256.karasulab.routes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.karasu256.karasulab.MainViewModel
import com.karasu256.karasulab.components.pages.landing.LandingScreen
import com.karasu256.karasulab.components.pages.loading.LoadingViewModel
import com.karasu256.karasulab.components.pages.splash.SplashScreen
import com.karasu256.karasulab.components.ui.navigation.PushPopTransitions
import com.karasu256.karasulab.theme.preloadAppFonts
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SignInScreenDestination
import com.ramcosta.composedestinations.utils.rememberDestinationsNavigator

private enum class LandingStage { New, Notifications, Account, Complete }

@Composable
fun AppRoutes(viewModel: MainViewModel, loading: LoadingViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("launch", 0) }
    var stage by remember { mutableStateOf(LandingStage.valueOf(prefs.getString("stage", null) ?: "New")) }
    fun move(next: LandingStage) {
        prefs.edit().putString("stage", next.name).apply()
        stage = next
    }
    val fonts = LocalFontFamilyResolver.current
    LaunchedEffect(fonts) { fonts.preloadAppFonts() }
    val signedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    var initialized by remember { mutableStateOf(false) }
    var laidOut by remember { mutableStateOf(false) }
    var overlay by rememberSaveable { mutableStateOf(true) }
    val first = stage == LandingStage.New && signedIn == false
    LaunchedEffect(loading) {
        loading.awaitInitialization()
        initialized = true
    }
    LaunchedEffect(signedIn) { if (signedIn == true && stage != LandingStage.Complete) move(LandingStage.Complete) }
    Box {
        if (initialized && signedIn != null) {
            Box(Modifier.fillMaxSize().onGloballyPositioned { laidOut = true }
                .then(if (overlay) Modifier.clearAndSetSemantics {} else Modifier)) {
                if (stage == LandingStage.Complete || signedIn == true) AppContent(viewModel)
                else LandingScreen(stage != LandingStage.Account, onBack = { move(LandingStage.Notifications) }) {
                    move(if (stage == LandingStage.Account) LandingStage.Complete else LandingStage.Account)
                }
            }
        }
        if (overlay) key(first) {
            SplashScreen(first, laidOut && signedIn != null) {
                if (stage == LandingStage.New) move(LandingStage.Notifications)
                overlay = false
            }
        }
        BackHandler(enabled = overlay) {}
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
