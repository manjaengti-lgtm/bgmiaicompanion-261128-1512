package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

@Composable
fun AppNavHost(
    viewModel: MainViewModel,
    startRoute: String,
    onRequestCapture: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val navController = rememberNavController()
    val notice by viewModel.notice.collectAsState()

    Box(Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = startRoute) {

            composable(Routes.ONBOARDING) {
                OnboardingScreen(viewModel) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            }

            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onRequestCapture = onRequestCapture,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }

            composable(Routes.MODELS) {
                ModelsScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.DETECTION) {
                DetectionScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.PERFORMANCE) {
                PerformanceScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.PANEL) {
                PanelScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenOverlaySettings = onOpenOverlaySettings
                )
            }

            composable(Routes.AIM) {
                AimScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.RECORDER) {
                RecorderScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.DASHBOARD) {
                DashboardScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.PERMISSIONS) {
                PermissionsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenOverlaySettings = onOpenOverlaySettings,
                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onRequestCapture = onRequestCapture
                )
            }

            composable(Routes.LOG) {
                LogScreen(viewModel) { navController.popBackStack() }
            }

            composable(Routes.ABOUT) {
                AboutScreen(viewModel) { navController.popBackStack() }
            }
        }

        val current = notice
        if (current != null) {
            LaunchedEffect(current) {
                delay(2600)
                viewModel.consumeNotice()
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(18.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    current,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}
