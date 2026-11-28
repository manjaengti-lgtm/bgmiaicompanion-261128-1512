package com.pubg.imobile.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed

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
    val overlay by viewModel.overlay.collectAsState()
    val accessibility by viewModel.accessibility.collectAsState()
    val battery by viewModel.batteryExempt.collectAsState()

    val notificationGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.refresh() }

    ScreenFrame(
        title = "Permissions",
        subtitle = "Each row opens the exact Android screen",
        onBack = onBack
    ) {
        PermissionRow(
            title = "Draw over other apps",
            detail = "The floating panel needs it. Without it the app still runs, panel off.",
            granted = overlay,
            onClick = onOpenOverlaySettings
        )
        PermissionRow(
            title = "Accessibility service",
            detail = "Aim and recoil are sent as normal gestures through it. On Samsung also use " +
                "App info → ⋮ → Allow restricted settings once.",
            granted = accessibility,
            onClick = {
                viewModel.openAppInfo()
                onOpenAccessibilitySettings()
            }
        )
        PermissionRow(
            title = "Ignore battery optimisation",
            detail = "Stops Android freezing the helper mid-match.",
            granted = battery,
            onClick = onOpenBatterySettings
        )
        PermissionRow(
            title = "Notifications",
            detail = "The ongoing capture notice, which Android requires a foreground service to show.",
            granted = notificationGranted,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )

        SectionCard(
            title = "Screen capture",
            body = "Granted with the system prompt every time you press Start — Android requires a fresh consent."
        ) {
            ActionButton(
                text = "Ask now",
                onClick = onRequestCapture,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionCard(title = "Checks") {
            val accessOk = accessibility
            val overlayOk = overlay
            Text(
                when {
                    !accessOk && !overlayOk -> "Aim and the panel are both off until accessibility and overlay are granted."
                    !accessOk -> "Aim cannot fire: accessibility is off."
                    !overlayOk -> "The panel will stay hidden: overlay is off."
                    else -> "Everything needed is granted."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (accessOk && overlayOk) AccentGreen else DangerRed
            )
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = "Re-check",
                onClick = { viewModel.refresh() },
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PermissionRow(title: String, detail: String, granted: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            if (granted) "GRANTED" else "OPEN",
            style = MaterialTheme.typography.labelSmall,
            color = if (granted) AccentGreen else MaterialTheme.colorScheme.primary
        )
    }
}
