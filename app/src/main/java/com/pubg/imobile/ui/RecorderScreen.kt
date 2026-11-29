package com.pubg.imobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SprayProfile
import com.pubg.imobile.ui.components.ScreenFrame
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Spray recorder. Three takes per weapon are measured from live frames, plotted, and stored.
 * A weapon with no stored takes falls back to the generic default curve.
 *
 * The saved curves are read straight from [SprayProfileRepository] so the map type is always
 * `Map<String, SprayProfile>` and never depends on a view-model flow signature.
 */
@Composable
fun RecorderScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val container = remember(context) {
        (context.applicationContext as CompanionApp).container
    }
    val engine = remember(container) { container.engine }
    val sprays = remember(container) { container.sprays }
    val securityLog = remember(container) { container.securityLog }

    val record by engine.record.collectAsState()
    val profilesFlow = remember(sprays) { sprays.profiles }
    val profiles by profilesFlow.collectAsState()
    val engineState by engine.state.collectAsState()
    val scope = rememberCoroutineScope()

    var weapon by remember { mutableStateOf(SprayProfileRepository.COMMON_WEAPONS.first()) }
    var take by remember(weapon) { mutableIntStateOf(1) }
    var message by remember { mutableStateOf<String?>(null) }

    val recording = record.active
    val stored: SprayProfile? = profiles[weapon]
    val storedCurve: List<Float> = stored?.takeIf { !it.generic }?.samples?.map { it.dy }.orEmpty()

    fun startTake() {
        if (recording) {
            engine.finishRecording()
            return
        }
        if (!engineState.captureActive) {
            message = "Start the AI on the Home screen first — a take is measured from live frames."
            return
        }
        val thisWeapon = weapon
        val thisTake = take
        message = null
        engine.startRecording(thisWeapon, thisTake)
        scope.launch {
            engine.record.first { !it.active }
            val samples = engine.finishRecording()
            if (samples.size >= 3) {
                sprays.record(thisWeapon, samples)
                securityLog.log(
                    SecurityEventType.SPRAY_RECORDED,
                    "INFO",
                    "weapon" to thisWeapon,
                    "take" to thisTake.toString(),
                    "samples" to samples.size.toString()
                )
                message = "Take $thisTake stored — ${samples.size} samples for $thisWeapon."
                if (thisTake < 3) take = thisTake + 1
            } else {
                message = "Take was too short — hold fire for about three seconds."
            }
        }
    }

    ScreenFrame(
        title = "Spray recorder",
        subtitle = "Learns the real climb of a weapon from live drags",
        onBack = onBack
    ) {
        Block(
            title = "How to record",
            note = "Stand still, aim at a wall, press Record, then hold fire and do not drag. " +
                "Repeats are rescaled per shot so it never looks machine-perfect. " +
                "A weapon with no takes falls back to the generic default curve."
        ) {
            Text(
                "Start the AI, hold fire for about three seconds, then stop.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Block(title = "Weapon", note = "The chosen weapon is also what no-recoil uses in a match.") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SprayProfileRepository.COMMON_WEAPONS.take(4).forEach { item ->
                    FilterChip(
                        selected = weapon == item,
                        onClick = { weapon = item },
                        label = { Text(item) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SprayProfileRepository.COMMON_WEAPONS.drop(4).forEach { item ->
                    FilterChip(
                        selected = weapon == item,
                        onClick = { weapon = item },
                        label = { Text(item) }
                    )
                }
            }
        }

        Block(title = "Take", note = "Up to three takes per weapon.") {
            Line("Weapon", weapon)
            Line("Take", "$take of 3")
            Line("Time left", "${record.remainingMs / 1000f} s")
            Line("Capture", if (engineState.captureActive) "Live" else "Not running")
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { startTake() },
                    modifier = Modifier.weight(1f)
                ) { Text(if (recording) "Stop take" else "Record take $take") }
                OutlinedButton(
                    onClick = { sprays.clearWeapon(weapon) },
                    modifier = Modifier.weight(1f)
                ) { Text("Clear weapon") }
            }
            if (recording) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Recording — ${record.remainingMs / 1000f} s left",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            message?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Block(
            title = "Curve — $weapon",
            note = when {
                stored == null || stored.generic -> "Generic default curve in use."
                else -> "Your curve, ${stored.recordings} take(s) stored, ${stored.samples.size} samples."
            }
        ) {
            val shown = storedCurve.takeLast(40)
            val peak = shown.maxOrNull()?.coerceAtLeast(1f) ?: 1f
            if (shown.isEmpty()) {
                Text(
                    "No samples yet — record a take to see the climb.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().height(70.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    shown.forEach { value ->
                        val fraction = (value / peak).coerceIn(0.05f, 1f)
                        Box(
                            Modifier
                                .weight(1f)
                                .height((62 * fraction).dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }
            }
        }

        Block(title = "Saved profiles") {
            if (profiles.isEmpty()) {
                Text(
                    "Nothing recorded yet — the generic curve is used until you record one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                profiles.values.sortedBy { it.weapon }.forEach { profile ->
                    Line(profile.weapon, "${profile.samples.size} samples · ${profile.recordings} takes")
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { sprays.clearWeapon(profile.weapon) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Clear ${profile.weapon}") }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun Block(
    title: String,
    note: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (note != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun Line(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
