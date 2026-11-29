package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ToggleRow
import com.pubg.imobile.ui.components.ValueSliderRow

@Composable
fun AimScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit,
    onOpenRecorder: () -> Unit
) {
    ScreenShell(
        title = "Aim",
        subtitle = "Head only · waits a human moment · never snaps",
        onBack = onBack
    ) {
        SectionCard(title = "Mode") {
            val modeLabels = listOf(
                "Off — boxes only, zero touch",
                "Upper chest assist",
                "Head lock — bullets to the head"
            )
            val modeIndex = AimMode.entries.indexOf(settings.aimMode).coerceAtLeast(0)
            OptionChips(modeLabels, modeIndex) { index ->
                val mode = AimMode.entries.getOrElse(index) { AimMode.OFF }
                onUpdate { it.copy(aimMode = mode) }
            }
        }

        SectionCard(title = "Reaction and reach") {
            ValueSliderRow(
                label = "Fastest reaction",
                value = settings.assistDelayMinMs.toFloat(),
                range = 20f..110f,
                valueText = "${settings.assistDelayMinMs} ms",
                steps = 89,
                onChange = { value -> onUpdate { it.copy(assistDelayMinMs = value.toInt()) } }
            )
            ValueSliderRow(
                label = "Slowest reaction",
                value = settings.assistDelayMaxMs.toFloat(),
                range = 60f..200f,
                valueText = "${settings.assistDelayMaxMs} ms",
                steps = 139,
                onChange = { value -> onUpdate { it.copy(assistDelayMaxMs = value.toInt()) } }
            )
            ValueSliderRow(
                label = "Lock radius",
                value = settings.aimRadiusPx,
                range = 80f..700f,
                valueText = "${settings.aimRadiusPx.toInt()} px",
                onChange = { value -> onUpdate { it.copy(aimRadiusPx = value) } }
            )
        }

        SectionCard(title = "Feel") {
            ValueSliderRow(
                label = "Sensitivity",
                value = settings.aimSensitivity,
                range = 0.25f..2.0f,
                valueText = "%.2f".format(settings.aimSensitivity),
                onChange = { value -> onUpdate { it.copy(aimSensitivity = value) } }
            )
            ValueSliderRow(
                label = "Smoothing (ease onto the head)",
                value = settings.aimSmoothing,
                range = 0.15f..1.0f,
                valueText = "%.2f".format(settings.aimSmoothing),
                onChange = { value -> onUpdate { it.copy(aimSmoothing = value) } }
            )
            ToggleRow(
                label = "Small jitter and overshoot",
                description = "No two pulls are ever identical",
                checked = settings.jitterEnabled,
                onChange = { value -> onUpdate { it.copy(jitterEnabled = value) } }
            )
        }

        SectionCard(title = "Recoil") {
            ToggleRow(
                label = "Recoil pull",
                checked = settings.recoilEnabled,
                onChange = { value -> onUpdate { it.copy(recoilEnabled = value) } }
            )
            ValueSliderRow(
                label = "Pull strength",
                value = settings.recoilPull,
                range = 0.2f..2.2f,
                valueText = "%.2f".format(settings.recoilPull),
                onChange = { value -> onUpdate { it.copy(recoilPull = value) } }
            )
            ValueSliderRow(
                label = "Recoil sensitivity",
                value = settings.recoilSensitivity,
                range = 0.3f..2.0f,
                valueText = "%.2f".format(settings.recoilSensitivity),
                onChange = { value -> onUpdate { it.copy(recoilSensitivity = value) } }
            )
            ValueSliderRow(
                label = "Crosshair height",
                value = settings.crosshairY,
                range = 0.3f..0.7f,
                valueText = "%.2f".format(settings.crosshairY),
                onChange = { value -> onUpdate { it.copy(crosshairY = value) } }
            )
            ValueSliderRow(
                label = "Crosshair width",
                value = settings.crosshairX,
                range = 0.3f..0.7f,
                valueText = "%.2f".format(settings.crosshairX),
                onChange = { value -> onUpdate { it.copy(crosshairX = value) } }
            )
            ToggleRow(
                label = "Recorded sprays",
                description = "A generic pull is used until a weapon is recorded",
                checked = settings.recoilEnabled,
                onChange = { value -> onUpdate { it.copy(recoilEnabled = value) } }
            )
            OutlinedButton(onClick = onOpenRecorder, modifier = Modifier.fillMaxWidth()) {
                Text("Open spray recorder")
            }
        }
    }
}
