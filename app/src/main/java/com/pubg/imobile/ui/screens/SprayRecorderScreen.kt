package com.pubg.imobile.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.model.SpraySample

/**
 * Records three takes per weapon. The vertical shift of the picture is measured while you
 * spray, so the curve is recorded from the real weapon, not invented. A single weapon can
 * be cleared without touching the others.
 */
@Composable
fun SprayRecorderScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as CompanionApp).container
    val record by container.engine.record.collectAsStateWithLifecycle()
    val profiles by container.sprays.profiles.collectAsStateWithLifecycle()
    val engineState by container.engine.state.collectAsStateWithLifecycle()

    var weapon by remember { mutableStateOf("M416") }
    var take by remember { mutableStateOf(1) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(record.finished, record.samples) {
        if (record.finished && record.samples.size >= 3) {
            val raw = record.samples
            val span = (raw.size - 1).coerceAtLeast(1).toFloat()
            val samples = raw.mapIndexed { index, dy -> SpraySample(t = index / span, dy = dy) }
            container.sprays.record(weapon, samples)
            message = "Take $take stored for $weapon"
            take = (take + 1).coerceAtMost(3)
        }
    }

    val stored = profiles[weapon]
    val curve = stored?.samples?.map { it.dy }
        ?: if (record.active) record.samples else emptyList()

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
                text = "Recoil recorder",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Text(
            text = "Spray at a wall with the weapon, three takes. The picture shift is measured per frame.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { weapon = "M416" }) { Text("M416") }
            OutlinedButton(onClick = { weapon = "AKM" }) { Text("AKM") }
            OutlinedButton(onClick = { weapon = "Beryl M762" }) { Text("Beryl") }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { weapon = "M249" }) { Text("M249") }
            OutlinedButton(onClick = { weapon = "UMP45" }) { Text("UMP45") }
            OutlinedButton(onClick = { weapon = "Vector" }) { Text("Vector") }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Weapon: $weapon",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            if (curve.size < 3) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No curve yet for $weapon",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val lineColour = MaterialTheme.colorScheme.primary
                val maxValue = (curve.maxOrNull() ?: 1f).coerceAtLeast(1f)
                Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                    var previous: Offset? = null
                    curve.forEachIndexed { index, value ->
                        val x = size.width * index / (curve.size - 1).coerceAtLeast(1)
                        val y = size.height - (value / maxValue) * size.height
                        val point = Offset(x, y)
                        previous?.let { start ->
                            drawLine(color = lineColour, start = start, end = point, strokeWidth = 3f)
                        }
                        previous = point
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (record.active) {
                "Recording take ${record.take} — ${record.remainingMs} ms left"
            } else {
                "Next take: $take of 3   ·   samples: ${stored?.samples?.size ?: 0}"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (stored == null || stored.generic) {
            Text(
                text = "This weapon still uses the generic default pull.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (!engineState.running || !engineState.captureActive) {
                    message = "Start the AI first — recording needs live frames"
                } else {
                    message = null
                    container.engine.startRecording(weapon, take)
                }
            },
            enabled = !record.active,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (record.active) "Recording…" else "Record take $take")
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                container.sprays.clearWeapon(weapon)
                take = 1
                message = "Cleared $weapon"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear this weapon")
        }

        message?.let { text ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "Known weapons: " + SprayProfileRepository.COMMON_WEAPONS.joinToString(", "),
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(Modifier.height(24.dp))
    }
}
