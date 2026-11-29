package com.pubg.imobile.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.model.SprayProfile
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.Caption
import com.pubg.imobile.ui.components.CompanionScreen
import com.pubg.imobile.ui.components.PanelCard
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

    val stored: SprayProfile? = profiles[weapon]
    val curve = stored?.takeIf { !it.generic }?.samples?.map { it.dy }.orEmpty()
    val pending = record.samples

    fun startTake() {
        if (record.active) {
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

    CompanionScreen(title = "Spray recorder", subtitle = "Three takes per weapon, then the curve is yours", onBack = onBack) {

        PanelCard(title = "How to record") {
            Caption("Stand still, aim at a wall, press Record, then hold fire and do not drag. The companion samples the pull it applies and stores the shape. Repeats are rescaled per shot so it never looks machine-perfect.")
            Caption("A weapon with no takes falls back to the generic default curve.")
        }

        PanelCard(title = "Weapon") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SprayProfileRepository.COMMON_WEAPONS.take(4).forEach { item ->
                    FilterChip(
                        selected = weapon == item,
                        onClick = { weapon = item },
                        label = { Text(item) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SprayProfileRepository.COMMON_WEAPONS.drop(4).forEach { item ->
                    FilterChip(
                        selected = weapon == item,
                        onClick = { weapon = item },
                        label = { Text(item) }
                    )
                }
            }
        }

        PanelCard(title = "Curve — $weapon") {
            Caption(
                when {
                    stored == null || stored.generic -> "Generic default curve in use."
                    else -> "Your curve, ${stored.recordings} take(s) stored, ${stored.samples.size} samples."
                }
            )
            Plot(points = if (pending.isNotEmpty()) pending else curve)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { startTake() },
                    modifier = Modifier.weight(1f)
                ) { Text(if (record.active) "Stop take" else "Record take $take") }
                OutlinedButton(
                    onClick = { viewModel.clearSpray(weapon) },
                    modifier = Modifier.weight(1f)
                ) { Text("Clear weapon") }
            }
            if (record.active) {
                Caption("Recording — ${(record.remainingMs / 1000f)} s left")
            }
            message?.let { Caption(it, MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
private fun Plot(points: List<Float>) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        if (points.size < 2) {
            drawLine(Color.DarkGray, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2f)
            return@Canvas
        }
        val max = points.max().coerceAtLeast(1f)
        val path = Path()
        points.forEachIndexed { index, value ->
            val x = size.width * index / (points.size - 1).toFloat()
            val y = size.height - (value / max) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, accent, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
    }
}
