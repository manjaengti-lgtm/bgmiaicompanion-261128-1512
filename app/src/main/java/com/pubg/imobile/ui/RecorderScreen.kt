package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ValueRow
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import androidx.compose.foundation.background

@Composable
fun RecorderScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val recorder by viewModel.recorder.collectAsState()
    val profiles by viewModel.sprays.collectAsState()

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
                SprayProfileRepository.COMMON_WEAPONS.take(4).forEach { weapon ->
                    val active = recorder.weapon == weapon
                    ActionButton(
                        text = weapon,
                        onClick = { viewModel.selectWeapon(weapon) },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SprayProfileRepository.COMMON_WEAPONS.drop(4).forEach { weapon ->
                    val active = recorder.weapon == weapon
                    ActionButton(
                        text = weapon,
                        onClick = { viewModel.selectWeapon(weapon) },
                        modifier = Modifier.weight(1f),
                        container = if (active) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        SectionCard(title = "Record", body = "Start the AI, hold fire for about three seconds, then stop.") {
            ValueRow("Samples captured", recorder.pending.size.toString())
            ValueRow("Takes this session", recorder.takes.toString())
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = if (recorder.recording) "Stop recording" else "Start recording",
                onClick = { if (recorder.recording) viewModel.stopRecording() else viewModel.startRecording() },
                modifier = Modifier.fillMaxWidth(),
                container = if (recorder.recording) DangerRed else MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
            recorder.message?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        SectionCard(title = "Curve preview", body = "Height of each bar is the downward pull of that sample.") {
            val curve = viewModel.curve(recorder.weapon)
            val peak = curve.maxOrNull()?.coerceAtLeast(1f) ?: 1f
            Row(
                modifier = Modifier.fillMaxWidth().height(70.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                curve.forEach { value ->
                    val fraction = (value / peak).coerceIn(0.05f, 1f)
                    androidx.compose.foundation.layout.Column(
                        Modifier.weight(1f),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(1f - fraction))
                        androidx.compose.foundation.layout.Box(
                            Modifier
                                .fillMaxWidth()
                                .height((62 * fraction).dp)
                                .background2()
                        )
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
                    ValueRow(
                        profile.weapon,
                        "${profile.samples.size} samples · ${profile.recordings} takes"
                    )
                    ActionButton(
                        text = "Clear ${profile.weapon}",
                        onClick = { viewModel.clearWeapon(profile.weapon) },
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

private fun androidx.compose.foundation.layout.Box.background2(): Modifier =
    Modifier.then(
        androidx.compose.foundation.background(
            androidx.compose.material3.MaterialTheme.colorScheme.primary,
            androidx.compose.foundation.shape.RoundedCornerShape(3.dp)
        )
    )
