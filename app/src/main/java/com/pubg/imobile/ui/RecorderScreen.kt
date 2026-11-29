package com.pubg.imobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun RecorderScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val engine = remember(context) {
        (context.applicationContext as CompanionApp).container.engine
    }
    val record by engine.record.collectAsState()
    val profiles by viewModel.sprays.collectAsState()
    val engineState by viewModel.engineState.collectAsState()
    val scope = rememberCoroutineScope()

    var weapon by remember { mutableStateOf(SprayProfileRepository.COMMON_WEAPONS.first()) }
    var take by remember(weapon) { mutableIntStateOf(1) }
    var message by remember { mutableStateOf<String?>(null) }

    val stored = profiles[weapon]
    val storedCurve = stored?.takeIf { !it.generic }?.samples?.map { it.dy }.orEmpty()
    val curve = if (record.samples.isNotEmpty() && !record.active) record.samples
    else if (record.active) storedCurve
    else storedCurve
    val recording = record.active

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
                viewModel.recordSpray(thisWeapon, samples)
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
        SectionCard(
            title = "Weapon",
            body = "The chosen weapon is also what no-recoil uses in a match."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SprayProfileRepository.COMMON_WEAPONS.take(4).forEach { item ->
                    val active = weapon == item
                    ActionButton(
                        text = item,
                        onClick = { weapon = item },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SprayProfileRepository.COMMON_WEAPONS.drop(4).forEach { item ->
                    val active = weapon == item
                    ActionButton(
                        text = item,
                        onClick = { weapon = item },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        SectionCard(title = "Record", body = "Start the AI, hold fire for about three seconds, then stop.") {
            ValueRow("Weapon", weapon)
            ValueRow("Take", "$take of 3")
            ValueRow("Time left", "${(record.remainingMs / 1000f)} s")
            ValueRow("Capture", if (engineState.captureActive) "Live" else "Not running")
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = if (recording) "Stop recording" else "Start recording",
                onClick = { startTake() },
                modifier = Modifier.fillMaxWidth(),
                container = if (recording) DangerRed else MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
            message?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        SectionCard(title = "Curve preview", body = "Height of each bar is the downward pull of that sample.") {
            val shown = curve.takeLast(40)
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
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    shown.forEach { value ->
                        val fraction = (value / peak).coerceIn(0.05f, 1f)
                        Column(
                            Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.weight(1f - fraction))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height((62 * fraction).dp)
                                    .barColor()
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        SectionCard(title = "Saved profiles") {
            if (profiles.isEmpty()) {
                Text(
                    "Nothing recorded yet — the generic curve is used until you record one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                profiles.values.sortedBy { it.weapon }.forEach { profile ->
                    ValueRow(profile.weapon, "${profile.samples.size} samples · ${profile.recordings} takes")
                    ActionButton(
                        text = "Clear ${profile.weapon}",
                        onClick = { viewModel.clearSpray(profile.weapon) },
                        modifier = Modifier.fillMaxWidth(),
                        container = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun Modifier.barColor(): Modifier =
    this.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
