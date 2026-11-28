package com.pubg.imobile.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.pubg.imobile.engine.PostCaptureRefresh
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.GhostButton
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.PrimaryButton
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatusPill

@Composable
fun PermissionsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onRequestCapture: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.engine.collectAsState()
    val tick = remember { mutableStateOf(0) }
    val overlay = Settings.canDrawOverlays(context)
    val accessibility = CompanionAccessibilityService.isEnabled(context)
    val powerManager = context.getSystemService(PowerManager::class.java)
    val batteryExempt = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
    val notifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else true

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { tick.value++ }

    ScreenScaffold(
        title = "Permissions",
        subtitle = "Tick ${tick.value}",
        onBack = onBack
    ) {
        Note("Nothing is forced. Missing permissions only switch the matching feature off.")

        SectionCard("Floating overlay", "Needed for the panel and the boxes.") {
            StatusPill(overlay, if (overlay) "Granted" else "Missing")
            GhostButton("Open overlay settings", onOpenOverlaySettings)
        }

        SectionCard("Accessibility service", "Needed only for synthetic aim and recoil drags.") {
            StatusPill(accessibility, if (accessibility) "Enabled" else "Missing")
            GhostButton("Open accessibility settings", onOpenAccessibilitySettings)
        }

        SectionCard("Screen capture", "Asked every session by Android itself.") {
            StatusPill(state.captureActive, if (state.captureActive) "Capturing" else "Not capturing")
            PrimaryButton("Start capture consent", onRequestCapture, enabled = !state.captureActive)
        }

        SectionCard("Battery optimisation", "Keeps the foreground service from being frozen.") {
            StatusPill(batteryExempt, if (batteryExempt) "Exempt" else "Not exempt")
            GhostButton("Request exemption", onOpenBatterySettings)
        }

        SectionCard("Notifications", "The capture notification needs this on Android 13 and newer.") {
            StatusPill(notifications, if (notifications) "Granted" else "Missing")
            GhostButton("Request notification permission") {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        SectionCard("Compatibility") {
            Note("Android 11 or newer, a display for capture and one installed model are required to start.")
            PostCaptureRefresh()
        }
    }
}
