package com.pubg.imobile.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.OutlineSoft
import com.pubg.imobile.ui.theme.Surface1
import com.pubg.imobile.ui.theme.Surface2
import com.pubg.imobile.ui.theme.TextDim
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary
import com.pubg.imobile.ui.theme.WarnAmber
import com.pubg.imobile.viewmodel.CompanionViewModel

@Composable
fun HomeScreen(
    vm: CompanionViewModel,
    context: Context,
    onNavigate: (String) -> Unit
) {
    val state by vm.engineState.collectAsStateWithLifecycle()
    val loadedSettings by vm.settings.collectAsStateWithLifecycle()
    // Settings arrive from disk a moment after the first frame, so fall back to defaults.
    val settings: AppSettings = loadedSettings ?: AppSettings()

    var checkTick by remember { mutableIntStateOf(0) }
    val gameInstalled = remember(checkTick) { vm.bgmiInstalled() }
    val overlayAllowed = remember(checkTick) { Settings.canDrawOverlays(context) }
    val accessibilityOn = remember(checkTick) { CompanionAccessibilityService.isEnabled(context) }
    val modelReady = remember(checkTick) { vm.installedModelIds().isNotEmpty() }

    val captureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data: Intent? = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            vm.startCapture(context, result.resultCode, data)
        } else {
            vm.note("Screen capture permission was not granted")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Sanjoy Hack",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Text(
                    text = "External screen vision for BGMI",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            StatusDot(active = state.running && state.captureActive)
            Spacer(Modifier.size(4.dp))
            TextButton(onClick = { checkTick++ }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Re-check", tint = TextDim)
            }
        }

        Block("Master switch") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (settings.masterEnabled) "ARMED" else "DISARMED",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (settings.masterEnabled) AccentGreen else WarnAmber
                    )
                    Text(
                        text = if (settings.masterEnabled)
                            "Head aim and recoil pull are live. ARM OFF is the zero-touch mode."
                        else "Boxes only — nothing touches the game.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = settings.masterEnabled,
                    onCheckedChange = { armed ->
                        vm.update { current -> current.copy(masterEnabled = armed) }
                    }
                )
            }
        }

        Block("Capture") {
            InfoLine("Status", state.status)
            InfoLine("Capture", if (state.captureActive) "Active" else "Off")
            InfoLine("Screen", "${state.screenW} × ${state.screenH}")
            val error = state.error
            if (error != null) InfoLine("Cause", error, valueColor = DangerRed)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (!modelReady) {
                            vm.note("Detection model missing — open Models and download one")
                        } else {
                            val manager =
                                context.getSystemService(MediaProjectionManager::class.java)
                            if (manager == null) {
                                vm.note("Screen capture is not available on this device")
                            } else {
                                captureLauncher.launch(manager.createScreenCaptureIntent())
                            }
                        }
                    },
                    enabled = !state.running,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Start AI")
                }
                OutlinedButton(
                    onClick = { vm.stopCapture(context) },
                    enabled = state.running,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Stop AI")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { vm.openBgmi(context) },
                enabled = gameInstalled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
            ) {
                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
                Text(if (gameInstalled) "Open BGMI" else "BGMI not installed")
            }
        }

        Block("Live") {
            InfoLine("Processed FPS", "%.1f".format(state.fps), valueColor = AccentGreen)
            InfoLine("Visible players", state.playerCount.toString())
            InfoLine("Top confidence", "${(state.topConfidence * 100).toInt()}%")
            InfoLine("Inference latency", "%.1f ms".format(state.latencyMs))
            InfoLine("Scene", state.scene.name.lowercase())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniTile(Icons.Filled.BatteryFull, "${state.battery}%")
                MiniTile(Icons.Filled.Thermostat, state.thermal)
                MiniTile(Icons.Filled.Devices, if (accessibilityOn) "Touch ok" else "No touch")
            }
        }

        Block("Set-up checks") {
            CheckLine("Screen capture permission", state.captureActive)
            CheckLine("Floating panel permission", overlayAllowed)
            CheckLine("Accessibility service", accessibilityOn)
            CheckLine("Detection model ready", modelReady)
            CheckLine("BGMI installed", gameInstalled)
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { onNavigate("permissions") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
            ) { Text("Open permissions screen") }
        }

        Block("Screens", "Everything this app can be tuned for") {
            val entries = listOf(
                "detection" to "Detection",
                "performance" to "Performance",
                "aim" to "Aim & head lock",
                "recoil" to "Recoil recorder",
                "panel" to "Floating panel",
                "models" to "Models",
                "dashboard" to "Dashboard",
                "permissions" to "Permissions",
                "log" to "Security log",
                "about" to "About & consent"
            )
            entries.forEach { entry ->
                OutlinedButton(
                    onClick = { onNavigate(entry.first) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(entry.second) }
            }
        }
    }
}

@Composable
private fun Block(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OutlineSoft),
        colors = CardDefaults.cardColors(containerColor = Surface1)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            content()
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CheckLine(label: String, ok: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(if (ok) AccentGreen else DangerRed)
        )
        Spacer(Modifier.size(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (ok) TextPrimary else TextDim,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (ok) "Ready" else "Missing",
            style = MaterialTheme.typography.labelSmall,
            color = if (ok) AccentGreen else DangerRed
        )
    }
}

@Composable
private fun StatusDot(active: Boolean) {
    Box(
        Modifier
            .size(11.dp)
            .clip(CircleShape)
            .background(if (active) AccentGreen else WarnAmber)
    )
}

@Composable
private fun MiniTile(icon: ImageVector, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Surface2)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TextDim, modifier = Modifier.size(15.dp))
        Spacer(Modifier.size(6.dp))
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
