package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.LabeledSlider
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ToggleRow

@Composable
fun DetectionScreen(viewModel: MainViewModel, settings: AppSettings, onBack: () -> Unit) {
    ScreenScaffold(
        title = "Detection accuracy",
        subtitle = "Every slider is stored and applied on the next frame",
        onBack = onBack
    ) {
        SectionCard("Confidence per class") {
            Note("The bot threshold ships higher than the player threshold.")
            LabeledSlider(
                label = "Player",
                value = settings.confPlayer,
                range = 0.10f..0.90f,
                valueText = "%.2f".format(settings.confPlayer)
            ) { value -> viewModel.update { it.copy(confPlayer = value) } }
            LabeledSlider(
                label = "Bot (higher than player)",
                value = settings.confBot,
                range = 0.10f..0.95f,
                valueText = "%.2f".format(settings.confBot)
            ) { value -> viewModel.update { it.copy(confBot = value) } }
            LabeledSlider(
                label = "Beast",
                value = settings.confBeast,
                range = 0.10f..0.95f,
                valueText = "%.2f".format(settings.confBeast)
            ) { value -> viewModel.update { it.copy(confBeast = value) } }
            LabeledSlider(
                label = "Snow particle",
                value = settings.confSnow,
                range = 0.10f..0.95f,
                valueText = "%.2f".format(settings.confSnow)
            ) { value -> viewModel.update { it.copy(confSnow = value) } }
        }

        SectionCard("Duplicate suppression") {
            LabeledSlider(
                label = "NMS strength (lower = stricter)",
                value = settings.nmsIou,
                range = 0.20f..0.80f,
                valueText = "%.2f".format(settings.nmsIou)
            ) { value -> viewModel.update { it.copy(nmsIou = value) } }
            Note("Overlaps across the standard and the upscaled pass are also merged at 0.50.")
        }

        SectionCard("Small objects") {
            ToggleRow(
                label = "Upscaled central pass",
                description = "Runs a second pass on the middle of the frame for far targets.",
                checked = settings.upscalePass
            ) { value -> viewModel.setUpscale(value) }
        }

        SectionCard("Visibility") {
            ToggleRow(
                label = "Show bots",
                description = "On by default. Hides the bot class instantly.",
                checked = settings.showBots
            ) { value -> viewModel.setShowBots(value) }
            ToggleRow(
                label = "Show only enemies",
                description = "Drops bots and beasts, keeps players.",
                checked = settings.onlyEnemies
            ) { value -> viewModel.setOnlyEnemies(value) }
        }

        SectionCard("Health and HUD") {
            ToggleRow(
                label = "Read enemy health bar",
                checked = settings.healthEnabled
            ) { value -> viewModel.setHealthEnabled(value) }
            ToggleRow(
                label = "Show HUD map on the overlay",
                description = "Draws the excluded compass, minimap, kill feed and bar areas.",
                checked = settings.showHudOverlay
            ) { value -> viewModel.setShowHud(value) }
            Note("Recalibrates automatically when the screen resolution changes.")
        }
    }
}
