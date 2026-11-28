package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.SwitchRow

@Composable
fun DetectionScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()

    ScreenFrame(
        title = "Detection",
        subtitle = "What the eyes are allowed to report",
        onBack = onBack
    ) {
        SectionCard(
            title = "Confidence thresholds",
            body = "Higher means fewer wrong boxes; lower means more boxes in bad light."
        ) {
            SliderRow(
                label = "Player",
                valueText = "%.2f".format(settings.confPlayer),
                value = settings.confPlayer,
                range = 0.15f..0.85f
            ) { value -> viewModel.update { it.copy(confPlayer = value) } }
            SliderRow(
                label = "Bot",
                valueText = "%.2f".format(settings.confBot),
                value = settings.confBot,
                range = 0.15f..0.85f
            ) { value -> viewModel.update { it.copy(confBot = value) } }
            SliderRow(
                label = "Beast",
                valueText = "%.2f".format(settings.confBeast),
                value = settings.confBeast,
                range = 0.15f..0.85f
            ) { value -> viewModel.update { it.copy(confBeast = value) } }
            SliderRow(
                label = "Snow particles",
                valueText = "%.2f".format(settings.confSnow),
                value = settings.confSnow,
                range = 0.15f..0.85f
            ) { value -> viewModel.update { it.copy(confSnow = value) } }
        }

        SectionCard(
            title = "Classes",
            body = "Both enemies and bots are tracked by default."
        ) {
            SwitchRow(
                label = "Show bots",
                checked = settings.showBots,
                description = "Bots are drawn in amber and never treated as self"
            ) { value -> viewModel.update { it.copy(showBots = value) } }
            SwitchRow(
                label = "Only enemies",
                checked = settings.onlyEnemies,
                description = "Hides your own body and everything that is not a player" +
                    "" 
            ) { value -> viewModel.update { it.copy(onlyEnemies = value) } }
            SwitchRow(
                label = "Health reading",
                checked = settings.healthEnabled,
                description = "Samples the bar above the closest target, otherwise shows Unknown"
            ) { value -> viewModel.update { it.copy(healthEnabled = value) } }
        }

        SectionCard(
            title = "Quality",
            body = "Duplicate boxes are suppressed with NMS; occlusion-aware dimming marks uncertain boxes dashed."
        ) {
            SliderRow(
                label = "Duplicate suppression (IoU)",
                valueText = "%.2f".format(settings.nmsIou),
                value = settings.nmsIou,
                range = 0.20f..0.80f
            ) { value -> viewModel.update { it.copy(nmsIou = value) } }
            SwitchRow(
                label = "Central upscale pass",
                checked = settings.upscalePass,
                description = "Second look at the middle of the screen for far-away players"
            ) { value -> viewModel.update { it.copy(upscalePass = value) } }
            SwitchRow(
                label = "Dim uncertain boxes",
                checked = settings.occlusionDim,
                description = "Dashed and faint when the head is estimated"
            ) { value -> viewModel.update { it.copy(occlusionDim = value) } }
        }

        SectionCard(
            title = "HUD cloak",
            body = "Compass, minimap, kill feed, teammate bars and the health strip are excluded so a UI icon is never read as a player."
        ) {
            SwitchRow(
                label = "Draw HUD regions",
                checked = settings.showHudOverlay,
                description = "Shows the excluded areas on the overlay"
            ) { value -> viewModel.update { it.copy(showHudOverlay = value) } }
            Spacer(Modifier.height(4.dp))
        }
    }
}
