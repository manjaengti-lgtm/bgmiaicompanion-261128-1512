package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.Provider
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.SliderRow
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.components.ToggleRow

@Composable
fun PerformanceScreen(
    settings: AppSettings,
    state: EngineState,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    ScreenShell(
        title = "Performance",
        subtitle = "Display refresh stays separate from AI processing",
        onBack = onBack
    ) {
        SectionCard(title = "AI processing target", subtitle = "The screen refresh does not change") {
            val targets = listOf(
                "30" to "30 per second — most accurate, coolest",
                "60" to "60 per second",
                "90" to "90 per second — warm",
                "120" to "120 per second — experimental"
            )
            OptionChips(targets, settings.targetFps.toString()) { value ->
                onUpdate { it.copy(targetFps = value.toInt()) }
            }
        }

        SectionCard(title = "Hardware path") {
            OptionChips(
                Provider.ALL.map { it to Provider.label(it) },
                settings.provider
            ) { value -> onUpdate { it.copy(provider = value) } }
        }

        SectionCard(title = "Measured now", subtitle = "Nothing here is reported unless it was measured") {
            StatRow("Processed FPS", if (state.running) "%.1f".format(state.fps) else "—", accent = true)
            StatRow("Inference", if (state.running) "${state.stageInferMs.toInt()} ms" else "—")
            StatRow("Pre-process", if (state.running) "${state.stagePreMs.toInt()} ms" else "—")
            StatRow("Track step", if (state.running) "${state.stagePostMs.toInt()} ms" else "—")
            StatRow("Frames processed", state.framesProcessed.toString())
            StatRow("Frames dropped", state.dropped.toString())
        }

        SectionCard(title = "Safety") {
            ToggleRow(
                label = "Thermal step-down",
                subtitle = "Cuts the target when the phone runs hot",
                checked = settings.thermalStepDown,
                onChange = { value -> onUpdate { it.copy(thermalStepDown = value) } }
            )
            SliderRow(
                label = "Battery guard",
                value = settings.batteryStopPercent.toFloat(),
                range = 5f..40f,
                valueText = "${settings.batteryStopPercent}%",
                steps = 34,
                onChange = { value -> onUpdate { it.copy(batteryStopPercent = value.toInt()) } }
            )
            StatRow("Thermal state", state.thermal)
            StatRow("Battery", "${state.battery}%")
        }
    }
}
