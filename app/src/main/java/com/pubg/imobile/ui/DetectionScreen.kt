package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary
import com.pubg.imobile.ui.theme.Violet
import com.pubg.imobile.viewmodel.CompanionViewModel
import kotlin.math.roundToInt

@Composable
fun DetectionScreen(vm: CompanionViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Detection", style = MaterialTheme.typography.displaySmall, color = TextPrimary)
        Text(
            "Confidence bars per class and how the frame is examined. Lower bars find more but invent more.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        SectionCard("Class confidence") {
            SliderRow(
                "Player",
                settings.confPlayer,
                0.05f,
                0.90f,
                "${(settings.confPlayer * 100).roundToInt()}%"
            ) { vm.setConfPlayer(it) }
            SliderRow(
                "Bot (short box)",
                settings.confBot,
                0.05f,
                0.90f,
                "${(settings.confBot * 100).roundToInt()}%"
            ) { vm.setConfBot(it) }
            SliderRow(
                "Beast",
                settings.confBeast,
                0.10f,
                0.95f,
                "${(settings.confBeast * 100).roundToInt()}%"
            ) { vm.setConfBeast(it) }
            SliderRow(
                "Snow particle",
                settings.confSnow,
                0.10f,
                0.95f,
                "${(settings.confSnow * 100).roundToInt()}%"
            ) { vm.setConfSnow(it) }
            SliderRow(
                "Duplicate merge (NMS IoU)",
                settings.nmsIou,
                0.20f,
                0.80f,
                "%.2f".format(settings.nmsIou)
            ) { vm.setNmsIou(it) }
        }

        SectionCard("Frame strategy") {
            SwitchRow(
                "Long-axis tiling",
                "Cuts the screen into three overlapping strips so far targets stay large. 12% overlap, merged back.",
                settings.tiling
            ) { vm.setTiling(it) }
            SwitchRow(
                "Centre upscale pass",
                "Second look at the middle of the screen for small distant targets.",
                settings.upscalePass
            ) { vm.setUpscale(it) }
            SwitchRow(
                "Dim partial targets",
                "Half-hidden targets are kept and drawn faint instead of dropped.",
                settings.occlusionDim
            ) { vm.setOcclusionDim(it) }
        }

        SectionCard("Bot labelling") {
            SliderRow(
                "Short-box cut-off",
                settings.botHeightCutoff,
                0.04f,
                0.40f,
                "${(settings.botHeightCutoff * 100).roundToInt()}% of screen height"
            ) { vm.setBotCutoff(it) }
            Text(
                "The stock model has no bot class — a box shorter than this is reported as a bot.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        SectionCard("HUD cloak") {
            Text(
                "Boxes centred inside a HUD region are ignored: compass, minimap, kill feed, teammate bars, health bar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (settings.hudMapsJson.isBlank()) "No layout stored yet — one is built on first capture."
                else "Layout stored for ${settings.lastScreenWidth} × ${settings.lastScreenHeight}.",
                style = MaterialTheme.typography.bodyMedium,
                color = Violet
            )
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                "Draw HUD regions",
                "Shows the excluded rectangles on the overlay so you can see what is cloaked.",
                settings.showHudOverlay
            ) { vm.setShowHudOverlay(it) }
        }

        SectionCard("Colours") {
            ColourRow("Player", settings.colorPlayer) { vm.setColorPlayer(it) }
            ColourRow("Bot", settings.colorBot) { vm.setColorBot(it) }
            ColourRow("Beast", settings.colorBeast) { vm.setColorBeast(it) }
            ColourRow("Snow", settings.colorSnow) { vm.setColorSnow(it) }
            ColourRow("Yourself", settings.colorSelf) { vm.setColorSelf(it) }
        }
    }
}

@Composable
internal fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
internal fun ColourRow(name: String, color: Int, onChange: (Int) -> Unit) {
    val options = listOf(
        0xFF2BE38A.toInt(), 0xFFFFC53D.toInt(), 0xFFB04DFF.toInt(),
        0xFF3DC8FF.toInt(), 0xFFFF5B5B.toInt(), 0xFFE8EDF2.toInt()
    )
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .height(26.dp)
                        .fillMaxWidth(0.14f)
                        .androidx.compose.foundation.background(
                            androidx.compose.ui.graphics.Color(option),
                            androidx.compose.foundation.shape.RoundedCornerShape(6.dp)
                        )
                        .androidx.compose.foundation.clickable { onChange(option) }
                ) {
                    if (option == color) {
                        Text(
                            "✓",
                            modifier = Modifier.align(Alignment.Center),
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.androidx(): Modifier = this

private fun Modifier.androidx.compose.foundation.background(color: Color, shape: androidx.compose.ui.graphics.Shape): Modifier =
    this
