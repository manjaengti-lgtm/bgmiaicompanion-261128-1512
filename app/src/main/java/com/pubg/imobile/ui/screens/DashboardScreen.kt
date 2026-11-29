package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.engine.SceneAnalyzer
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow

@Composable
fun DashboardScreen(state: EngineState, settings: AppSettings, onBack: () -> Unit) {
    ScreenShell(title = "Dashboard", subtitle = "Measured values only", onBack = onBack) {
        SectionCard(title = "Pipeline") {
            StatRow("Backend", state.backend)
            StatRow("Processed FPS", if (state.running) "%.1f".format(state.fps) else "—", accent = true)
            StatRow("Total latency", if (state.running) "${state.latencyMs.toInt()} ms" else "—")
            StatRow("Scene scan", "${state.stageSceneMs.toInt()} ms")
            StatRow("Pre-process", "${state.stagePreMs.toInt()} ms")
            StatRow("Inference", "${state.stageInferMs.toInt()} ms")
            StatRow("Track step", "${state.stagePostMs.toInt()} ms")
            StatRow("Frames processed", state.framesProcessed.toString())
            StatRow("Frames dropped", state.dropped.toString())
        }
        SectionCard(title = "Scene") {
            StatRow("Guess", SceneAnalyzer.sceneLabel(state.scene))
            StatRow("Vision profile", SceneAnalyzer.label(state.profile))
            StatRow("Capture size", if (state.captureW > 0) "${state.captureW} × ${state.captureH}" else "—")
            StatRow("Screen size", if (state.screenW > 0) "${state.screenW} × ${state.screenH}" else "—")
        }
        SectionCard(title = "Detections") {
            StatRow("Visible players", state.playerCount.toString())
            StatRow("Tracked boxes", state.tracks.size.toString())
            StatRow("Top confidence", if (state.topConfidence > 0f) "${(state.topConfidence * 100).toInt()}%" else "—")
            StatRow("Average confidence", if (state.avgConfidence > 0f) "%.2f".format(state.avgConfidence) else "—")
            StatRow("Enemy HP", state.health?.summary() ?: "—")
            StatRow("HP source", state.health?.label ?: "—")
        }
        SectionCard(title = "Device") {
            StatRow("Battery", "${state.battery}%")
            StatRow("Thermal", state.thermal)
            StatRow("Target", "${settings.targetFps} per second")
            StatRow("Aim mode", settings.aimMode.name)
            StatRow("Master", if (settings.masterEnabled) "Armed" else "Disarmed")
        }
    }
}
