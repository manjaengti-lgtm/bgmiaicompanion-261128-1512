package com.pubg.imobile.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import kotlinx.coroutines.delay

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

    var overlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var accessibility by remember { mutableStateOf(CompanionAccessibilityService.isEnabled(context)) }
    var battery by remember { mutableStateOf(isIgnoringBattery(context)) }
    var notifications by remember { mutableStateOf(hasNotificationPermission(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            overlay = Settings.canDrawOverlays(context)
            accessibility = CompanionAccessibilityService.isEnabled(context)
            battery = isIgnoringBattery(context)
            notifications = hasNotificationPermission(context)
            delay(800)
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifications = granted
        viewModel.refresh(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Permissions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Each row opens the exact Android screen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        PermissionRow(
            title = "Draw over other apps",
            detail = "The floating panel needs it. Without it the app still runs, panel off.",
            granted = overlay,
            action = onOpenOverlaySettings
        )

        PermissionRow(
            title = "Accessibility service",
            detail = "Aim and recoil are sent as normal gestures through it. On Samsung also use " +
                "App info → ⋮ → Allow restricted settings once.",
            granted = accessibility,
            action = {
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
                onOpenAccessibilitySettings()
            }
        )

        PermissionRow(
            title = "Ignore battery optimisation",
            detail = "Stops Android freezing the helper mid-match.",
            granted = battery,
            action = onOpenBatterySettings
        )

        PermissionRow(
            title = "Notifications",
            detail = "The ongoing capture notice, which Android requires a foreground service to show.",
            granted = notifications,
            action = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Screen capture",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Granted with the system prompt every time you press Start — Android requires " +
                        "a fresh consent for each capture session.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(onClick = onRequestCapture, modifier = Modifier.fillMaxWidth()) {
                    Text("Ask now")
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Samsung note",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "On One UI the Accessibility switch can be greyed out while the app was " +
                        "installed from a browser or file manager. Open Settings → Apps → Sanjoy Hack " +
                        "→ menu (⋮) → “Allow restricted settings”, then turn Accessibility on. " +
                        "Installing from Android Studio avoids it entirely.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = when {
                        !accessibility && !overlay ->
                            "Aim and the panel are both off until accessibility and overlay are granted."
                        !accessibility -> "Aim cannot fire: accessibility is off."
                        !overlay -> "The panel will stay hidden: overlay is off."
                        else -> "Everything needed is granted."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (accessibility && overlay) AccentGreen else DangerRed
                )
                OutlinedButton(
                    onClick = {
                        overlay = Settings.canDrawOverlays(context)
                        accessibility = CompanionAccessibilityService.isEnabled(context)
                        battery = isIgnoringBattery(context)
                        notifications = hasNotificationPermission(context)
                        viewModel.refresh(context)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Re-check")
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PermissionRow(
    title: String,
    detail: String,
    granted: Boolean,
    action: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (granted) "GRANTED" else "OPEN",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) AccentGreen else MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(onClick = action, modifier = Modifier.fillMaxWidth()) {
                Text(if (granted) "Open settings" else "Grant")
            }
        }
    }
}

private fun isIgnoringBattery(context: Context): Boolean = runCatching {
    val power = context.getSystemService(PowerManager::class.java) ?: return@runCatching false
    power.isIgnoringBatteryOptimizations(context.packageName)
}.getOrDefault(false)

private fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
}
