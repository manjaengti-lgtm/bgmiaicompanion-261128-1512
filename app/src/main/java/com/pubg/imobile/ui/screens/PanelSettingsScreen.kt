package com.pubg.imobile.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.ToggleRow

private val PALETTE = listOf(
    "Green" to 0xFF2BE38A.toInt(),
    "Amber" to 0xFFFFC53D.toInt(),
    "Violet" to 0xFFB04DFF.toInt(),
    "Sky" to 0xFF3DC8FF.toInt(),
    "Red" to 0xFFFF5B5B.toInt(),
    "White" to 0xFFE8EDF2.toInt()
)

@Composable
private fun ColourPicker(label: String, selected: Int, onPick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PALETTE.forEach { entry ->
                Box(
                    Modifier
                        .size(28.dp)
                        .border(
                            width = if (entry.second == selected) 3.dp else 1.dp,
                            color = if (entry.second == selected) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onPick(entry.second) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .size(18.dp)
                            .border(0.dp, Color.Transparent)
                    ) {
                        Box(
                            Modifier
                                .size(18.dp)
                                .border(0.dp, Color.Transparent)
                        )
                    }
                    Box(
                        Modifier
                            .size(28.dp)
                            .border(0.dp, Color.Transparent)
                    )
                    Box(
                        Modifier
                            .size(26.dp)
                            .border(
                                width = 11.dp,
                                color = Color(entry.second),
                                shape = RoundedCornerShape(7.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun PanelSettingsScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    ScreenShell(title = "Floating panel", subtitle = "Drag and pinch the panel itself in game", onBack = onBack) {
        SectionCard(title = "Appearance") {
            SliderRow(
                label = "Transparency",
                value = settings.overlayAlpha,
                range = 0.15f..1f,
                valueText = "${(settings.overlayAlpha * 100).toInt()}%",
                onChange = { value -> onUpdate { it.copy(overlayAlpha = value) } }
            )
            SliderRow(
                label = "Panel size",
                value = settings.overlayScale,
                range = 0.6f..1.8f,
                valueText = "%.2f×".format(settings.overlayScale),
                onChange = { value -> onUpdate { it.copy(overlayScale = value) } }
            )
            ToggleRow(
                label = "Snap to the nearest edge",
                checked = settings.edgeSnap,
                onChange = { value -> onUpdate { it.copy(edgeSnap = value) } }
            )
            ToggleRow(
                label = "Draw HUD cloak regions",
                checked = settings.showHudOverlay,
                onChange = { value -> onUpdate { it.copy(showHudOverlay = value) } }
            )
        }

        SectionCard(title = "Which readouts show") {
            ToggleRow("Processed FPS", checked = settings.showFps, onChange = { v -> onUpdate { it.copy(showFps = v) } })
            ToggleRow("Visible players", checked = settings.showPlayers, onChange = { v -> onUpdate { it.copy(showPlayers = v) } })
            ToggleRow("Top confidence", checked = settings.showConfidence, onChange = { v -> onUpdate { it.copy(showConfidence = v) } })
            ToggleRow("Inference latency", checked = settings.showLatency, onChange = { v -> onUpdate { it.copy(showLatency = v) } })
            ToggleRow("Capture status", checked = settings.showCapture, onChange = { v -> onUpdate { it.copy(showCapture = v) } })
            ToggleRow("Enemy health", checked = settings.showHealth, onChange = { v -> onUpdate { it.copy(showHealth = v) } })
            ToggleRow("Battery", checked = settings.showBattery, onChange = { v -> onUpdate { it.copy(showBattery = v) } })
            ToggleRow("Thermal", checked = settings.showThermal, onChange = { v -> onUpdate { it.copy(showThermal = v) } })
            ToggleRow("Vision profile", checked = settings.showProfile, onChange = { v -> onUpdate { it.copy(showProfile = v) } })
        }

        SectionCard(title = "Box colours") {
            ColourPicker("Player", settings.colorPlayer) { onUpdate { s -> s.copy(colorPlayer = it) } }
            ColourPicker("Bot", settings.colorBot) { onUpdate { s -> s.copy(colorBot = it) } }
            ColourPicker("Beast", settings.colorBeast) { onUpdate { s -> s.copy(colorBeast = it) } }
            ColourPicker("Snow", settings.colorSnow) { onUpdate { s -> s.copy(colorSnow = it) } }
            ColourPicker("Your own body", settings.colorSelf) { onUpdate { s -> s.copy(colorSelf = it) } }
            ColourPicker("Crosshair", settings.crosshairColor) { onUpdate { s -> s.copy(crosshairColor = it) } }
        }
    }
}
