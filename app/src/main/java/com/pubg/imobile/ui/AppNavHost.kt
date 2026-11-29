package com.pubg.imobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pubg.imobile.ui.screens.DashboardScreen
import com.pubg.imobile.ui.screens.LogScreen
import com.pubg.imobile.ui.screens.PermissionsScreen

/** Thin extra graph kept for deep links; AppRoot owns the full one. */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    onDashboard: @Composable () -> Unit = {},
    onLog: @Composable () -> Unit = {},
    onPermissions: @Composable () -> Unit = {}
) {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) { onDashboard() }
        composable(Routes.DASHBOARD) { onDashboard() }
        composable(Routes.LOG) { onLog() }
        composable(Routes.PERMISSIONS) { onPermissions() }
    }
}
