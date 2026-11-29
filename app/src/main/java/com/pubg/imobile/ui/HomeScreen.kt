package com.pubg.imobile.ui

import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.InfoRow
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatusDot
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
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
    val settings by vm.settings.collectAsStateWithLifecycle()
    val gameInstalled = vm.gameInstalled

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
        }

        SectionCard("Master switch") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (settings.masterEnabled) "ARMED" else "DISARMED",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (settings.masterEnabled) AccentGreen else WarnAmber
                    )
                    Text(
                        text = if (settings.masterEnabled)
                            "Aim and recoil are live. ARM OFF is the zero-touch mode."
                        else "Boxes only — nothing touches the game.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = settings.masterEnabled,
                    onCheckedChange = { vm.setMasterEnabled(it) }
                )
            }
        }

        SectionCard("Capture") {
            InfoRow("Status", state.status)
            InfoRow("Capture", if (state.captureActive) "Active" else "Off")
            InfoRow("Screen", "${state.screenW} × ${state.screenH}")
            state.error?.let { InfoRow("Cause", it, valueColor = DangerRed) }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton(
                    text = "Start AI",
                    icon = Icons.Filled.PlayArrow,
                    enabled = !state.running,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.startAi(context) }
                )
                ActionButton(
                    text = "Stop AI",
                    icon = Icons.Filled.Stop,
                    filled = false,
                    enabled = state.running,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.stopAi(context) }
                )
            }
            Spacer(Modifier.height(8.dp))
            ActionButton(
                text = if (gameInstalled) "Open BGMI" else "BGMI not installed",
                icon = Icons.Filled.OpenInNew,
                filled = false,
                enabled = gameInstalled,
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.openGame(context) }
            )
        }

        SectionCard("Live") {
            InfoRow("Processed FPS", "%.1f".format(state.fps))
            InfoRow("Visible players", state.playerCount.toString())
            InfoRow("Top confidence", "${(state.topConfidence * 100).toInt()}%")
            InfoRow("Inference latency", "%.1f ms".format(state.latencyMs))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniTile(Icons.Filled.BatteryFull, "${state.battery}%")
                MiniTile(Icons.Filled.Thermostat, state.thermal)
                MiniTile(Icons.Filled.Devices, if (vm.accessibilityEnabled) "Touch ok" else "No touch")
            }
        }

        SectionCard("Set-up checks") {
            ChecklistLine("Screen capture permission", state.captureActive)
            ChecklistLine("Floating panel permission", vm.overlayAllowed)
            ChecklistLine("Accessibility service", vm.accessibilityEnabled)
            ChecklistLine("Detection model ready", vm.modelReady)
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = "Open permissions screen",
                filled = false,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onNavigate("permissions") }
            )
        }
    }
}

@Composable
private fun ChecklistLine(text: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(50))
                .background(if (ok) AccentGreen else WarnAmber)
        )
        Spacer(Modifier.size(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = if (ok) TextPrimary else TextSecondary)
    }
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
