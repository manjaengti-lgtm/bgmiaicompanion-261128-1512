package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.ToggleRow
import androidx.compose.foundation.layout.fillMaxWidth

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
            OptionChips(
                listOf(
                    AimMode.OFF.name to "Off — boxes only, zero touch",
                    AimMode.ASSIST.name to "Upper chest assist",
                    AimMode.HEADLOCK.name to "Head lock — bullets to the head"
                ),
                settings.aimMode.name
            ) { value -> onUpdate { it.copy(aimMode = AimMode.valueOf(value)) } }
        }

        SectionCard(title = "Reaction and reach") {
            SliderRow(
                label = "Fastest reaction",
                value = settings.assistDelayMinMs.toFloat(),
                range = 20f..110f,
                valueText = "${settings.assistDelayMinMs} ms",
                steps = 89,
                onChange = { value -> onUpdate { it.copy(assistDelayMinMs = value.toInt()) } }
            )
            SliderRow(
                label = "Slowest reaction",
                value = settings.assistDelayMaxMs.toFloat(),
                range = 60f..200f,
                valueText = "${settings.assistDelayMaxMs} ms",
                steps = 139,
                onChange = { value -> onUpdate { it.copy(assistDelayMaxMs = value.toInt()) } }
            )
            SliderRow(
                label = "Lock radius",
                value = settings.aimRadiusPx,
                range = 80f..700f,
                valueText = "${settings.aimRadiusPx.toInt()} px",
                onChange = { value -> onUpdate { it.copy(aimRadiusPx = value) } }
            )
        }

        SectionCard(title = "Feel") {
            SliderRow(
                label = "Sensitivity",
                value = settings.aimSensitivity,
                range = 0.25f..2.0f,
                valueText = "%.2f".format(settings.aimSensitivity),
                onChange = { value -> onUpdate { it.copy(aimSensitivity = value) } }
            )
            SliderRow(
                label = "Smoothing (ease onto the head)",
                value = settings.aimSmoothing,
                range = 0.15f..1.0f,
                valueText = "%.2f".format(settings.aimSmoothing),
                onChange = { value -> onUpdate { it.copy(aimSmoothing = value) } }
            )
            ToggleRow(
                label = "Small jitter and overshoot",
                subtitle = "No two pulls are ever identical",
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
            SliderRow(
                label = "Pull strength",
                value = settings.recoilPull,
                range = 0.2f..2.2f,
                valueText = "%.2f".format(settings.recoilPull),
                onChange = { value -> onUpdate { it.copy(recoilPull = value) } }
            )
            SliderRow(
                label = "Recoil sensitivity",
                value = settings.recoilSensitivity,
                range = 0.3f..2.0f,
                valueText = "%.2f".format(settings.recoilSensitivity),
                onChange = { value -> onUpdate { it.copy(recoilSensitivity = value) } }
            )
            SliderRow(
                label = "Crosshair height",
                value = settings.crosshairY,
                range = 0.3f..0.7f,
                valueText = "%.2f".format(settings.crosshairY),
                onChange = { value -> onUpdate { it.copy(crosshairY = value) } }
            )
            SliderRow(
                label = "Crosshair width",
                value = settings.crosshairX,
                range = 0.3f..0.7f,
                valueText = "%.2f".format(settings.crosshairX),
                onChange = { value -> onUpdate { it.copy(crosshairX = value) } }
            )
            ToggleRow(
                label = "Recorded sprays",
                subtitle = "A generic pull is used until a weapon is recorded",
                checked = settings.recoilEnabled,
                onChange = { value -> onUpdate { it.copy(recoilEnabled = value) } }
            )
            androidx.compose.material3.OutlinedButton(
                onClick = onOpenRecorder,
                modifier = androidx.compose.ui.Modifier.fillMaxWidth()
            ) { androidx.compose.material3.Text("Open spray recorder") }
        }
    }
}
