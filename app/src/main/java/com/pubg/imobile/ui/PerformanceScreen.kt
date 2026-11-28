package com.pubg.imobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.Provider
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.SwitchRow
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.SkyBlue
import androidx.compose.foundation.layout.padding

@Composable
fun PerformanceScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val state by viewModel.engine.collectAsState()
    val samples by viewModel.perf.collectAsState()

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
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.update { it.copy(provider = value, preferNnapi = value != Provider.CPU) } },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(Provider.label(value), style = MaterialTheme.typography.bodyMedium)
                    }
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
            SwitchRow(
                label = "Thermal step-down",
                checked = settings.thermalStepDown,
                description = "Drops the AI rate a notch when the phone runs hot"
            ) { value -> viewModel.update { it.copy(thermalStepDown = value) } }
            SliderRow(
                label = "Low battery warning",
                valueText = "${settings.batteryStopPercent}%",
                value = settings.batteryStopPercent.toFloat(),
                range = 5f..40f
            ) { value -> viewModel.update { it.copy(batteryStopPercent = value.toInt()) } }
        }

        SectionCard(title = "Live measurements") {
            ValueRow("Measured FPS", "%.1f".format(state.fps), SkyBlue)
            ValueRow("Latency", "%.1f ms".format(state.latencyMs))
            ValueRow("Dropped frames", state.dropped.toString())
            ValueRow("Battery", "${state.battery}%")
            ValueRow("Thermal", state.thermal)
            ValueRow("Stage: scene / pre / infer", "%.1f / %.1f / %.1f ms".format(
                state.stageSceneMs, state.stagePreMs, state.stageInferMs
            ))
            Spacer(Modifier.height(8.dp))
            if (samples.isEmpty()) {
                Text(
                    "Start the AI to collect measurements.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val recent = samples.takeLast(40)
                val peak = recent.maxOf { it.fps }.coerceAtLeast(1f)
                Row(
                    modifier = Modifier.fillMaxWidth().height(72.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    recent.forEach { sample ->
                        val fraction = (sample.fps / peak).coerceIn(0.05f, 1f)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height((64 * fraction).dp)
                                    .background(
                                        if (sample.thermal >= 3) MaterialTheme.colorScheme.error else AccentGreen,
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Peak in window: %.1f FPS · latest latency %.1f ms".format(peak, recent.last().latency),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SectionCard(title = "Recommendation", body = viewModel.recommendation()) {
            Spacer(Modifier.height(2.dp))
            Spacer(Modifier.width(0.dp))
        }
    }
}
