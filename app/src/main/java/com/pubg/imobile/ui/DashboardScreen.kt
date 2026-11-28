package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.DetClass
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.WarnAmber

@Composable
fun DashboardScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val state by viewModel.engine.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val overlay by viewModel.overlay.collectAsState()

    val players = state.tracks.count { it.det.cls == DetClass.PLAYER && !it.isSelf }
    val bots = state.tracks.count { it.det.cls == DetClass.BOT }

    ScreenFrame(
        title = "Dashboard",
        subtitle = "Everything at a glance",
        onBack = onBack
    ) {
        SectionCard(title = "Detection") {
            ValueRow("Players visible", players.toString(), AccentGreen)
            ValueRow("Bots visible", bots.toString(), WarnAmber)
            ValueRow("Average confidence", "${(state.avgConfidence * 100).toInt()}%")
            ValueRow("Enemy HP", state.health?.takeIf { it.hasValue }?.let { "${it.summary()} (${it.label})" } ?: "Unknown")
            ValueRow("Health certainty", state.health?.let { "${(it.confidence * 100).toInt()}%" } ?: "—")
            ValueRow("Locked target", state.aimTarget?.let { "track ${it.trackId}" } ?: "none")
        }

        SectionCard(title = "Phone") {
            ValueRow("Processed FPS", "%.1f".format(state.fps))
            ValueRow("Latency", "%.1f ms".format(state.latencyMs))
            ValueRow("Dropped frames", state.dropped.toString())
            ValueRow("Battery", "${state.battery}%", if (state.battery <= settings.batteryStopPercent) DangerRed else AccentGreen)
            ValueRow("Thermal", state.thermal, if (state.thermalSeverity >= 3) DangerRed else AccentGreen)
            ValueRow("Session", if (state.running) "running" else "stopped")
        }

        SectionCard(title = "In force") {
            ValueRow("Aim mode", viewModel.panelLabel())
            ValueRow("No recoil", if (settings.recoilEnabled) "on" else "off")
            ValueRow("Master switch", if (settings.masterEnabled) "on" else "off")
            ValueRow("Target FPS", settings.targetFps.toString())
            ValueRow("Weapon", settings.activeWeapon)
            ValueRow("Model", settings.activeModelId)
            ValueRow("Panel", if (overlay) "allowed" else "blocked")
            ValueRow("Vision profile", state.profile.name.lowercase())
            ValueRow("Scene guess", state.scene.name.lowercase())
            Spacer(Modifier.height(4.dp))
        }
    }
}
