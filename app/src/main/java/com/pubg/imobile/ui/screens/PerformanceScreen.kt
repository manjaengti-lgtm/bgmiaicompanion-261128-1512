package com.pubg.imobile.ui.screens

import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.LabeledSlider
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.components.ToggleRow

@Composable
fun PerformanceScreen(viewModel: MainViewModel, settings: AppSettings, onBack: () -> Unit) {
    val state by viewModel.engine.collectAsState()
    val context = LocalContext.current
    val refreshRate: Float = remember(context) {
        runCatching {
            val manager = context.getSystemService(WindowManager::class.java)
            manager?.defaultDisplay?.refreshRate ?: 0f
        }.getOrDefault(0f)
    }

    ScreenScaffold(
        title = "Processing performance",
        subtitle = "Display refresh stays separate from AI processing",
        onBack = onBack
    ) {
        SectionCard("Processing target") {
            val options = listOf("30", "60", "90", "120")
            val selectedIndex = options.indexOf(settings.targetFps.toString()).coerceAtLeast(0)
            OptionChips(options = options, selected = selectedIndex) { index ->
                viewModel.setTargetFps(options[index].toInt())
            }
            Note("30 FPS is the default because it keeps the frame time high for accuracy. 120 is experimental.")
        }

        SectionCard("Measured right now") {
            StatRow("Display refresh rate", if (refreshRate > 0f) "%.0f Hz".format(refreshRate) else "unknown")
            StatRow("Processed AI FPS (measured)", "%.1f".format(state.fps))
            StatRow("Inference latency (measured)", "%.1f ms".format(state.latencyMs))
            StatRow("Dropped frames total", state.dropped.toString())
            StatRow("Dropped in the last second", state.dropsPerSecond.toString())
            StatRow("Queue", "bounded, drop-oldest")
        }

        SectionCard("Thermal guard") {
            ToggleRow(
                label = "Recommend stepping FPS down",
                description = "Suggests a lower target once the device reports sustained throttling.",
                checked = settings.thermalStepDown
            ) { value -> viewModel.setThermalStepDown(value) }
            val recommendation = viewModel.thermalRecommendation()
            StatRow("Thermal status", state.thermal)
            if (recommendation != null) {
                Note("Recommendation: step down to $recommendation FPS.")
            }
        }

        SectionCard("Battery guard") {
            LabeledSlider(
                label = "Suggest stopping below",
                value = settings.batteryStopPercent.toFloat(),
                range = 5f..40f,
                valueText = "${settings.batteryStopPercent}%"
            ) { value -> viewModel.update { it.copy(batteryStopPercent = value.toInt()) } }
            StatRow("Battery now", "${state.battery}%")
        }

        SectionCard("Execution provider") {
            ToggleRow(
                label = "Prefer NNAPI / hardware",
                description = "Off forces the CPU path. XNNPACK and CPU stay as the fallback chain.",
                checked = settings.preferNnapi
            ) { value -> viewModel.setPreferNnapi(value) }
            StatRow("Backend in use", state.backend)
        }

        SectionCard("Humanisation") {
            ToggleRow(
                label = "Sub-pixel jitter",
                description = "Varies gestures slightly per shot so drags are not mouse-linear.",
                checked = settings.jitterEnabled
            ) { value -> viewModel.setJitter(value) }
        }
    }
}
