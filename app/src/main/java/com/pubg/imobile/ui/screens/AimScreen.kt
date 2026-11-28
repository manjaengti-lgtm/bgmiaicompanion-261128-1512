@file:OptIn(kotlin.ExperimentalStdlibApi::class)

package com.pubg.imobile.ui.screens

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
import com.pubg.imobile.ui.MainViewModel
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
        subtitle = "Head-lock by default, human delay on purpose",
        onBack = onBack
    ) {
        SectionCard(
            title = "Mode",
            body = "Head lock steers at the head point only. Assist steers at the upper body. Every move waits a human amount of time."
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
                description = "Turns both aim and recoil off without stopping the AI"
            ) { value -> viewModel.update { it.copy(masterEnabled = value) } }
            SwitchRow(
                label = "Recoil control",
                checked = settings.recoilEnabled,
                description = "Replays your recorded spray curve, rescaled on every shot"
            ) { value -> viewModel.update { it.copy(recoilEnabled = value) } }
            SwitchRow(
                label = "Human jitter",
                checked = settings.jitterEnabled,
                description = "Sub-pixel wobble so corrections are never identical"
            ) { value -> viewModel.update { it.copy(jitterEnabled = value) } }
        }

        SectionCard(
            title = "Reaction delay",
            body = "The short wait after a new target appears is what keeps the lock human-looking."
        ) {
            SliderRow(
                label = "Fastest wait",
                valueText = "${settings.assistDelayMinMs} ms",
                value = settings.assistDelayMinMs.toFloat(),
                range = 40f..120f
            ) { value -> viewModel.update { it.copy(assistDelayMinMs = value.toInt()) } }
            SliderRow(
                label = "Slowest wait",
                valueText = "${settings.assistDelayMaxMs} ms",
                value = settings.assistDelayMaxMs.toFloat(),
                range = 60f..160f
            ) { value -> viewModel.update { it.copy(assistDelayMaxMs = value.toInt()) } }
        }

        SectionCard(title = "Sensitivity") {
            SliderRow(
                label = "Aim sensitivity",
                valueText = "%.2fx".format(settings.aimSensitivity),
                value = settings.aimSensitivity,
                range = 0.3f..2.0f
            ) { value -> viewModel.update { it.copy(aimSensitivity = value) } }
            SliderRow(
                label = "Aim radius",
                valueText = "${settings.aimRadiusPx.toInt()} px",
                value = settings.aimRadiusPx,
                range = 120f..900f
            ) { value -> viewModel.update { it.copy(aimRadiusPx = value) } }
            SliderRow(
                label = "Recoil sensitivity",
                valueText = "%.2fx".format(settings.recoilSensitivity),
                value = settings.recoilSensitivity,
                range = 0.3f..2.0f
            ) { value -> viewModel.update { it.copy(recoilSensitivity = value) } }
            SliderRow(
                label = "Recoil pull",
                valueText = "%.2fx".format(settings.recoilPull),
                value = settings.recoilPull,
                range = 0.3f..2.5f
            ) { value -> viewModel.update { it.copy(recoilPull = value) } }
        }

        SectionCard(
            title = "Crosshair",
            body = "Where the app believes your crosshair sits, and how big it is drawn."
        ) {
            SliderRow(
                label = "Size",
                valueText = "%.1fx".format(settings.crosshairSize),
                value = settings.crosshairSize,
                range = 0.5f..3f
            ) { value -> viewModel.update { it.copy(crosshairSize = value) } }
            SliderRow(
                label = "Horizontal offset",
                valueText = "${(settings.crosshairX * 100).toInt()}%",
                value = settings.crosshairX,
                range = 0.2f..0.8f
            ) { value -> viewModel.update { it.copy(crosshairX = value) } }
            SliderRow(
                label = "Vertical offset",
                valueText = "${(settings.crosshairY * 100).toInt()}%",
                value = settings.crosshairY,
                range = 0.2f..0.8f
            ) { value -> viewModel.update { it.copy(crosshairY = value) } }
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
