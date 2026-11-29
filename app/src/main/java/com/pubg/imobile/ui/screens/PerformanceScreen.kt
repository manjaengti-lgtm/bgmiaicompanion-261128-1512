package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.Provider
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.SkyBlue

@Composable
fun PerformanceScreen(
    settings: AppSettings,
    state: EngineState,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Performance",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Display refresh stays separate from AI processing",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        PerfCard(
            title = "AI processing target",
            subtitle = "30 is the accuracy default. 120 is experimental."
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(30, 60, 90, 120).forEach { rate ->
                    val active = settings.targetFps == rate
                    Button(
                        onClick = { onUpdate { it.copy(targetFps = rate) } },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(if (rate == 120) "120*" else rate.toString())
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Only the measured rate is ever reported.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PerfCard(
            title = "Hardware path",
            subtitle = "Auto tries the hardware driver first and always falls back to CPU."
        ) {
            Provider.ALL.forEach { value ->
                val active = settings.provider == value
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onUpdate { it.copy(provider = value, preferNnapi = value != Provider.CPU) }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(Provider.label(value))
                    }
                    Text(
                        text = if (active) "in use" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentGreen
                    )
                }
            }
            PerfRow("Loaded backend", state.backend)
        }

        PerfCard(
            title = "Measured now",
            subtitle = "Nothing here is reported unless it was measured"
        ) {
            PerfRow(
                label = "Processed FPS",
                value = if (state.running) "%.1f".format(state.fps) else "—",
                color = if (state.running) SkyBlue else MaterialTheme.colorScheme.onSurfaceVariant
            )
            PerfRow("Inference", if (state.running) "${state.stageInferMs.toInt()} ms" else "—")
            PerfRow("Pre-process", if (state.running) "${state.stagePreMs.toInt()} ms" else "—")
            PerfRow("Scene analysis", if (state.running) "${state.stageSceneMs.toInt()} ms" else "—")
            PerfRow("Track step", if (state.running) "${state.stagePostMs.toInt()} ms" else "—")
            PerfRow("Total latency", if (state.running) "${state.latencyMs.toInt()} ms" else "—")
            PerfRow("Frames processed", state.framesProcessed.toString())
            PerfRow("Frames dropped", state.dropped.toString())
        }

        PerfCard(title = "Safety") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Thermal step-down",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Cuts the target when the phone runs hot",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.thermalStepDown,
                    onCheckedChange = { value -> onUpdate { it.copy(thermalStepDown = value) } }
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Battery guard", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "${settings.batteryStopPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBlue
                )
            }
            Slider(
                value = settings.batteryStopPercent.toFloat(),
                onValueChange = { value -> onUpdate { it.copy(batteryStopPercent = value.toInt()) } },
                valueRange = 5f..40f
            )
            PerfRow("Thermal state", state.thermal)
            PerfRow("Battery", "${state.battery}%")
        }

        PerfCard(
            title = "Recommendation",
            subtitle = recommendationText(
                thermalSeverity = state.thermalSeverity,
                battery = state.battery,
                targetFps = settings.targetFps
            )
        ) {
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun PerfCard(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun PerfRow(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = color)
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
