package com.pubg.imobile.ui

import android.app.Activity
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.screens.AboutScreen
import com.pubg.imobile.ui.screens.DashboardScreen
import com.pubg.imobile.ui.screens.DetectionScreen
import com.pubg.imobile.ui.screens.HomeScreen
import com.pubg.imobile.ui.screens.LogScreen
import com.pubg.imobile.ui.screens.ModelsScreen
import com.pubg.imobile.ui.screens.OnboardingScreen
import com.pubg.imobile.ui.screens.PanelSetupScreen
import com.pubg.imobile.ui.screens.PerformanceScreen
import com.pubg.imobile.ui.screens.PermissionsScreen
import com.pubg.imobile.ui.screens.AimScreen
import com.pubg.imobile.ui.screens.SprayRecorderScreen
import com.pubg.imobile.viewmodel.CompanionViewModel

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as CompanionApp
    val vm: CompanionViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CompanionViewModel(app) as T
        }
    )

    val settings by vm.settings.collectAsStateWithLifecycle()
    val nav = rememberNavController()

    val captureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            vm.startCapture(context, result.resultCode, data)
        } else {
            vm.note("Screen capture consent was declined")
        }
    }

    val launchCapture: () -> Unit = {
        val manager = context.getSystemService(MediaProjectionManager::class.java)
        if (manager == null) {
            vm.note("This device has no screen-capture service")
        } else {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
            } else {
                manager.createScreenCaptureIntent()
            }
            captureLauncher.launch(intent)
        }
    }

    val current = settings
    if (current == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = nav,
        startDestination = if (current.onboardingDone) Routes.HOME else Routes.ONBOARDING,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onDone = {
                    vm.update { it.copy(onboardingDone = true) }
                    nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                },
                onPermissions = { nav.navigate(Routes.PERMISSIONS) }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                settings = current,
                onStartCapture = launchCapture,
                onNavigate = { route -> nav.navigate(route) }
            )
        }
        composable(Routes.DETECTION) {
            DetectionScreen(current, vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.PERFORMANCE) {
            PerformanceScreen(current, vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.AIM) {
            AimScreen(current, vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.PANEL) {
            PanelSetupScreen(current, vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.MODELS) {
            ModelsScreen(current, vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.LOG) {
            LogScreen(vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.SPRAY) {
            SprayRecorderScreen(current, vm, onBack = { nav.popBackStack() })
        }
    }
}

@Suppress("unused")
private fun settingsDefaults(): AppSettings = AppSettings()
