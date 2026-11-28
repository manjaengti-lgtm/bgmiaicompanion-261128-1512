package com.pubg.imobile.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.SpraySample
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.GhostButton
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.PrimaryButton
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.theme.AccentGreen
import kotlin.math.abs

@Composable
fun RecorderScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val profiles by viewModel.sprays.collectAsState()
    val weapons = viewModel.weapons
    val weapon = settings.activeWeapon

    val samples = remember { mutableStateListOf<SpraySample>() }
    var recording by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var lastY by remember { mutableFloatStateOf(0f) }

    val storedCurve = profiles[weapon]?.samples?.map { it.dy } ?: emptyList()

    ScreenScaffold(
        title = "Spray recorder",
        subtitle = "Hold and drag downward to imitate a burst",
        onBack = onBack
    ) {
        SectionCard("Weapon") {
            OptionChips(
                options = weapons,
                selected = weapons.indexOf(weapon).coerceAtLeast(0)
            ) { index -> viewModel.setWeapon(weapons[index]); samples.clear() }
            StatRow("Recordings", viewModel.recordingsFor(weapon).toString())
            StatRow("Curve", if (viewModel.isGeneric(weapon)) "generic fallback" else "recorded")
        }

        SectionCard("Record", "Three takes per weapon fill the profile.") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                    .pointerInput(weapon) {
                        detectDragGestures(
                            onDragStart = {
                                samples.clear()
                                recording = true
                                startedAt = SystemClock.elapsedRealtime()
                                lastY = it.y
                            },
                            onDragEnd = { recording = false },
                            onDragCancel = { recording = false }
                        ) { change, _ ->
                            val now = change.position.y
                            val delta = now - lastY
                            if (abs(delta) >= 0.8f) {
                                val elapsed = SystemClock.elapsedRealtime() - startedAt
                                if (elapsed <= 3000L) {
                                    val t = (elapsed / 3000f).coerceIn(0f, 1f)
                                    samples.add(SpraySample(t = t, dy = delta))
                                    lastY = now
                                }
                            }
                            change.consume()
                        }
                    }
                    .padding(12.dp)
            ) {
                Text(
                    if (recording) "Recording… ${samples.size} samples"
                    else "Press here and drag down",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(
                    text = "Save take (${samples.size})",
                    onClick = {
                        viewModel.recordSpray(weapon, samples.toList())
                        samples.clear()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = samples.size >= 3
                )
                GhostButton(
                    text = "Clear",
                    onClick = { samples.clear() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SectionCard("Stored curve") {
            if (storedCurve.isEmpty()) {
                Note("Nothing recorded yet for $weapon — the generic curve is used.")
            } else {
                Canvas(Modifier.fillMaxWidth().height(110.dp)) {
                    val maxValue = storedCurve.maxOrNull() ?: 1f
                    val stepX = size.width / (storedCurve.size - 1).coerceAtLeast(1)
                    var previous = Offset(0f, size.height)
                    storedCurve.forEachIndexed { index, value ->
                        val point = Offset(
                            index * stepX,
                            size.height - (value / maxValue.coerceAtLeast(0.01f)) * size.height * 0.9f
                        )
                        drawLine(AccentGreen, previous, point, strokeWidth = 3f)
                        previous = point
                    }
                }
            }
            GhostButton("Delete recorded curve for $weapon") { viewModel.clearSpray(weapon) }
            if (Color.Transparent != Color.Unspecified) Spacer(Modifier.height(2.dp))
            Note(
                "The recorded samples replace the generic curve and are replayed with a small random " +
                    "rescale per shot, so no two drags are identical."
            )
        }
    }
}
