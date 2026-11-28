package com.pubg.imobile.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.SkyBlue
import com.pubg.imobile.ui.theme.WarnAmber
import kotlin.math.max

@Composable
fun DashboardScreen(viewModel: MainViewModel, settings: AppSettings, onBack: () -> Unit) {
    val samples by viewModel.perf.collectAsState()
    val state by viewModel.engine.collectAsState()

    ScreenScaffold(
        title = "Performance dashboard",
        subtitle = "Only measured values — nothing nominal",
        onBack = onBack
    ) {
        SectionCard("Measured right now") {
            StatRow("Processed FPS", "%.1f".format(state.fps))
            StatRow("Target", "${settings.targetFps} FPS")
            StatRow("Inference latency", "%.1f ms".format(state.latencyMs))
            StatRow("Dropped frames", state.dropped.toString())
            StatRow("Thermal", state.thermal, if (state.thermalSeverity >= 3) DangerRed else MaterialColor)
            StatRow("Battery", "${state.battery}%")
        }

        SectionCard("Per-stage latency budget (measured)") {
            StatRow("Scene analysis", "%.1f ms".format(state.stageSceneMs))
            StatRow("Pre-process + letterbox", "%.1f ms".format(state.stagePreMs))
            StatRow("Inference", "%.1f ms".format(state.stageInferMs))
            StatRow("Post-process + track + draw data", "%.1f ms".format(state.stagePostMs))
            Note("Budget guide at 30 FPS is 33 ms per frame in total.")
        }

        SectionCard("FPS history") {
            if (samples.isEmpty()) {
                Note("No samples yet — start the AI first.")
            } else {
                Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                    val maxFps = max(settings.targetFps.toFloat(), samples.maxOf { it.fps }).coerceAtLeast(1f)
                    val stepX = size.width / samples.size.coerceAtLeast(1)
                    var previous = Offset(0f, size.height)
                    samples.forEachIndexed { index, sample ->
                        val y = size.height - (sample.fps / maxFps) * size.height
                        val point = Offset(index * stepX, y)
                        drawLine(SkyBlue, previous, point, strokeWidth = 3f)
                        previous = point
                    }
                    val targetY = size.height - (settings.targetFps / maxFps) * size.height
                    drawLine(WarnAmber, Offset(0f, targetY), Offset(size.width, targetY), strokeWidth = 2f)
                }
            }
        }

        SectionCard("Latency history") {
            if (samples.isEmpty()) {
                Note("No samples yet.")
            } else {
                Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                    val maxLatency = samples.maxOf { it.latency }.coerceAtLeast(1f)
                    val stepX = size.width / samples.size.coerceAtLeast(1)
                    var previous = Offset(0f, size.height)
                    samples.forEachIndexed { index, sample ->
                        val y = size.height - (sample.latency / maxLatency) * size.height
                        val point = Offset(index * stepX, y)
                        drawLine(WarnAmber, previous, point, strokeWidth = 3f)
                        previous = point
                    }
                }
            }
        }

        SectionCard("Thermal and battery over time") {
            if (samples.isEmpty()) {
                Note("No samples yet.")
            } else {
                Canvas(Modifier.fillMaxWidth().height(110.dp)) {
                    val stepX = size.width / samples.size.coerceAtLeast(1)
                    var previousThermal = Offset(0f, size.height)
                    var previousBattery = Offset(0f, size.height)
                    samples.forEachIndexed { index, sample ->
                        val thermalY = size.height - (sample.thermal / 6f).coerceIn(0f, 1f) * size.height
                        val batteryY = size.height - (sample.battery / 100f).coerceIn(0f, 1f) * size.height
                        val thermalPoint = Offset(index * stepX, thermalY)
                        val batteryPoint = Offset(index * stepX, batteryY)
                        drawLine(DangerRed, previousThermal, thermalPoint, strokeWidth = 3f)
                        drawLine(SkyBlue, previousBattery, batteryPoint, strokeWidth = 3f)
                        previousThermal = thermalPoint
                        previousBattery = batteryPoint
                    }
                }
                Note("Red is thermal severity 0–6, blue is battery percent.")
            }
        }

        val recommendation = viewModel.thermalRecommendation()
        if (recommendation != null) {
            SectionCard("Automatic recommendation") {
                Note("Sustained throttle. Stepping down to $recommendation FPS is recommended.")
                com.pubg.imobile.ui.components.GhostButton("Apply $recommendation FPS") {
                    viewModel.setTargetFps(recommendation)
                }
            }
        }
    }
}

private val MaterialColor = androidx.compose.ui.graphics.Color.Unspecified
