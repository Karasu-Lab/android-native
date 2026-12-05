package com.karasu256.karasulab

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.karasu256.accounts.pages.landing.LandingScreen
import com.karasu256.accounts.pages.loading.LoadingViewModel
import com.karasu256.navigation.AppNavHost
import com.karasu256.theme.preloadAppFonts
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SignInScreenDestination
import com.ramcosta.composedestinations.utils.rememberDestinationsNavigator

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    startup: StartupState,
    loading: LoadingViewModel = hiltViewModel(),
) {
    val stage by startup.stage.collectAsStateWithLifecycle()
    val overlay by startup.overlay.collectAsStateWithLifecycle()
    val fonts = LocalFontFamilyResolver.current
    LaunchedEffect(fonts) { fonts.preloadAppFonts() }
    val signedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    var initialized by remember { mutableStateOf(false) }
    var laidOut by remember { mutableStateOf(false) }
    val first = stage == LandingStage.New && signedIn == false
    LaunchedEffect(loading) {
        loading.awaitInitialization()
        initialized = true
    }
    LaunchedEffect(signedIn) {
        if (signedIn == true && stage != LandingStage.Complete) startup.move(LandingStage.Complete)
    }
    LaunchedEffect(first, laidOut, signedIn) {
        startup.updateSplash(SplashState(first = first, ready = laidOut && signedIn != null))
    }
    Box {
        if (initialized && signedIn != null) {
            Box(
                Modifier.fillMaxSize()
                    .onGloballyPositioned { laidOut = true }
                    .then(if (overlay) Modifier.clearAndSetSemantics {} else Modifier),
            ) {
                if (stage == LandingStage.Complete || signedIn == true) AppContent(viewModel)
                else
                    LandingScreen(
                        stage != LandingStage.Account,
                        onBack = { startup.move(LandingStage.Notifications) },
                    ) {
                        startup.move(
                            if (stage == LandingStage.Account) LandingStage.Complete
                            else LandingStage.Account,
                        )
                    }
            }
        }
        BackHandler(enabled = overlay) {}
    }
}

@Composable
private fun AppContent(viewModel: MainViewModel) {
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    val signedInAtLaunch = isSignedIn ?: return
    val start = remember {
        if (signedInAtLaunch) SettingsScreenDestination else SignInScreenDestination()
    }
    val navController = rememberNavController()
    val navigator = navController.rememberDestinationsNavigator()

    LaunchedEffect(isSignedIn) {
        when {
            isSignedIn == false &&
                navController.currentDestination?.route != SignInScreenDestination.route -> {
                navigator.navigate(SignInScreenDestination()) {
                    popUpTo(NavGraphs.root) { inclusive = true }
                }
            }
        }
    }

    AppNavHost(navGraph = NavGraphs.root, start = start, navController = navController)
}
