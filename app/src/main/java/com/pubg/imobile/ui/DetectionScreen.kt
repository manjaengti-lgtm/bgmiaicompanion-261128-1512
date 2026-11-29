package com.pubg.imobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.screens.DetectionScreen as LiveDetectionScreen
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary
import com.pubg.imobile.viewmodel.CompanionViewModel

/**
 * Old root-package entry point, kept so both call styles resolve.
 *
 * The live screen is com.pubg.imobile.ui.screens.DetectionScreen (settings + onUpdate + onBack).
 * The overload below keeps the ViewModel-driven call sites working, so navigation never binds
 * to a screen with the wrong signature.
 */
@Composable
fun DetectionScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    LiveDetectionScreen(
        settings = settings,
        onUpdate = onUpdate,
        onBack = onBack
    )
}

@Composable
fun DetectionScreen(vm: CompanionViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val current = settings ?: AppSettings()
    LiveDetectionScreen(
        settings = current,
        onUpdate = { change -> vm.update(change) },
        onBack = { }
    )
}

@Composable
internal fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
internal fun ColourRow(name: String, color: Int, onChange: (Int) -> Unit) {
    val options = listOf(
        0xFF2BE38A.toInt(), 0xFFFFC53D.toInt(), 0xFFB04DFF.toInt(),
        0xFF3DC8FF.toInt(), 0xFFFF5B5B.toInt(), 0xFFE8EDF2.toInt()
    )
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .fillMaxWidth(0.14f)
                        .background(Color(option), RoundedCornerShape(6.dp))
                        .clickable { onChange(option) }
                ) {
                    if (option == color) {
                        Text(
                            "✓",
                            modifier = Modifier.align(Alignment.Center),
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}
