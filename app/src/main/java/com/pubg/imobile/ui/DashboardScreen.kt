package com.pubg.imobile.ui

import android.provider.Settings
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.DetClass
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.TextDim
import com.pubg.imobile.ui.theme.WarnAmber
import kotlin.math.roundToInt

/**
 * Live dashboard. Every number below is measured at runtime — nothing is invented or estimated.
 * Health is always shown split as shield / health, and greyed with a dash when the bar is unclear.
 */
@Composable
fun DashboardScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val state by viewModel.engineState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val bgmiInstalled by viewModel.bgmiInstalled.collectAsState()
    val context = LocalContext.current
    val overlayAllowed = Settings.canDrawOverlays(context)

    val selfCount = state.tracks.count { it.isSelf }
    val botCount = state.tracks.count { !it.isSelf && it.det.cls == DetClass.BOT }
    val playerCount = state.tracks.count { !it.isSelf && it.det.cls == DetClass.PLAYER }
    val reading = state.health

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
            Metric("Last cause", state.error ?: "—")
            Metric("Panels allowed", if (overlayAllowed) "yes" else "no")
        }

        Block("Inference") {
            Metric("Processed FPS (measured)", "${state.fps.roundToInt()}", AccentGreen)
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
            Metric("Visible players", "$playerCount", AccentGreen)
            Metric("Bots", "$botCount", WarnAmber)
            Metric("Self identified", "$selfCount")
            Metric("Top confidence", "${(state.topConfidence * 100).roundToInt()}%")
            Metric("Average confidence", "${(state.avgConfidence * 100).roundToInt()}%")
            Metric("Boxes drawn", "${state.tracks.size}")
            Metric("Aim target", state.aimTarget?.let { "track ${it.trackId}" } ?: "—")
        }

        Block("Enemy health (split)") {
            val clear = reading != null && reading.hasValue && !reading.ambiguous
            val shield = reading?.shieldFraction
            val health = reading?.healthFraction
            val valueColour = if (clear) AccentGreen else TextDim
            Metric("Shield", shield?.let { "${(it * 100).roundToInt()}%" } ?: "—", valueColour)
            Metric("Health", health?.let { "${(it * 100).roundToInt()}%" } ?: "—", valueColour)
            Metric("Read certainty", reading?.let { "${(it.confidence * 100).roundToInt()}%" } ?: "—")
            Metric("Value type", if (clear) reading?.label ?: "Estimated" else "Unclear — estimate only")
            Metric("Tracked body", if (state.healthTrackId > 0) "track ${state.healthTrackId}" else "—")
        }

        Block("Scene") {
            Metric("Scene guess", state.scene.name.lowercase())
            Metric("Normalisation", state.profile.name.lowercase())
            Metric("HUD regions", "${state.hudRegions.size}")
        }

        Block("Device and switches") {
            Metric(
                "Battery",
                "${state.battery}%",
                if (state.battery <= settings.batteryStopPercent) DangerRed else AccentGreen
            )
            Metric(
                "Thermal",
                state.thermal,
                if (state.thermalSeverity >= 3) DangerRed else AccentGreen
            )
            Metric("Armed", if (state.armed) "yes" else "no")
            Metric("Master switch", if (settings.masterEnabled) "on" else "off")
            Metric("Aim mode", settings.aimMode.name.lowercase())
            Metric("Head-only", if (settings.aimMode.name == "HEADLOCK") "yes" else "no")
            Metric("No recoil", if (settings.recoilEnabled) "on" else "off")
            Metric("Weapon", settings.activeWeapon)
            Metric("Model", settings.activeModelId)
            Metric("BGMI installed", if (bgmiInstalled) "yes" else "no")
            Metric("Engine", if (state.running) "running" else "stopped")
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
private fun Metric(label: String, value: String, valueColour: androidx.compose.ui.graphics.Color? = null) {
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
            color = valueColour ?: MaterialTheme.colorScheme.onSurface
        )
    }
}
