package com.karasu256.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.spec.Direction
import com.ramcosta.composedestinations.spec.NavHostGraphSpec

@Composable
fun AppNavHost(
    navGraph: NavHostGraphSpec,
    start: Direction,
    navController: NavHostController,
) {
    DestinationsNavHost(
        navGraph = navGraph,
        start = start,
        navController = navController,
        defaultTransitions = PushPopTransitions,
    )
}
