package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatusPill
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.SkyBlue
import com.pubg.imobile.ui.theme.WarnAmber

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onRequestCapture: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.engine.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val game by viewModel.gameInstalled.collectAsState()
    val overlay by viewModel.overlay.collectAsState()
    val accessibility by viewModel.accessibility.collectAsState()

    val running = state.running && state.captureActive
    val statusColor = when {
        running -> AccentGreen
        state.error != null -> DangerRed
        state.status.startsWith("Blocked") -> WarnAmber
        else -> SkyBlue
    }

    ScreenFrame(
        title = "Sanjoy Hack",
        subtitle = "Companion for BGMI",
        trailing = { StatusPill(if (running) "RUNNING" else state.status.uppercase(), statusColor) }
    ) {
        SectionCard(title = "Live") {
            ValueRow("AI", if (running) "Scanning" else state.status, statusColor)
            ValueRow("Processed FPS", "%.1f".format(state.fps))
            ValueRow("Visible players", state.playerCount.toString())
            ValueRow("Latency", "%.1f ms".format(state.latencyMs))
            ValueRow("Capture", if (state.captureActive) "Active" else "Off")
            ValueRow("Battery", "${state.battery}%")
            ValueRow("Thermal", state.thermal)
            if (state.error != null) {
                ValueRow("Error", state.error!!, DangerRed)
            }
        }

        SectionCard(title = "Game") {
            ValueRow("Game installed", if (game) "Yes" else "No")
            ValueRow("Floating panel", if (overlay) "Allowed" else "Blocked")
            ValueRow("Accessibility", if (accessibility) "On" else "Off")
            ValueRow("Aim mode", viewModel.panelLabel())
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton(
                    text = "Start AI",
                    onClick = onRequestCapture,
                    modifier = Modifier.weight(1f),
                    enabled = !running
                )
                ActionButton(
                    text = "Stop",
                    onClick = { viewModel.stopCapture() },
                    modifier = Modifier.weight(1f),
                    enabled = running,
                    container = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(8.dp))
            ActionButton(
                text = if (game) "Open BGMI" else "BGMI not found on this phone",
                onClick = { viewModel.launchBgmi() },
                modifier = Modifier.fillMaxWidth(),
                enabled = game,
                container = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        }

        SectionCard(title = "Setup") {
            Grid2(
                left = "Permissions" to { onNavigate(Routes.PERMISSIONS) },
                right = "Models" to { onNavigate(Routes.MODELS) }
            )
            Grid2(
                left = "Detection" to { onNavigate(Routes.DETECTION) },
                right = "Aim & recoil" to { onNavigate(Routes.AIM) }
            )
            Grid2(
                left = "Panel" to { onNavigate(Routes.PANEL) },
                right = "Performance" to { onNavigate(Routes.PERFORMANCE) }
            )
            Grid2(
                left = "Recorder" to { onNavigate(Routes.RECORDER) },
                right = "Dashboard" to { onNavigate(Routes.DASHBOARD) }
            )
            Grid2(
                left = "Event log" to { onNavigate(Routes.LOG) },
                right = "About" to { onNavigate(Routes.ABOUT) }
            )
        }

        SectionCard(title = "Session") {
            ValueRow("Target FPS", settings.targetFps.toString())
            ValueRow("Model", settings.activeModelId)
            ValueRow("Weapon profile", settings.activeWeapon)
        }
    }
}

@Composable
private fun Grid2(left: Pair<String, () -> Unit>, right: Pair<String, () -> Unit>) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = left.second,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp)
        ) { Text(left.first, style = MaterialTheme.typography.labelLarge) }
        OutlinedButton(
            onClick = right.second,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp)
        ) { Text(right.first, style = MaterialTheme.typography.labelLarge) }
    }
}
