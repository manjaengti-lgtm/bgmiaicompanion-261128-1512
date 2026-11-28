package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.SwitchRow
import com.pubg.imobile.ui.theme.AccentGreen

@Composable
fun AimScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val accessibility by viewModel.accessibility.collectAsState()

    ScreenFrame(
        title = "Aim & recoil",
        subtitle = "Every correction is a normal Android drag",
        onBack = onBack
    ) {
        SectionCard(
            title = "Mode",
            body = "Head lock steers at the head point only. Assist steers at the upper body."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    AimMode.OFF to "Off",
                    AimMode.ASSIST to "Assist",
                    AimMode.HEADLOCK to "Head lock"
                ).forEach { (mode, label) ->
                    val active = settings.aimMode == mode
                    ActionButton(
                        text = label,
                        onClick = { viewModel.update { it.copy(aimMode = mode) } },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            SwitchRow(
                label = "Master switch",
                checked = settings.masterEnabled,
                description = "Turns both aim and recoil off without changing any slider"
            ) { value -> viewModel.update { it.copy(masterEnabled = value) } }
            SwitchRow(
                label = "No recoil",
                checked = settings.recoilEnabled,
                description = "Pulls down along the learned spray curve of the selected weapon"
            ) { value -> viewModel.update { it.copy(recoilEnabled = value) } }
            SwitchRow(
                label = "Human jitter",
                checked = settings.jitterEnabled,
                description = "Sub-pixel wobble so corrections are never identical"
            ) { value -> viewModel.update { it.copy(jitterEnabled = value) } }
        }

        SectionCard(title = "Sensitivity") {
            SliderRow(
                label = "Aim sensitivity",
                valueText = "%.2f".format(settings.aimSensitivity),
                value = settings.aimSensitivity,
                range = 0.3f..2.0f
            ) { value -> viewModel.update { it.copy(aimSensitivity = value) } }
            SliderRow(
                label = "Recoil sensitivity",
                valueText = "%.2f".format(settings.recoilSensitivity),
                value = settings.recoilSensitivity,
                range = 0.3f..2.0f
            ) { value -> viewModel.update { it.copy(recoilSensitivity = value) } }
            SliderRow(
                label = "Recoil pull strength",
                valueText = "%.2f".format(settings.recoilPull),
                value = settings.recoilPull,
                range = 0.3f..2.0f
            ) { value -> viewModel.update { it.copy(recoilPull = value) } }
        }

        SectionCard(
            title = "Timing and reach",
            body = "A short delay after a new target is what keeps the lock human-looking."
        ) {
            SliderRow(
                label = "Assist delay from",
                valueText = "${settings.assistDelayMinMs} ms",
                value = settings.assistDelayMinMs.toFloat(),
                range = 20f..200f
            ) { value -> viewModel.update { it.copy(assistDelayMinMs = value.toInt()) } }
            SliderRow(
                label = "Assist delay to",
                valueText = "${settings.assistDelayMaxMs} ms",
                value = settings.assistDelayMaxMs.toFloat(),
                range = 30f..260f
            ) { value -> viewModel.update { it.copy(assistDelayMaxMs = value.toInt()) } }
            SliderRow(
                label = "Lock radius",
                valueText = "${settings.aimRadiusPx.toInt()} px",
                value = settings.aimRadiusPx,
                range = 120f..700f
            ) { value -> viewModel.update { it.copy(aimRadiusPx = value) } }
        }

        SectionCard(title = "Crosshair") {
            SliderRow(
                label = "Horizontal",
                valueText = "%.2f".format(settings.crosshairX),
                value = settings.crosshairX,
                range = 0.2f..0.8f
            ) { value -> viewModel.update { it.copy(crosshairX = value) } }
            SliderRow(
                label = "Vertical",
                valueText = "%.2f".format(settings.crosshairY),
                value = settings.crosshairY,
                range = 0.2f..0.8f
            ) { value -> viewModel.update { it.copy(crosshairY = value) } }
            SliderRow(
                label = "Size",
                valueText = "%.1f".format(settings.crosshairSize),
                value = settings.crosshairSize,
                range = 0.5f..3.0f
            ) { value -> viewModel.update { it.copy(crosshairSize = value) } }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    0xFF2BE38A.toInt() to "Green",
                    0xFFFFC53D.toInt() to "Amber",
                    0xFF3DC8FF.toInt() to "Blue",
                    0xFFFFFFFF.toInt() to "White"
                ).forEach { (colour, label) ->
                    ActionButton(
                        text = label,
                        onClick = { viewModel.update { it.copy(crosshairColor = colour) } },
                        modifier = Modifier.weight(1f),
                        container = androidx.compose.ui.graphics.Color(colour),
                        contentColor = androidx.compose.ui.graphics.Color(0xFF07090C)
                    )
                }
            }
        }

        SectionCard(title = "Status") {
            com.pubg.imobile.ui.components.ValueRow(
                "Accessibility service",
                if (accessibility) "Running" else "Off — aim cannot fire without it"
            )
            com.pubg.imobile.ui.components.ValueRow("Current mode", viewModel.panelLabel())
        }
    }
}
