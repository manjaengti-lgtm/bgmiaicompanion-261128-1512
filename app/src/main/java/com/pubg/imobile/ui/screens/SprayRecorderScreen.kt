package com.pubg.imobile.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.engine.RecordState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.CompanionViewModel
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow
import androidx.compose.runtime.mutableStateOf

@Composable
fun SprayRecorderScreen(
    vm: CompanionViewModel,
    settings: AppSettings,
    state: EngineState,
    record: RecordState,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    var take by remember { mutableIntStateOf(1) }
    var weapon by remember { mutableStateOf(settings.activeWeapon) }
    val curve = if (record.samples.isNotEmpty() && record.weapon == weapon) record.samples
    else vm.previewCurve(weapon).toList()

    ScreenShell(title = "Spray recorder", subtitle = "Three takes per weapon", onBack = onBack) {
        SectionCard(title = "Weapon") {
            SprayProfileRepository.COMMON_WEAPONS.chunked(2).forEach { rowPair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowPair.forEach { name ->
                        OutlinedButton(
                            onClick = { weapon = name; onUpdate { it.copy(activeWeapon = name) } },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (name == weapon) "• $name" else name) }
                    }
                }
            }
            StatRow("Curve", if (vm.isGenericWeapon(weapon)) "Generic default" else "Recorded")
        }

        SectionCard(
            title = "Take",
            subtitle = "Start AI first, then hold a spray in the game while a take runs"
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..3).forEach { index ->
                    OutlinedButton(
                        onClick = { take = index },
                        modifier = Modifier.weight(1f)
                    ) { Text("${if (take == index) "• " else ""}Take $index") }
                }
            }
            Button(
                onClick = { vm.startRecording(weapon, take) },
                enabled = state.running && !record.active,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (record.active) "Recording… ${record.remainingMs} ms" else "Record take $take") }
            Button(
                onClick = { vm.finishRecording(weapon) },
                enabled = record.active,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Stop and keep this take") }
            OutlinedButton(
                onClick = { vm.clearWeapon(weapon) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clear $weapon") }
        }

        SectionCard(title = "Plotted curve", subtitle = "Downward pull per shot, in pixels") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val maximum = (curve.maxOrNull() ?: 1f).coerceAtLeast(1f)
                if (curve.size < 2) return@Canvas
                val stepX = size.width / (curve.size - 1).coerceAtLeast(1)
                for (index in 1 until curve.size) {
                    val x1 = (index - 1) * stepX
                    val x2 = index * stepX
                    val y1 = size.height - (curve[index - 1] / maximum) * size.height
                    val y2 = size.height - (curve[index] / maximum) * size.height
                    drawLine(
                        color = androidx.compose.ui.graphics.Color(0xFF2BE38A),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 3f
                    )
                }
            }
            Text(
                "A take measures how far the picture slid between frames. Longer traces are sharper; " +
                    "the generic default keeps recoil working before anything is recorded.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
