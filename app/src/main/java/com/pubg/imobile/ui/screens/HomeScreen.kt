package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.BgmiLauncher
import com.pubg.imobile.engine.SceneAnalyzer
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.Routes
import com.pubg.imobile.ui.components.ClickableTile
import com.pubg.imobile.ui.components.DangerButton
import com.pubg.imobile.ui.components.EmptyState
import com.pubg.imobile.ui.components.Panel
import com.pubg.imobile.ui.components.PrimaryButton
import com.pubg.imobile.ui.components.SecondaryButton
import com.pubg.imobile.ui.components.SectionTitle
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.components.StatusDot
import com.pubg.imobile.ui.components.Tag

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit,
    onRequestCapture: () -> Unit
) {
    val context = LocalContext.current
    val engineState by viewModel.engine.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val installed by viewModel.installed.collectAsState()

    val bgmiInstalled = remember(context) { BgmiLauncher.isInstalled(context) }
    val accessibilityOn = remember(context) { CompanionAccessibilityService.isEnabled(context) }
    val overlayOn = remember(context) { android.provider.Settings.canDrawOverlays(context) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "BGMI AI COMPANION",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "no root · no memory · no injection",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusDot(if (engineState.running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
        }

        Panel {
            SectionTitle("Status")
            StatRow(
                "Engine",
                if (engineState.running) "Running" else engineState.status,
                if (engineState.running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            StatRow("Capture", if (engineState.captureActive) "Active" else "Off")
            StatRow("Backend", engineState.backend)
            StatRow("Vision profile", SceneAnalyzer.label(engineState.profile))
            StatRow("Processed FPS", "%.1f".format(engineState.fps))
            StatRow("Inference latency", "%.1f ms".format(engineState.latencyMs))
            StatRow("Visible players", engineState.playerCount.toString())
            StatRow("Model", settings.activeModelId)
            if (engineState.error != null) {
                Text(
                    engineState.error ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (engineState.running) {
            DangerButton("Stop AI", onClick = viewModel::stopAll)
        } else {
            PrimaryButton("Start AI", onClick = onRequestCapture)
        }

        SecondaryButton(
            text = if (bgmiInstalled) "Open BGMI" else "BGMI not installed",
            enabled = bgmiInstalled,
            onClick = { BgmiLauncher.launch(context) }
        )

        if (installed.isEmpty()) {
            Panel {
                SectionTitle("No model yet")
                Text(
                    "Download a detection model before starting, otherwise the engine has nothing to run.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SecondaryButton("Open model manager", onClick = { onNavigate(Routes.MODELS) })
            }
        }

        if (!overlayOn || !accessibilityOn) {
            Panel {
                SectionTitle("Missing permissions")
                if (!overlayOn) {
                    Text(
                        "Floating panel permission is off — the app still runs but nothing is drawn over the game.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!accessibilityOn) {
                    Text(
                        "Accessibility service is off — ${if (settings.aimMode == AimMode.OFF) "aim is disabled anyway" else "head-lock and recoil cannot send touches"}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SecondaryButton("Fix in permissions", onClick = { onNavigate(Routes.PERMISSIONS) })
            }
        }

        Panel {
            SectionTitle("Setup")
            ClickableTile("Models", "Download and pick the detector", onClick = { onNavigate(Routes.MODELS) })
            ClickableTile("Detection accuracy", "Per-class confidence, NMS, upscale pass", onClick = { onNavigate(Routes.DETECTION) })
            ClickableTile("Processing FPS", "30 / 60 / 90 / 120 target", onClick = { onNavigate(Routes.PERFORMANCE) })
            ClickableTile("Floating panel", "Transparency, size, snap, colours", onClick = { onNavigate(Routes.PANEL) })
            ClickableTile("Aim & recoil", "Mode, sensitivity, weapon profiles", onClick = { onNavigate(Routes.AIM) })
            ClickableTile("Performance dashboard", "FPS, latency, drops, thermal, battery", onClick = { onNavigate(Routes.DASHBOARD) })
            ClickableTile("Permissions", "Overlay, accessibility, battery, capture", onClick = { onNavigate(Routes.PERMISSIONS) })
            ClickableTile("Security log", "Typed events with timestamps", onClick = { onNavigate(Routes.LOG) })
            ClickableTile("About & honesty notes", "What is measured, what is estimated", onClick = { onNavigate(Routes.ABOUT) })
        }

        Panel {
            SectionTitle("Live summary")
            if (engineState.tracks.isEmpty()) {
                EmptyState("Nothing detected in the last frame.")
            } else {
                engineState.tracks.take(8).forEach { track ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .background(
                                    Color(
                                        if (track.isSelf) settings.colorSelf
                                        else if (track.det.cls == com.pubg.imobile.model.DetClass.BOT) settings.colorBot
                                        else if (track.det.cls == com.pubg.imobile.model.DetClass.BEAST) settings.colorBeast
                                        else settings.colorPlayer
                                    ),
                                    CircleShape
                                )
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "#${track.id} ${track.det.cls.name.lowercase()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Tag("${(track.det.confidence * 100).toInt()}%")
                        if (track.det.headEstimated) {
                            Spacer(Modifier.size(4.dp))
                            Tag("head est", MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
            val thermal = viewModel.thermalRecommendation()
            if (thermal != null) {
                Text(
                    "Thermal throttling — recommended target ${thermal} FPS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                SecondaryButton("Apply ${thermal} FPS") { viewModel.setTargetFps(thermal) }
            }
            if (viewModel.batteryRecommendation()) {
                Text(
                    "Battery at ${engineState.battery}% — below your stop threshold of ${settings.batteryStopPercent}%.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Text(
            "Aim mode: ${settings.aimMode.name.lowercase()} · Recoil: ${if (settings.recoilEnabled) "on" else "off"} · Master: ${if (settings.masterEnabled) "on" else "off"}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .padding(10.dp)
        )
        Spacer(Modifier.height(12.dp))
    }
}

private fun <T> remember(key: T, calculation: () -> Boolean): Boolean =
    androidx.compose.runtime.remember(key) { calculation() }
