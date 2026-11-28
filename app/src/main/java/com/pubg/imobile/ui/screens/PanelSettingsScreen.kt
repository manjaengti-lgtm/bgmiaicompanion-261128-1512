package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.Panel
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SecondaryButton
import com.pubg.imobile.ui.components.SectionTitle
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.ToggleRow
import kotlinx.coroutines.launch

private val PALETTE = listOf(
    0xFF2BE38A.toInt(),
    0xFF3DC8FF.toInt(),
    0xFFFFC53D.toInt(),
    0xFFFF5B5B.toInt(),
    0xFFB04DFF.toInt(),
    0xFFFFFFFF.toInt(),
    0xFF00E5C0.toInt(),
    0xFFFF8A3D.toInt()
)

@Composable
fun PanelSettingsScreen(
    settings: AppSettings,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as CompanionApp).container }
    val scope = rememberCoroutineScope()

    ScreenScaffold(
        title = "Floating panel",
        subtitle = "Needs the overlay permission — the app still runs without it",
        onBack = onBack
    ) {
        Panel {
            SectionTitle("Appearance", "Applies to the live panel immediately")
            SliderRow(
                label = "Transparency",
                value = settings.overlayAlpha,
                valueLabel = "${(settings.overlayAlpha * 100).toInt()}%",
                range = 0.2f..1f,
                steps = 0,
                onChange = { value ->
                    scope.launch { container.settings.update { it.copy(overlayAlpha = value) } }
                }
            )
            SliderRow(
                label = "Window size",
                value = settings.overlayScale,
                valueLabel = "${(settings.overlayScale * 100).toInt()}%",
                range = 0.6f..1.6f,
                steps = 0,
                onChange = { value ->
                    scope.launch { container.settings.update { it.copy(overlayScale = value) } }
                }
            )
            ToggleRow(
                label = "Edge snap",
                description = "After a drag the panel parks at the nearest side, clear of the play area",
                checked = settings.edgeSnap,
                onChange = { value ->
                    scope.launch { container.settings.update { it.copy(edgeSnap = value) } }
                }
            )
        }

        Panel {
            SectionTitle("Detection display")
            ToggleRow(
                label = "Show bots",
                description = "Hidden instantly, no restart",
                checked = settings.showBots,
                onChange = { value ->
                    scope.launch { container.settings.update { it.copy(showBots = value) } }
                }
            )
            ToggleRow(
                label = "Show only enemies",
                description = "Drops bot and beast boxes",
                checked = settings.onlyEnemies,
                onChange = { value ->
                    scope.launch { container.settings.update { it.copy(onlyEnemies = value) } }
                }
            )
        }

        Panel {
            SectionTitle("Box colours", "Per class, including the self box which is never aimed at")
            ColourRow("Player", settings.colorPlayer) { colour ->
                scope.launch { container.settings.update { it.copy(colorPlayer = colour) } }
            }
            ColourRow("Bot", settings.colorBot) { colour ->
                scope.launch { container.settings.update { it.copy(colorBot = colour) } }
            }
            ColourRow("Beast", settings.colorBeast) { colour ->
                scope.launch { container.settings.update { it.copy(colorBeast = colour) } }
            }
            ColourRow("Self", settings.colorSelf) { colour ->
                scope.launch { container.settings.update { it.copy(colorSelf = colour) } }
            }
        }

        Panel {
            SectionTitle("Position")
            Text(
                "Stored position: ${settings.panelX} × ${settings.panelY}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SecondaryButton(text = "Reset to a safe corner") {
                scope.launch {
                    container.settings.update { it.copy(panelX = 28, panelY = 240, panelCollapsed = false) }
                }
            }
        }

        Text(
            "Without the overlay permission nothing is drawn on top of the game. Grant it on the Permissions screen.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun ColourRow(title: String, current: Int, onPick: (Int) -> Unit) {
    Column(Modifier.padding(vertical = 2.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PALETTE.forEach { colour ->
                val selected = colour == current
                Box(
                    Modifier
                        .size(28.dp)
                        .background(Color(colour), RoundedCornerShape(8.dp))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onPick(colour) }
                )
            }
        }
    }
}
