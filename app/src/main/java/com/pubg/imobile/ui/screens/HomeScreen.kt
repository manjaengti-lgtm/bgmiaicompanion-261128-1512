package com.pubg.imobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.OutlineSoft
import com.pubg.imobile.ui.theme.Surface1
import com.pubg.imobile.ui.theme.TextDim
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary
import com.pubg.imobile.ui.theme.WarnAmber

/**
 * Home. Every card on this screen is drawn by the small private helpers at the bottom of the
 * file, so the screen never depends on a shared widget it cannot see.
 */
@Composable
fun HomeScreen(
    settings: AppSettings,
    state: EngineState,
    banner: String?,
    gameInstalled: Boolean,
    overlayGranted: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onOpenGame: () -> Unit,
    onToggleMaster: (Boolean) -> Unit,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Sanjoy Hack",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )
            Text(
                text = "External screen vision for BGMI · nothing runs inside the game",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (banner != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = banner,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onError,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Panel(
            title = "Master switch",
            subtitle = "One tap arms everything · ARM OFF means boxes only, zero touch"
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (settings.masterEnabled) "ARMED" else "DISARMED",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (settings.masterEnabled) AccentGreen else WarnAmber
                    )
                    Text(
                        text = if (settings.masterEnabled)
                            "Head aim and recoil pull are live."
                        else "Boxes are drawn, no gesture is sent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = settings.masterEnabled,
                    onCheckedChange = onToggleMaster
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onStart,
                enabled = !state.running,
                modifier = Modifier.weight(1f)
            ) { Text("Start AI") }
            OutlinedButton(
                onClick = onStop,
                enabled = state.running,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
            ) { Text("Stop AI") }
        }

        OutlinedButton(
            onClick = onOpenGame,
            enabled = gameInstalled,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (gameInstalled) "Open BGMI" else "BGMI not installed")
        }

        Panel(title = "Live status") {
            StatRow("AI", if (state.running) state.status else "Off")
            StatRow("Capture", if (state.captureActive) "On" else "Off")
            StatRow(
                label = "Processed FPS",
                value = if (state.running) "%.1f".format(state.fps) else "—",
                accent = true
            )
            StatRow("Visible players", state.playerCount.toString())
            StatRow(
                label = "Top confidence",
                value = if (state.topConfidence > 0f) "${(state.topConfidence * 100).toInt()}%" else "—"
            )
            StatRow(
                label = "Inference latency",
                value = if (state.running) "${state.stageInferMs.toInt()} ms" else "—"
            )
            val error = state.error
            if (error != null) {
                Text(
                    text = "Cause: $error",
                    color = DangerRed,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (!overlayGranted) {
                Text(
                    text = "Floating panel permission is off. Tap Permissions to fix it.",
                    color = DangerRed,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Panel(
            title = "Screens",
            subtitle = "Everything this app can be tuned for"
        ) {
            val entries = listOf(
                "detection" to "Detection",
                "performance" to "Performance",
                "aim" to "Aim & head lock",
                "recoil" to "Recoil recorder",
                "panel" to "Floating panel",
                "models" to "Models",
                "dashboard" to "Dashboard",
                "permissions" to "Permissions",
                "log" to "Security log",
                "about" to "About & consent"
            )
            entries.forEach { entry ->
                OutlinedButton(
                    onClick = { onNavigate(entry.first) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(entry.second) }
            }
        }
    }
}

@Composable
private fun Panel(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OutlineSoft),
        colors = CardDefaults.cardColors(containerColor = Surface1)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            content()
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    accent: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextDim,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (accent) AccentGreen else TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
