package com.pubg.imobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.components.ToggleRow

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
    ScreenShell(title = "Sanjoy Hack", subtitle = "External screen reader · nothing inside the game") {
        if (banner != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    banner,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onError,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (settings.masterEnabled) "MASTER · ARMED" else "MASTER · DISARMED",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (settings.masterEnabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
                Text(
                    "One tap arms everything: boxes, head aim and recoil pull. Off means boxes only, zero touch.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ToggleRow(
                    label = if (settings.masterEnabled) "Armed" else "Disarmed",
                    checked = settings.masterEnabled,
                    onChange = onToggleMaster
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onStart,
                enabled = !state.running,
                modifier = Modifier.weight(1f)
            ) { Text("Start AI") }
            OutlinedButton(
                onClick = onStop,
                enabled = state.running,
                modifier = Modifier.weight(1f)
            ) { Text("Stop AI") }
        }

        OutlinedButton(
            onClick = onOpenGame,
            enabled = gameInstalled,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors()
        ) {
            Text(if (gameInstalled) "Open BGMI" else "BGMI not installed")
        }

        SectionCard(title = "Live status") {
            StatRow("AI", if (state.running) state.status else "Off")
            StatRow("Capture", if (state.captureActive) "On" else "Off")
            StatRow("Measured FPS", if (state.running) "%.1f".format(state.fps) else "—", accent = true)
            StatRow("Visible players", state.playerCount.toString())
            StatRow(
                "Top confidence",
                if (state.topConfidence > 0f) "${(state.topConfidence * 100).toInt()}%" else "—"
            )
            StatRow("Inference", if (state.running) "${state.stageInferMs.toInt()} ms" else "—")
            if (state.error != null) {
                Text(
                    state.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (!overlayGranted) {
                Text(
                    "Floating panel permission is off. Tap Permissions to fix it.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        SectionCard(title = "Screens", subtitle = "Everything this app can be tuned for") {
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
                    shape = RoundedCornerShape(12.dp)
                ) { Text(entry.second) }
            }
        }
    }
}
