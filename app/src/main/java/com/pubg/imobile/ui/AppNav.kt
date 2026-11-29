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
    val record by vm.record.collectAsStateWithLifecycle()
    val banner by vm.banner.collectAsStateWithLifecycle()

    NavHost(
        navController = nav,
        startDestination = if (startAtOnboarding) "onboarding" else "home"
    ) {
        composable("onboarding") {
            OnboardingScreen(onAccept = {
                vm.update { it.copy(onboardingDone = true) }
                nav.navigate("permissions") { popUpTo("onboarding") { inclusive = true } }
            })
        }
        composable("home") {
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
        composable("detection") {
            DetectionScreen(settings, { block -> vm.update(block) }, { nav.popBackStack() })
        }
        composable("performance") {
            PerformanceScreen(settings, state, { block -> vm.update(block) }, { nav.popBackStack() })
        }
        composable("aim") {
            AimScreen(
                settings,
                { block -> vm.update(block) },
                { nav.popBackStack() },
                { nav.navigate("recoil") }
            )
        }
        composable("recoil") {
            SprayRecorderScreen(
                vm, settings, state, record,
                { block -> vm.update(block) },
                { nav.popBackStack() }
            )
        }
        composable("panel") {
            PanelSettingsScreen(settings, { block -> vm.update(block) }, { nav.popBackStack() })
        }
        composable("models") {
            ModelsScreen(vm, settings, { block -> vm.update(block) }, { nav.popBackStack() })
        }
        composable("dashboard") {
            DashboardScreen(state, settings) { nav.popBackStack() }
        }
        composable("permissions") {
            PermissionsScreen({ nav.popBackStack() }, actions.askNotification)
        }
        composable("log") {
            LogScreen(events, { vm.clearLog() }) { nav.popBackStack() }
        }
        composable("about") {
            AboutScreen({ nav.popBackStack() }) { nav.navigate("onboarding") }
        }
    }
}
