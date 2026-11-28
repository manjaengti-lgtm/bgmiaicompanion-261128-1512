package com.pubg.imobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pubg.imobile.ui.screens.AboutScreen
import com.pubg.imobile.ui.screens.AimRecoilScreen
import com.pubg.imobile.ui.screens.DashboardScreen
import com.pubg.imobile.ui.screens.DetectionScreen
import com.pubg.imobile.ui.screens.HomeScreen
import com.pubg.imobile.ui.screens.LogScreen
import com.pubg.imobile.ui.screens.ModelsScreen
import com.pubg.imobile.ui.screens.OnboardingScreen
import com.pubg.imobile.ui.screens.PanelSettingsScreen
import com.pubg.imobile.ui.screens.PerformanceScreen
import com.pubg.imobile.ui.screens.PermissionsScreen
import com.pubg.imobile.ui.screens.SprayRecorderScreen

@Composable
fun AppNavHost(
    viewModel: MainViewModel,
    startRoute: String,
    onRequestCapture: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val nav: NavHostController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    NavHost(navController = nav, startDestination = startRoute) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    viewModel.completeOnboarding()
                    nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                },
                onOpenPermissions = { nav.navigate(Routes.PERMISSIONS) }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onNavigate = { route -> nav.navigate(route) },
                onRequestCapture = onRequestCapture
            )
        }
        composable(Routes.MODELS) {
            ModelsScreen(viewModel = viewModel, onBack = { nav.popBackStack() })
        }
        composable(Routes.DETECTION) {
            DetectionScreen(settings = settings, viewModel = viewModel, onBack = { nav.popBackStack() })
        }
        composable(Routes.PERFORMANCE) {
            PerformanceScreen(settings = settings, viewModel = viewModel, onBack = { nav.popBackStack() })
        }
        composable(Routes.PANEL) {
            PanelSettingsScreen(settings = settings, viewModel = viewModel, onBack = { nav.popBackStack() })
        }
        composable(Routes.AIM) {
            AimRecoilScreen(
                settings = settings,
                viewModel = viewModel,
                onBack = { nav.popBackStack() },
                onOpenRecorder = { nav.navigate(Routes.RECORDER) }
            )
        }
        composable(Routes.RECORDER) {
            SprayRecorderScreen(
                settings = settings,
                viewModel = viewModel,
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                settings = settings,
                viewModel = viewModel,
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                viewModel = viewModel,
                onBack = { nav.popBackStack() },
                onOpenOverlaySettings = onOpenOverlaySettings,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onOpenBatterySettings = onOpenBatterySettings,
                onRequestCapture = onRequestCapture
            )
        }
        composable(Routes.LOG) {
            LogScreen(viewModel = viewModel, onBack = { nav.popBackStack() })
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { nav.popBackStack() })
        }
    }
}
