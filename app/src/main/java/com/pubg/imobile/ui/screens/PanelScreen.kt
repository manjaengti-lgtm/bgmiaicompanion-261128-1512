package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.AppViewModel
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenTitle
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.SwatchRow
import com.pubg.imobile.ui.components.ToggleRow

@Composable
fun PanelScreen(vm: AppViewModel, settings: AppSettings, overlayGranted: Boolean, onRequestOverlay: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        ScreenTitle("Panel", "The floating sheet that sits over the game")
        Spacer(Modifier.height(14.dp))

        if (!overlayGranted) {
            SectionCard("Blocked") {
                Text("Display over other apps is off, so the panel cannot float.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                ActionButton("Allow floating panel", onRequestOverlay, filled = false)
            }
            Spacer(Modifier.height(12.dp))
        }

        SectionCard("Look") {
            SliderRow("Transparency", settings.overlayAlpha, 0.15f..1f, "${(settings.overlayAlpha * 100).toInt()}% opaque") {
                vm.update { s -> s.copy(overlayAlpha = it) }
            }
            SliderRow("Size", settings.overlayScale, 0.6f..1.8f, "%.2f×".format(settings.overlayScale)) {
                vm.update { s -> s.copy(overlayScale = it) }
            }
            ToggleRow("Snap to edges", "Parks the panel at the nearest side when you let go.", settings.edgeSnap) {
                vm.update { s -> s.copy(edgeSnap = it) }
            }
            ToggleRow("Start collapsed to a dot", "Opens as a small dot you can tap.", settings.panelCollapsed) {
                vm.update { s -> s.copy(panelCollapsed = it) }
            }
            Text(
                "Drag to move, pinch to resize, tap the dot to collapse or expand, ✕ closes and stops the session. Position is remembered.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("Numbers shown") {
            ToggleRow("Processed FPS", null, settings.showFps) { vm.update { s -> s.copy(showFps = it) } }
            ToggleRow("Visible players", null, settings.showPlayers) { vm.update { s -> s.copy(showPlayers = it) } }
            ToggleRow("Top confidence", null, settings.showConfidence) { vm.update { s -> s.copy(showConfidence = it) } }
            ToggleRow("Latency", null, settings.showLatency) { vm.update { s -> s.copy(showLatency = it) } }
            ToggleRow("Capture status", null, settings.showCapture) { vm.update { s -> s.copy(showCapture = it) } }
            ToggleRow("Battery", null, settings.showBattery) { vm.update { s -> s.copy(showBattery = it) } }
            ToggleRow("Thermal", null, settings.showThermal) { vm.update { s -> s.copy(showThermal = it) } }
            ToggleRow("Vision profile", null, settings.showProfile) { vm.update { s -> s.copy(showProfile = it) } }
            ToggleRow("Enemy HP estimate", null, settings.showHealth) { vm.update { s -> s.copy(showHealth = it) } }
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("Box colours") {
            SwatchRow("Player", settings.colorPlayer) { vm.update { s -> s.copy(colorPlayer = it) } }
            SwatchRow("Bot", settings.colorBot) { vm.update { s -> s.copy(colorBot = it) } }
            SwatchRow("Beast", settings.colorBeast) { vm.update { s -> s.copy(colorBeast = it) } }
            SwatchRow("Snow particle", settings.colorSnow) { vm.update { s -> s.copy(colorSnow = it) } }
            SwatchRow("Your own body", settings.colorSelf) { vm.update { s -> s.copy(colorSelf = it) } }
        }
        Spacer(Modifier.height(24.dp))
    }
}
