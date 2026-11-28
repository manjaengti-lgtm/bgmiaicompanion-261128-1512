package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.SwitchRow
import com.pubg.imobile.ui.components.ValueRow

@Composable
fun PanelScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenOverlaySettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val overlay by viewModel.overlay.collectAsState()

    ScreenFrame(
        title = "Floating panel",
        subtitle = "Moves, resizes, collapses — and remembers where you left it",
        onBack = onBack
    ) {
        SectionCard(title = "Permission") {
            ValueRow("Draw over other apps", if (overlay) "Allowed" else "Blocked")
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(
                    text = if (overlay) "Re-check" else "Open permission",
                    onClick = onOpenOverlaySettings,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    text = "Show panel",
                    onClick = { viewModel.startOverlay() },
                    modifier = Modifier.weight(1f),
                    enabled = overlay
                )
            }
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = "Hide panel",
                onClick = { viewModel.toggleOverlay() },
                modifier = Modifier.fillMaxWidth(),
                container = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
        }

        SectionCard(title = "Look") {
            SliderRow(
                label = "Transparency",
                valueText = "${(settings.overlayAlpha * 100).toInt()}%",
                value = settings.overlayAlpha,
                range = 0.2f..1f
            ) { value -> viewModel.update { it.copy(overlayAlpha = value) } }
            SliderRow(
                label = "Size",
                valueText = "%.2fx".format(settings.overlayScale),
                value = settings.overlayScale,
                range = 0.6f..1.8f
            ) { value -> viewModel.update { it.copy(overlayScale = value) } }
            SwitchRow(
                label = "Snap to screen edge",
                checked = settings.edgeSnap,
                description = "Keeps it out of the middle of the screen after a drag"
            ) { value -> viewModel.update { it.copy(edgeSnap = value) } }
            ValueRow("Remembered position", "${settings.panelX} · ${settings.panelY}")
        }

        SectionCard(title = "Which readouts show") {
            SwitchRow("AI status", settings.showCapture) { v -> viewModel.update { it.copy(showCapture = v) } }
            SwitchRow("Processed FPS", settings.showFps) { v -> viewModel.update { it.copy(showFps = v) } }
            SwitchRow("Visible players", settings.showPlayers) { v -> viewModel.update { it.copy(showPlayers = v) } }
            SwitchRow("Confidence", settings.showConfidence) { v -> viewModel.update { it.copy(showConfidence = v) } }
            SwitchRow("Latency", settings.showLatency) { v -> viewModel.update { it.copy(showLatency = v) } }
            SwitchRow("Enemy HP", settings.showHealth) { v -> viewModel.update { it.copy(showHealth = v) } }
            SwitchRow("Battery", settings.showBattery) { v -> viewModel.update { it.copy(showBattery = v) } }
            SwitchRow("Thermal", settings.showThermal) { v -> viewModel.update { it.copy(showThermal = v) } }
            SwitchRow("Vision profile", settings.showProfile) { v -> viewModel.update { it.copy(showProfile = v) } }
        }
    }
}
