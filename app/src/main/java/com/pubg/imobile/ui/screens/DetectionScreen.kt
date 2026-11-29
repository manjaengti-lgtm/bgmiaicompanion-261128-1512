package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.ToggleRow

@Composable
fun DetectionScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    ScreenShell(
        title = "Detection",
        subtitle = "Lower bars find more, and more false boxes",
        onBack = onBack
    ) {
        SectionCard(title = "Confidence bars", subtitle = "Per class, tuned independently") {
            SliderRow(
                label = "Player",
                value = settings.confPlayer,
                range = 0.05f..0.80f,
                valueText = "%.2f".format(settings.confPlayer),
                onChange = { value -> onUpdate { it.copy(confPlayer = value) } }
            )
            SliderRow(
                label = "Bot",
                value = settings.confBot,
                range = 0.05f..0.90f,
                valueText = "%.2f".format(settings.confBot),
                onChange = { value -> onUpdate { it.copy(confBot = value) } }
            )
            SliderRow(
                label = "Beast",
                value = settings.confBeast,
                range = 0.05f..0.95f,
                valueText = "%.2f".format(settings.confBeast),
                onChange = { value -> onUpdate { it.copy(confBeast = value) } }
            )
            SliderRow(
                label = "Snow particle",
                value = settings.confSnow,
                range = 0.05f..0.95f,
                valueText = "%.2f".format(settings.confSnow),
                onChange = { value -> onUpdate { it.copy(confSnow = value) } }
            )
            SliderRow(
                label = "Duplicate merge (NMS IoU)",
                value = settings.nmsIou,
                range = 0.20f..0.90f,
                valueText = "%.2f".format(settings.nmsIou),
                onChange = { value -> onUpdate { it.copy(nmsIou = value) } }
            )
        }

        SectionCard(title = "How the frame is read") {
            ToggleRow(
                label = "Long-axis tiling",
                subtitle = "Cuts the screen into overlapping strips so far targets stay large",
                checked = settings.tiling,
                onChange = { value -> onUpdate { it.copy(tiling = value) } }
            )
            ToggleRow(
                label = "Centre upscale pass",
                subtitle = "Second look at the middle of the screen, merged back",
                checked = settings.upscalePass,
                onChange = { value -> onUpdate { it.copy(upscalePass = value) } }
            )
            ToggleRow(
                label = "Dim partly hidden targets",
                subtitle = "Kept and drawn faint instead of thrown away",
                checked = settings.occlusionDim,
                onChange = { value -> onUpdate { it.copy(occlusionDim = value) } }
            )
            ToggleRow(
                label = "HUD cloak",
                subtitle = "Compass, minimap, kill feed, teammate bars and health strip are ignored",
                checked = settings.hudCloakEnabled,
                onChange = { value -> onUpdate { it.copy(hudCloakEnabled = value) } }
            )
        }

        SectionCard(title = "Labelling") {
            SliderRow(
                label = "Bot cut-off (share of screen height)",
                value = settings.botHeightCutoff,
                range = 0.04f..0.30f,
                valueText = "%.2f".format(settings.botHeightCutoff),
                onChange = { value -> onUpdate { it.copy(botHeightCutoff = value) } }
            )
            ToggleRow(
                label = "Draw bots",
                checked = settings.showBots,
                onChange = { value -> onUpdate { it.copy(showBots = value) } }
            )
            ToggleRow(
                label = "Only enemies (hide bots)",
                checked = settings.onlyEnemies,
                onChange = { value -> onUpdate { it.copy(onlyEnemies = value) } }
            )
            ToggleRow(
                label = "Health read-out",
                checked = settings.healthEnabled,
                onChange = { value -> onUpdate { it.copy(healthEnabled = value) } }
            )
        }
    }
}
