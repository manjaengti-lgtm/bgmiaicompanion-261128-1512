package com.pubg.imobile.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pubg.imobile.engine.PostCaptureRefresh
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.GhostButton
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.PrimaryButton
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.WarnAmber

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

        SectionCard("Floating overlay") {
            Note("Needed for the panel and the boxes.")
            StatusPill(overlay, if (overlay) "Granted" else "Missing")
            Spacer(Modifier.size(6.dp))
            GhostButton("Open overlay settings", onClick = onOpenOverlaySettings)
        }

        SectionCard("Accessibility service") {
            Note("Needed only for synthetic aim and recoil drags.")
            StatusPill(accessibility, if (accessibility) "Enabled" else "Missing")
            Spacer(Modifier.size(6.dp))
            GhostButton("Open accessibility settings", onClick = onOpenAccessibilitySettings)
        }

        SectionCard("Screen capture") {
            Note("Asked every session by Android itself, never stored by the app.")
            StatusPill(state.captureActive, if (state.captureActive) "Capturing" else "Not capturing")
            Spacer(Modifier.size(6.dp))
            PrimaryButton(
                "Start capture consent",
                onClick = onRequestCapture,
                enabled = !state.captureActive
            )
        }

        SectionCard("Battery optimisation") {
            Note("Keeps the foreground service from being frozen while you play.")
            StatusPill(batteryExempt, if (batteryExempt) "Exempt" else "Not exempt")
            Spacer(Modifier.size(6.dp))
            GhostButton("Request exemption", onClick = onOpenBatterySettings)
        }

        SectionCard("Notifications") {
            Note("The capture notification needs this on Android 13 and newer.")
            StatusPill(notifications, if (notifications) "Granted" else "Missing")
            Spacer(Modifier.size(6.dp))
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

/**
 * Small state badge. Green when the permission is in place, amber when it is missing.
 * Kept local to this screen so the permissions view never depends on a shared helper.
 */
@Composable
private fun StatusPill(active: Boolean, text: String) {
    val tint = if (active) AccentGreen else WarnAmber
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(tint)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = tint,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
