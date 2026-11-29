package com.pubg.imobile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.pubg.imobile.capture.CaptureService
import com.pubg.imobile.data.AppPackages
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.ui.AppActions
import com.pubg.imobile.ui.AppRoot
import com.pubg.imobile.ui.CompanionViewModel
import com.pubg.imobile.ui.theme.CompanionTheme
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {

    private val container get() = (application as CompanionApp).container
    private val vm: CompanionViewModel by viewModels { CompanionViewModel.factory(container) }

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            vm.showBanner(null)
            CaptureService.startContext(this, result.resultCode, data)
        } else {
            vm.showBanner("Screen capture was declined — the AI cannot see without it.")
        }
    }

    private val notificationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            vm.showBanner("Notifications are off, so the capture notice will be hidden.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container.logCrashRecoveryIfNeeded()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val actions = AppActions(
            startAi = ::startAi,
            stopAi = {
                CaptureService.stopContext(this)
                vm.showBanner(null)
            },
            openGame = ::openGame,
            askNotification = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            gameInstalled = { AppPackages.isGameInstalled(this) },
            overlayGranted = { Settings.canDrawOverlays(this) }
        )

        setContent {
            CompanionTheme {
                val settings by vm.settings.collectAsStateWithLifecycleSafe()
                AppRoot(
                    vm = vm,
                    actions = actions,
                    startAtOnboarding = !settings.onboardingDone
                )
            }
        }
    }

    private fun startAi() {
        vm.showBanner(null)
        if (!Settings.canDrawOverlays(this)) {
            vm.showBanner("Allow \"draw over other apps\" first — boxes need it.")
            runCatching {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:$packageName")
                    )
                )
            }
            return
        }
        vm.log(SecurityEventType.SETTING_CHANGED, "INFO", "action" to "start requested")
        val manager = getSystemService(MediaProjectionManager::class.java)
        if (manager == null) {
            vm.showBanner("This device exposes no screen-capture service.")
            return
        }
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
        } else {
            manager.createScreenCaptureIntent()
        }
        projectionLauncher.launch(intent)
    }

    private fun openGame() {
        if (!AppPackages.isGameInstalled(this)) {
            Toast.makeText(this, "BGMI (com.pubg.imobile) is not installed", Toast.LENGTH_SHORT).show()
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE)
        if (launch == null) {
            Toast.makeText(this, "The game has no launcher activity", Toast.LENGTH_SHORT).show()
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(launch) }.onFailure {
            Toast.makeText(this, "Could not open BGMI", Toast.LENGTH_SHORT).show()
        }
    }

    /** Small helper so the composable can read the persisted settings once at start. */
    private fun <T> kotlinx.coroutines.flow.StateFlow<T>.collectAsStateWithLifecycleSafe() = this

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { }
    }
}
