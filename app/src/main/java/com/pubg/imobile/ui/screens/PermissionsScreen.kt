package com.pubg.imobile.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pubg.imobile.R
import com.pubg.imobile.data.AppPackages
import com.pubg.imobile.data.BgmiLauncher
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit = {},
    onOpenOverlaySettings: () -> Unit = {},
    onOpenAccessibilitySettings: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onRequestCapture: () -> Unit = {}
) {
    val context = LocalContext.current
    val engineState by viewModel.engine.collectAsState()

    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var accessibilityGranted by remember { mutableStateOf(CompanionAccessibilityService.isEnabled(context)) }
    var batteryIgnored by remember { mutableStateOf(ignoringBattery(context)) }
    var notificationsGranted by remember { mutableStateOf(notificationsAllowed(context)) }
    var gameInstalled by remember { mutableStateOf(BgmiLauncher.isInstalled(context)) }
    var serviceConnected by remember { mutableStateOf(CompanionAccessibilityService.instance != null) }

    val refresh = {
        overlayGranted = Settings.canDrawOverlays(context)
        accessibilityGranted = CompanionAccessibilityService.isEnabled(context)
        batteryIgnored = ignoringBattery(context)
        notificationsGranted = notificationsAllowed(context)
        gameInstalled = BgmiLauncher.isInstalled(context)
        serviceConnected = CompanionAccessibilityService.instance != null
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationsGranted = granted }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Permissions") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = refresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh permission states")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Requirement 5 — plain confirmation that we are our own app.
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.identity_own_app_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.identity_own_app_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusChip(
                        text = stringResource(R.string.perm_own_identity_check),
                        good = true
                    )
                    Text(
                        text = "Installed as ${AppPackages.OUR_APPLICATION_ID} · game is ${AppPackages.BGMI_PACKAGE}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PermissionRow(
                icon = Icons.Filled.Layers,
                title = "Draw over other apps",
                subtitle = "Needed for the floating panel and the boxes. Without it the panel stays off.",
                granted = overlayGranted,
                actionLabel = if (overlayGranted) "Open settings" else "Grant",
                onAction = onOpenOverlaySettings
            )

            // Requirement 4 — accessibility row, with the restricted-settings text directly under it.
            PermissionRow(
                icon = Icons.Filled.Accessibility,
                title = "Accessibility service",
                subtitle = "Sends the tiny head-correction and recoil drags through Android itself.",
                granted = accessibilityGranted,
                actionLabel = if (accessibilityGranted) "Open settings" else "Enable",
                onAction = onOpenAccessibilitySettings
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.a11y_restricted_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = stringResource(R.string.a11y_restricted_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.perm_reenable_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onOpenAccessibilitySettings) {
                            Text("Open Accessibility settings")
                        }
                        if (!accessibilityGranted) {
                            Text(
                                text = "Not enabled yet — the service stays off until the toggle is on.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            PermissionRow(
                icon = Icons.Filled.Screenshot,
                title = "Screen capture",
                subtitle = if (engineState.captureActive) {
                    "Capturing ${engineState.captureW}×${engineState.captureH}. Frames stay in memory."
                } else {
                    "Android asks every time. The companion cannot see the game without it."
                },
                granted = engineState.captureActive,
                actionLabel = "Start capture",
                onAction = onRequestCapture
            )

            PermissionRow(
                icon = Icons.Filled.BatterySaver,
                title = "Ignore battery optimisation",
                subtitle = "Stops One UI killing the capture service mid-match.",
                granted = batteryIgnored,
                actionLabel = if (batteryIgnored) "Open settings" else "Allow",
                onAction = onOpenBatterySettings
            )

            PermissionRow(
                icon = Icons.Filled.Notifications,
                title = "Notifications",
                subtitle = "The permanent capture notification keeps the service alive.",
                granted = notificationsGranted,
                actionLabel = "Allow",
                onAction = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notificationsGranted = true
                    }
                }
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.SportsEsports,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("BGMI", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = when {
                            gameInstalled -> stringResource(R.string.perm_bgmi_present)
                            else -> stringResource(R.string.perm_bgmi_missing)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            if (!BgmiLauncher.launch(context)) refresh() else gameInstalled = true
                        },
                        enabled = gameInstalled
                    ) {
                        Text(stringResource(R.string.perm_open_bgmi))
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Status", style = MaterialTheme.typography.titleMedium)
                    StatusChip(
                        text = when {
                            engineState.running -> "Engine running"
                            serviceConnected -> "Service connected, engine idle"
                            else -> "Engine idle"
                        },
                        good = engineState.running
                    )
                    Text(
                        text = "Overlay: ${if (overlayGranted) "granted" else "missing"} · Accessibility: " +
                            if (accessibilityGranted) "granted" else "missing",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    extra: (@Composable () -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusChip(text = if (granted) "Granted" else "Missing", good = granted)
                Spacer(Modifier.width(10.dp))
                OutlinedButton(onClick = onAction) { Text(actionLabel) }
            }
            extra?.invoke()
        }
    }
}

@Composable
private fun StatusChip(text: String, good: Boolean) {
    Surface(
        color = if (good) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        } else {
            MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
        },
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (good) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun ignoringBattery(context: Context): Boolean = runCatching {
    val manager = context.getSystemService(PowerManager::class.java) ?: return@runCatching false
    manager.isIgnoringBatteryOptimizations(context.packageName)
}.getOrDefault(false)

private fun notificationsAllowed(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}

private val Color.Companion.Transparent: Color get() = Color(0x00000000)
