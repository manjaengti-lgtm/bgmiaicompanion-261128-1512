package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.engine.SceneAnalyzer
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.DetClass
import kotlin.math.roundToInt

/**
 * Live dashboard. Every value here is measured at runtime — nothing is estimated or invented.
 */
@Composable
fun DashboardScreen(state: EngineState, settings: AppSettings, onBack: () -> Unit) {
    val selfCount = state.tracks.count { it.isSelf }
    val botCount = state.tracks.count { it.det.cls == DetClass.BOT }
    val playerCount = state.tracks.count { !it.isSelf && it.det.cls == DetClass.PLAYER }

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
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(
            text = "Only measured values. Nothing here is estimated.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        Block("Capture") {
            Metric("Capture state", if (state.captureActive) "Live" else "Not capturing")
            Metric("Capture size", if (state.captureW > 0) "${state.captureW}×${state.captureH}" else "—")
            Metric("Screen size", if (state.screenW > 0) "${state.screenW}×${state.screenH}" else "—")
            Metric("Status", state.status)
            state.error?.let { Metric("Last cause", it) }
        }

        Block("Inference") {
            Metric("Processed FPS (measured)", "${state.fps.roundToInt()}")
            Metric("Frame latency", "${state.latencyMs.roundToInt()} ms")
            Metric("Pre-processing", "${state.stagePreMs.roundToInt()} ms")
            Metric("Inference", "${state.stageInferMs.roundToInt()} ms")
            Metric("Post-processing", "${state.stagePostMs.roundToInt()} ms")
            Metric("Scene analysis", "${state.stageSceneMs.roundToInt()} ms")
            Metric("Frames processed", "${state.framesProcessed}")
            Metric("Dropped frames", "${state.dropped} (${state.dropsPerSecond}/s)")
            Metric("Backend", state.backend)
            Metric("Target rate", "${settings.targetFps} FPS")
        }

        Block("Detections") {
            Metric("Visible players", "$playerCount")
            Metric("Bots", "$botCount")
            Metric("Self identified", "$selfCount")
            Metric("Top confidence", "${(state.topConfidence * 100).roundToInt()}%")
            Metric("Average confidence", "${(state.avgConfidence * 100).roundToInt()}%")
            Metric("Boxes drawn", "${state.tracks.size}")
            Metric("Aim target", state.aimTarget?.let { "track ${it.trackId}" } ?: "—")
        }

        Block("Scene") {
            Metric("Scene guess", SceneAnalyzer.sceneLabel(state.scene))
            Metric("Normalisation", SceneAnalyzer.label(state.profile))
            Metric("HUD regions", "${state.hudRegions.size}")
        }

        Block("Device") {
            Metric("Battery", "${state.battery}%")
            Metric("Thermal", state.thermal)
            Metric("Armed", if (state.armed) "Yes" else "No")
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Block(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
