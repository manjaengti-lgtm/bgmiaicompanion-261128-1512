package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.ToggleRow
import com.pubg.imobile.ui.components.ValueSliderRow

/**
 * Aim and recoil settings. Every correction is a normal Android drag dispatched by the
 * accessibility service, and only while BGMI owns the screen.
 */
@Composable
fun AimScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenRecorder: () -> Unit = {}
) {
    val context = LocalContext.current
    val settings: AppSettings by viewModel.settings.collectAsState()
    val accessibility = CompanionAccessibilityService.isEnabled(context)

    ScreenShell(
        title = "Aim & recoil",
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
                viewModel.update { it.copy(aimMode = mode) }
            }
        }

        SectionCard(title = "Switches") {
            ToggleRow(
                label = "Master switch",
                description = "Arms or disarms aim and recoil in one tap",
                checked = settings.masterEnabled,
                onChange = { value -> viewModel.update { it.copy(masterEnabled = value) } }
            )
            ToggleRow(
                label = "Recoil pull",
                description = "Pulls along the learned spray curve; a generic pull is used until a weapon is recorded",
                checked = settings.recoilEnabled,
                onChange = { value -> viewModel.update { it.copy(recoilEnabled = value) } }
            )
            ToggleRow(
                label = "Human jitter and overshoot",
                description = "No two pulls are ever identical",
                checked = settings.jitterEnabled,
                onChange = { value -> viewModel.update { it.copy(jitterEnabled = value) } }
            )
        }

        SectionCard(title = "Reaction and reach") {
            ValueSliderRow(
                label = "Fastest reaction",
                value = settings.assistDelayMinMs.toFloat(),
                range = 20f..110f,
                valueText = "${settings.assistDelayMinMs} ms",
                steps = 89,
                onChange = { value -> viewModel.update { it.copy(assistDelayMinMs = value.toInt()) } }
            )
            ValueSliderRow(
                label = "Slowest reaction",
                value = settings.assistDelayMaxMs.toFloat(),
                range = 60f..200f,
                valueText = "${settings.assistDelayMaxMs} ms",
                steps = 139,
                onChange = { value -> viewModel.update { it.copy(assistDelayMaxMs = value.toInt()) } }
            )
            ValueSliderRow(
                label = "Lock radius",
                value = settings.aimRadiusPx,
                range = 80f..700f,
                valueText = "${settings.aimRadiusPx.toInt()} px",
                onChange = { value -> viewModel.update { it.copy(aimRadiusPx = value) } }
            )
        }

        SectionCard(title = "Feel") {
            ValueSliderRow(
                label = "Sensitivity",
                value = settings.aimSensitivity,
                range = 0.25f..2.0f,
                valueText = "%.2f".format(settings.aimSensitivity),
                onChange = { value -> viewModel.update { it.copy(aimSensitivity = value) } }
            )
            ValueSliderRow(
                label = "Smoothing (ease onto the head)",
                value = settings.aimSmoothing,
                range = 0.15f..1.0f,
                valueText = "%.2f".format(settings.aimSmoothing),
                onChange = { value -> viewModel.update { it.copy(aimSmoothing = value) } }
            )
        }

        SectionCard(title = "Recoil strength") {
            ValueSliderRow(
                label = "Pull strength",
                value = settings.recoilPull,
                range = 0.2f..2.2f,
                valueText = "%.2f".format(settings.recoilPull),
                onChange = { value -> viewModel.update { it.copy(recoilPull = value) } }
            )
            ValueSliderRow(
                label = "Recoil sensitivity",
                value = settings.recoilSensitivity,
                range = 0.3f..2.0f,
                valueText = "%.2f".format(settings.recoilSensitivity),
                onChange = { value -> viewModel.update { it.copy(recoilSensitivity = value) } }
            )
            OutlinedButton(onClick = onOpenRecorder, modifier = Modifier.fillMaxWidth()) {
                Text("Open spray recorder")
            }
        }

        SectionCard(title = "Crosshair") {
            ValueSliderRow(
                label = "Horizontal",
                value = settings.crosshairX,
                range = 0.2f..0.8f,
                valueText = "%.2f".format(settings.crosshairX),
                onChange = { value -> viewModel.update { it.copy(crosshairX = value) } }
            )
            ValueSliderRow(
                label = "Vertical",
                value = settings.crosshairY,
                range = 0.2f..0.8f,
                valueText = "%.2f".format(settings.crosshairY),
                onChange = { value -> viewModel.update { it.copy(crosshairY = value) } }
            )
            ValueSliderRow(
                label = "Size",
                value = settings.crosshairSize,
                range = 0.5f..3.0f,
                valueText = "%.1f".format(settings.crosshairSize),
                onChange = { value -> viewModel.update { it.copy(crosshairSize = value) } }
            )
            val colourLabels = listOf("Green", "Amber", "Blue", "White")
            val colourIndex = when (settings.crosshairColor) {
                0xFFFFC53D.toInt() -> 1
                0xFF3DC8FF.toInt() -> 2
                0xFFFFFFFF.toInt() -> 3
                else -> 0
            }
            OptionChips(colourLabels, colourIndex) { index ->
                val colour = when (index) {
                    1 -> 0xFFFFC53D.toInt()
                    2 -> 0xFF3DC8FF.toInt()
                    3 -> 0xFFFFFFFF.toInt()
                    else -> 0xFF2BE38A.toInt()
                }
                viewModel.update { it.copy(crosshairColor = colour) }
            }
        }

        SectionCard(title = "Status") {
            Text("Accessibility service: " + if (accessibility) "Running" else "Off — aim cannot fire without it")
            Text(
                "Mode: " + when (settings.aimMode) {
                    AimMode.HEADLOCK -> "Head lock"
                    AimMode.ASSIST -> "Upper chest assist"
                    AimMode.OFF -> "Off — boxes only"
                }
            )
            Text(if (settings.masterEnabled) "Master switch: armed" else "Master switch: disarmed — zero touch")
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Suppress("unused")
private val keepLegacySliderImport = SliderRow::class
