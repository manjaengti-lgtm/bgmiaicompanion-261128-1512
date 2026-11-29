package com.pubg.imobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.Provider
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ToggleRow
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.SkyBlue
import kotlinx.coroutines.delay

@Composable
fun PerformanceScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val state by viewModel.engineState.collectAsState()
    val history = remember { mutableStateListOf<Float>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(400)
            if (viewModel.engineState.value.running) {
                history.add(viewModel.engineState.value.fps)
                if (history.size > 40) history.removeAt(0)
            } else if (history.isNotEmpty()) {
                history.clear()
            }
        }
    }

    ScreenFrame(
        title = "Performance",
        subtitle = "Every rate below is measured, never assumed",
        onBack = onBack
    ) {
        SectionCard(
            title = "Target AI frames",
            body = "Display refresh and AI rate are separate. 30 is the accuracy default."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(30, 60, 90, 120).forEach { rate ->
                    val active = settings.targetFps == rate
                    ActionButton(
                        text = if (rate == 120) "120*" else rate.toString(),
                        onClick = { viewModel.update { it.copy(targetFps = rate) } },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "*120 is experimental — the budget is smaller than one inference on most scenes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard(title = "Runtime") {
            Provider.ALL.forEach { value ->
                val active = settings.provider == value
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionButton(
                        text = Provider.label(value),
                        onClick = {
                            viewModel.update { it.copy(provider = value, preferNnapi = value != Provider.CPU) }
                        },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (active) "in use" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentGreen
                    )
                }
            }
            ValueRow("Loaded backend", state.backend)
        }

        SectionCard(title = "Protection") {
            ToggleRow(
                label = "Thermal step-down",
                description = "Drops the AI rate a notch when the phone runs hot",
                checked = settings.thermalStepDown
            ) { value -> viewModel.update { it.copy(thermalStepDown = value) } }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Low battery warning", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${settings.batteryStopPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBlue
                )
            }
            Slider(
                value = settings.batteryStopPercent.toFloat(),
                onValueChange = { value -> viewModel.update { it.copy(batteryStopPercent = value.toInt()) } },
                valueRange = 5f..40f
            )
        }

        SectionCard(title = "Live measurements") {
            ValueRow("Measured FPS", "%.1f".format(state.fps), SkyBlue)
            ValueRow("Latency", "%.1f ms".format(state.latencyMs))
            ValueRow("Dropped frames", state.dropped.toString())
            ValueRow("Frames processed", state.framesProcessed.toString())
            ValueRow("Battery", "${state.battery}%")
            ValueRow("Thermal", state.thermal)
            ValueRow(
                "Stage: scene / pre / infer",
                "%.1f / %.1f / %.1f ms".format(state.stageSceneMs, state.stagePreMs, state.stageInferMs)
            )
            Spacer(Modifier.height(8.dp))
            if (history.isEmpty()) {
                Text(
                    "Start the AI to collect measurements.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val recent = history.toList()
                val peak = (recent.maxOrNull() ?: 1f).coerceAtLeast(1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    recent.forEach { fps ->
                        val fraction = (fps / peak).coerceIn(0.05f, 1f)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height((64 * fraction).dp)
                                    .background(
                                        if (state.thermalSeverity >= 3) MaterialTheme.colorScheme.error
                                        else AccentGreen,
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Peak in window: %.1f FPS · latest latency %.1f ms".format(peak, state.latencyMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SectionCard(
            title = "Recommendation",
            body = recommendationText(
                thermalSeverity = state.thermalSeverity,
                battery = state.battery,
                targetFps = settings.targetFps
            )
        ) {
            Spacer(Modifier.height(2.dp))
        }
    }
}

private fun recommendationText(thermalSeverity: Int, battery: Int, targetFps: Int): String = when {
    battery in 1..12 -> "Battery is at $battery% — drop to 30 per second or stop soon."
    thermalSeverity >= 5 -> "Phone is in emergency thermal state — run 30 and let it cool."
    thermalSeverity >= 4 -> "Phone is critically hot — step down to 30 now."
    thermalSeverity >= 3 -> "Phone is hot — 30 is the safe target."
    thermalSeverity == 2 -> "Phone is warming up — 60 is safer than $targetFps."
    targetFps >= 90 -> "Cool enough for $targetFps; watch the dropped-frame count."
    else -> "Holding fine at $targetFps. Raise it only while the phone stays cool."
}
