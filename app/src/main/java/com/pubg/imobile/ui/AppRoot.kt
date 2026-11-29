package com.pubg.imobile.ui

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.capture.CaptureService
import com.pubg.imobile.data.AppPackages
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.hub.OnboardingScreen
import com.pubg.imobile.ui.screens.AboutScreen
import com.pubg.imobile.ui.screens.AimScreen
import com.pubg.imobile.ui.screens.DashboardScreen
import com.pubg.imobile.ui.screens.DetectionScreen
import com.pubg.imobile.ui.screens.HomeScreen
import com.pubg.imobile.ui.screens.LogScreen
import com.pubg.imobile.ui.screens.ModelsScreen
import com.pubg.imobile.ui.screens.PanelSetupScreen
import com.pubg.imobile.ui.screens.PerformanceScreen
import com.pubg.imobile.ui.screens.PermissionsScreen
import com.pubg.imobile.ui.screens.SprayRecorderScreen
import com.pubg.imobile.viewmodel.CompanionViewModel

/** Route of the spray recorder. A literal so it never depends on a missing constant. */
private const val ROUTE_SPRAY = "spray"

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

    // MainViewModel lives in this package and only needs the app container.
    val mainVm: MainViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MainViewModel(app.container) as T
        }
    )

    val settings by vm.settings.collectAsStateWithLifecycle()
    val engineState by mainVm.engineState.collectAsStateWithLifecycle()
    val gameInstalled by mainVm.bgmiInstalled.collectAsStateWithLifecycle()

    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                overlayGranted = Settings.canDrawOverlays(context)
                mainVm.refresh(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mainVm.refresh(context)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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

    val stopEverything: () -> Unit = {
        CaptureService.stopContext(context)
        mainVm.stopEngine()
    }

    val openGame: () -> Unit = {
        val launch = context.packageManager.getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE)
        if (launch == null) {
            vm.note("BGMI is not installed on this phone")
        } else {
            runCatching {
                context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure { vm.note("BGMI could not be opened") }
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

    val applyChange: ((AppSettings) -> AppSettings) -> Unit = { change -> vm.update(change) }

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
                settings = current,
                state = engineState,
                banner = engineState.error,
                gameInstalled = gameInstalled,
                overlayGranted = overlayGranted,
                onStart = launchCapture,
                onStop = stopEverything,
                onOpenGame = openGame,
                onToggleMaster = { enabled -> mainVm.setMaster(enabled) },
                onNavigate = { route: String -> nav.navigate(route) }
            )
        }
        composable(Routes.DETECTION) {
            DetectionScreen(
                settings = current,
                onUpdate = { change: (AppSettings) -> AppSettings -> vm.update(change) },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.PERFORMANCE) {
            PerformanceScreen(
                settings = current,
                state = engineState,
                onUpdate = applyChange,
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.AIM) {
            AimScreen(
                settings = current,
                onUpdate = { change: (AppSettings) -> AppSettings -> vm.update(change) },
                onBack = { nav.popBackStack() },
                onOpenRecorder = { nav.navigate(ROUTE_SPRAY) }
            )
        }
        composable(Routes.PANEL) {
            PanelSetupScreen(
                vm = vm,
                settings = current,
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.MODELS) {
            ModelsScreen(
                viewModel = mainVm,
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                state = engineState,
                settings = current,
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.LOG) {
            LogScreen(
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.ABOUT) {
            // The About page also opens the consent text, which lives on the onboarding page.
            AboutScreen(
                onBack = { nav.popBackStack() },
                onOpenConsent = { nav.navigate(Routes.ONBOARDING) }
            )
        }
        composable(ROUTE_SPRAY) {
            SprayRecorderScreen(
                onBack = { nav.popBackStack() }
            )
        }
    }
}
