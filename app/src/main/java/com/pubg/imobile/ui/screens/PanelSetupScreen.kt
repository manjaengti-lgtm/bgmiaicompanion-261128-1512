package com.pubg.imobile.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.viewmodel.CompanionViewModel

private val PANEL_PALETTE: List<Int> = listOf(
    0xFF2BE38A.toInt(),
    0xFFFFC53D.toInt(),
    0xFFB04DFF.toInt(),
    0xFF3DC8FF.toInt(),
    0xFFFF5B5B.toInt(),
    0xFFE8EDF2.toInt()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelSetupScreen(
    settings: AppSettings,
    vm: CompanionViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scroll = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Floating panel") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Text(
                "The panel floats over BGMI. Drag it to move, pinch to resize, tap the dot to expand.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            SectionCard {
                RowLine(
                    title = "Transparency",
                    value = "${(settings.overlayAlpha * 100).toInt()}%"
                )
                Slider(
                    value = settings.overlayAlpha,
                    onValueChange = { value -> vm.update { it.copy(overlayAlpha = value) } },
                    valueRange = 0.30f..1.00f
                )
                RowLine(
                    title = "Panel size",
                    value = "${(settings.overlayScale * 100).toInt()}%"
                )
                Slider(
                    value = settings.overlayScale,
                    onValueChange = { value -> vm.update { it.copy(overlayScale = value) } },
                    valueRange = 0.70f..1.70f
                )
                SwitchLine(
                    title = "Snap to screen edge",
                    checked = settings.edgeSnap,
                    onChange = { value -> vm.update { it.copy(edgeSnap = value) } }
                )
                SwitchLine(
                    title = "Start collapsed as a dot",
                    checked = settings.panelCollapsed,
                    onChange = { value -> vm.update { it.copy(panelCollapsed = value) } }
                )
            }

            Spacer(Modifier.height(12.dp))

            SectionCard {
                SwitchLine(
                    title = "Show HUD exclusion regions",
                    checked = settings.showHudOverlay,
                    onChange = { value -> vm.update { it.copy(showHudOverlay = value) } }
                )
                SwitchLine(
                    title = "HUD cloak (skip compass, minimap, kill feed)",
                    checked = settings.hudCloakEnabled,
                    onChange = { value -> vm.update { it.copy(hudCloakEnabled = value) } }
                )
            }

            Spacer(Modifier.height(12.dp))

            SectionCard {
                Text(
                    "Box colours",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                PaletteRow("Player", settings.colorPlayer) { picked ->
                    vm.update { it.copy(colorPlayer = picked) }
                }
                PaletteRow("Bot", settings.colorBot) { picked ->
                    vm.update { it.copy(colorBot = picked) }
                }
                PaletteRow("Beast", settings.colorBeast) { picked ->
                    vm.update { it.copy(colorBeast = picked) }
                }
                PaletteRow("Snow", settings.colorSnow) { picked ->
                    vm.update { it.copy(colorSnow = picked) }
                }
                PaletteRow("Yourself", settings.colorSelf) { picked ->
                    vm.update { it.copy(colorSelf = picked) }
                }
                PaletteRow("Crosshair", settings.crosshairColor) { picked ->
                    vm.update { it.copy(crosshairColor = picked) }
                }
            }

            Spacer(Modifier.height(12.dp))

            SectionCard {
                RowLine(
                    title = "Crosshair size",
                    value = String.format("%.1f", settings.crosshairSize)
                )
                Slider(
                    value = settings.crosshairSize,
                    onValueChange = { value -> vm.update { it.copy(crosshairSize = value) } },
                    valueRange = 0.5f..3.0f
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    vm.update { it.copy(panelX = 28, panelY = 240, panelCollapsed = false) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset panel position")
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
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
            ) {
                Text("Open overlay permission settings")
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(14.dp)) { content() }
    }
}

@Composable
private fun RowLine(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SwitchLine(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun PaletteRow(label: String, current: Int, onPick: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (shade in PANEL_PALETTE) {
                val selected = shade == current
                Box4(
                    color = shade,
                    selected = selected,
                    onClick = { onPick(shade) }
                )
            }
        }
    }
}

@Composable
private fun Box4(color: Int, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(if (selected) 26.dp else 22.dp)
            .background(Color(color), CircleShape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color(0x44000000),
                shape = CircleShape
            )
            .clickable { onClick() }
    )
}
