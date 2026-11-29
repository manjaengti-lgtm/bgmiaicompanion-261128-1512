package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.theme.SkyBlue

private val PALETTE = listOf(
    "Green" to 0xFF2BE38A.toInt(),
    "Amber" to 0xFFFFC53D.toInt(),
    "Violet" to 0xFFB04DFF.toInt(),
    "Sky" to 0xFF3DC8FF.toInt(),
    "Red" to 0xFFFF5B5B.toInt(),
    "White" to 0xFFE8EDF2.toInt()
)

@Composable
fun PanelSettingsScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Floating panel",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Drag and pinch the panel itself in game",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        PanelCard(title = "Appearance") {
            PanelSliderRow(
                label = "Transparency",
                valueText = "${(settings.overlayAlpha * 100).toInt()}%",
                value = settings.overlayAlpha,
                range = 0.15f..1f,
                onChange = { value -> onUpdate { it.copy(overlayAlpha = value) } }
            )
            PanelSliderRow(
                label = "Panel size",
                valueText = "%.2f×".format(settings.overlayScale),
                value = settings.overlayScale,
                range = 0.6f..1.8f,
                onChange = { value -> onUpdate { it.copy(overlayScale = value) } }
            )
            PanelToggleRow(
                label = "Snap to the nearest edge",
                checked = settings.edgeSnap,
                onChange = { value -> onUpdate { it.copy(edgeSnap = value) } }
            )
            PanelToggleRow(
                label = "Draw HUD cloak regions",
                checked = settings.showHudOverlay,
                onChange = { value -> onUpdate { it.copy(showHudOverlay = value) } }
            )
        }

        PanelCard(title = "Which readouts show") {
            PanelToggleRow("Processed FPS", settings.showFps) { v -> onUpdate { it.copy(showFps = v) } }
            PanelToggleRow("Visible players", settings.showPlayers) { v -> onUpdate { it.copy(showPlayers = v) } }
            PanelToggleRow("Top confidence", settings.showConfidence) { v -> onUpdate { it.copy(showConfidence = v) } }
            PanelToggleRow("Inference latency", settings.showLatency) { v -> onUpdate { it.copy(showLatency = v) } }
            PanelToggleRow("Capture status", settings.showCapture) { v -> onUpdate { it.copy(showCapture = v) } }
            PanelToggleRow("Enemy health", settings.showHealth) { v -> onUpdate { it.copy(showHealth = v) } }
            PanelToggleRow("Battery", settings.showBattery) { v -> onUpdate { it.copy(showBattery = v) } }
            PanelToggleRow("Thermal", settings.showThermal) { v -> onUpdate { it.copy(showThermal = v) } }
            PanelToggleRow("Vision profile", settings.showProfile) { v -> onUpdate { it.copy(showProfile = v) } }
        }

        PanelCard(title = "Box colours") {
            PanelColourPicker("Player", settings.colorPlayer) { onUpdate { s -> s.copy(colorPlayer = it) } }
            PanelColourPicker("Bot", settings.colorBot) { onUpdate { s -> s.copy(colorBot = it) } }
            PanelColourPicker("Beast", settings.colorBeast) { onUpdate { s -> s.copy(colorBeast = it) } }
            PanelColourPicker("Snow", settings.colorSnow) { onUpdate { s -> s.copy(colorSnow = it) } }
            PanelColourPicker("Your own body", settings.colorSelf) { onUpdate { s -> s.copy(colorSelf = it) } }
            PanelColourPicker("Crosshair", settings.crosshairColor) { onUpdate { s -> s.copy(crosshairColor = it) } }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Position and size are remembered. When the game hides the panel it collapses to the dot and the service keeps running.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PanelCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
private fun PanelSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = valueText, style = MaterialTheme.typography.labelSmall, color = SkyBlue)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range
        )
    }
}

@Composable
private fun PanelToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun PanelColourPicker(
    label: String,
    selected: Int,
    onPick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PALETTE.forEach { entry ->
                val isSelected = entry.second == selected
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(4.dp)
                        .background(Color(entry.second), RoundedCornerShape(5.dp))
                        .clickable { onPick(entry.second) }
                )
            }
        }
    }
}
