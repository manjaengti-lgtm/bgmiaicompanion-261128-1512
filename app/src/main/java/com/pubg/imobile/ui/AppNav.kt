package com.pubg.imobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pubg.imobile.ui.screens.AboutScreen
import com.pubg.imobile.ui.screens.AimScreen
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

data class AppActions(
    val startAi: () -> Unit,
    val stopAi: () -> Unit,
    val openGame: () -> Unit,
    val askNotification: () -> Unit,
    val gameInstalled: () -> Boolean,
    val overlayGranted: () -> Boolean
)

@Composable
fun AppRoot(vm: CompanionViewModel, actions: AppActions, startAtOnboarding: Boolean) {
    val nav = rememberNavController()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val state by vm.engine.collectAsStateWithLifecycle()
    val events by vm.events.collectAsStateWithLifecycle()
    val banner by vm.banner.collectAsStateWithLifecycle()

    val back: () -> Unit = { nav.popBackStack() }
    val update: ((com.pubg.imobile.model.AppSettings) -> com.pubg.imobile.model.AppSettings) -> Unit =
        { block -> vm.update(block) }

    NavHost(
        navController = nav,
        startDestination = if (startAtOnboarding) Routes.ONBOARDING else Routes.HOME
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onAccept = {
                vm.update { it.copy(onboardingDone = true) }
                nav.navigate(Routes.PERMISSIONS) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                settings = settings,
                state = state,
                banner = banner,
                gameInstalled = actions.gameInstalled(),
                overlayGranted = actions.overlayGranted(),
                onStart = actions.startAi,
                onStop = actions.stopAi,
                onOpenGame = actions.openGame,
                onToggleMaster = { value -> vm.update { it.copy(masterEnabled = value) } },
                onNavigate = { route -> nav.navigate(route) }
            )
        }
        composable(Routes.DETECTION) {
            DetectionScreen(settings, update, back)
        }
        composable(Routes.PERFORMANCE) {
            PerformanceScreen(settings, state, update, back)
        }
        composable(Routes.AIM) {
            AimScreen(
                settings = settings,
                onUpdate = update,
                onBack = back,
                onOpenRecorder = { nav.navigate(Routes.RECORDER) }
            )
        }
        // The Aim page may ask for the recorder under either name, so both work.
        composable(Routes.RECORDER) {
            SprayRecorderScreen(onBack = back)
        }
        composable("recoil") {
            SprayRecorderScreen(onBack = back)
        }
        composable(Routes.PANEL) {
            PanelSettingsScreen(settings, update, back)
        }
        composable(Routes.MODELS) {
            ModelsScreen(vm, settings, update, back)
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(state, settings, back)
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(onBack = back)
        }
        composable(Routes.LOG) {
            LogScreen(events, { vm.clearLog() }, back)
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = back, onOpenOnboarding = { nav.navigate(Routes.ONBOARDING) })
        }
    }
}
