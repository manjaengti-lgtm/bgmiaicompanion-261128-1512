package com.pubg.imobile.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow

@Composable
fun PermissionsScreen(onBack: () -> Unit, onAskNotification: () -> Unit) {
    val context = LocalContext.current
    var overlay by remember { mutableStateOf(false) }
    var accessibility by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(false) }
    var battery by remember { mutableStateOf(false) }

    fun refresh() {
        overlay = Settings.canDrawOverlays(context)
        accessibility = CompanionAccessibilityService.isEnabled(context)
        notifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
        battery = context.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    LifecycleResumeEffect(Unit) {
        refresh()
        onPauseOrDispose { }
    }

    ScreenShell(
        title = "Permissions",
        subtitle = "The app cannot start until the first two are on",
        onBack = onBack
    ) {
        SectionCard(
            title = "Floating panel",
            subtitle = "Draws the boxes and the panel over the game"
        ) {
            StatRow("State", if (overlay) "Granted" else "Missing", accent = overlay)
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Open overlay settings") }
        }

        SectionCard(
            title = "Accessibility (touch for aim and recoil)",
            subtitle = "Every drag goes through this service, scoped to the game package"
        ) {
            StatRow("State", if (accessibility) "Enabled" else "Missing", accent = accessibility)
            Button(
                onClick = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Open accessibility settings") }
            Text(
                "On Samsung, find Sanjoy Hack under Installed services, turn it on, then confirm the " +
                    "\"Restricted settings\" dialog with Allow restricted settings if the switch is greyed out.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard(
            title = "Screen capture",
            subtitle = "Asked by Android each time you press Start AI — choose Entire screen"
        ) {
            Text(
                "Android's own consent dialog appears on Start. Pick Entire screen so frames keep " +
                    "arriving while you use the panel.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard(title = "Notifications") {
            StatRow("State", if (notifications) "Granted" else "Missing", accent = notifications)
            OutlinedButton(
                onClick = onAskNotification,
                enabled = !notifications,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Ask now") }
        }

        SectionCard(title = "Battery optimisation") {
            StatRow("State", if (battery) "Ignoring limits" else "Still limited", accent = battery)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Ask") }
                OutlinedButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("List") }
            }
        }
    }
}
