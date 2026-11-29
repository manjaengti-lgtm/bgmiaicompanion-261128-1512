package com.pubg.imobile.ui

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pubg.imobile.overlay.OverlayService
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ToggleRow
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.SkyBlue

@Composable
fun PanelScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenOverlaySettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    var overlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        overlay = Settings.canDrawOverlays(context)
    }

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
                    onClick = {
                        onOpenOverlaySettings()
                        overlay = Settings.canDrawOverlays(context)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    text = "Show panel",
                    onClick = {
                        if (Settings.canDrawOverlays(context)) {
                            runCatching { OverlayService.start(context) }
                        } else {
                            onOpenOverlaySettings()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = "Hide panel",
                onClick = { runCatching { OverlayService.stop(context) } },
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionCard(title = "Look") {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Transparency", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${(settings.overlayAlpha * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBlue
                )
            }
            Slider(
                value = settings.overlayAlpha,
                onValueChange = { value -> viewModel.update { it.copy(overlayAlpha = value) } },
                valueRange = 0.2f..1f
            )

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Size", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "%.2fx".format(settings.overlayScale),
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBlue
                )
            }
            Slider(
                value = settings.overlayScale,
                onValueChange = { value -> viewModel.update { it.copy(overlayScale = value) } },
                valueRange = 0.6f..1.8f
            )

            ToggleRow(
                "Snap to screen edge",
                "Keeps it out of the middle of the screen after a drag",
                settings.edgeSnap
            ) { value -> viewModel.update { it.copy(edgeSnap = value) } }
            ToggleRow(
                "Start collapsed to a dot",
                "Opens as a small dot you can tap instead of the full sheet",
                settings.panelCollapsed
            ) { value -> viewModel.update { it.copy(panelCollapsed = value) } }
            ValueRow("Remembered position", "${settings.panelX} · ${settings.panelY}")
        }

        SectionCard(title = "Which readouts show") {
            ToggleRow("AI status", null, settings.showCapture) { v ->
                viewModel.update { it.copy(showCapture = v) }
            }
            ToggleRow("Processed FPS", null, settings.showFps) { v ->
                viewModel.update { it.copy(showFps = v) }
            }
            ToggleRow("Visible players", null, settings.showPlayers) { v ->
                viewModel.update { it.copy(showPlayers = v) }
            }
            ToggleRow("Confidence", null, settings.showConfidence) { v ->
                viewModel.update { it.copy(showConfidence = v) }
            }
            ToggleRow("Latency", null, settings.showLatency) { v ->
                viewModel.update { it.copy(showLatency = v) }
            }
            ToggleRow("Enemy HP", null, settings.showHealth) { v ->
                viewModel.update { it.copy(showHealth = v) }
            }
            ToggleRow("Battery", null, settings.showBattery) { v ->
                viewModel.update { it.copy(showBattery = v) }
            }
            ToggleRow("Thermal", null, settings.showThermal) { v ->
                viewModel.update { it.copy(showThermal = v) }
            }
            ToggleRow("Vision profile", null, settings.showProfile) { v ->
                viewModel.update { it.copy(showProfile = v) }
            }
        }
    }
}
