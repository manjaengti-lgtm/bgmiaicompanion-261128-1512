package com.pubg.imobile.ui.screens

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.Surface1
import com.pubg.imobile.ui.theme.TextSecondary

/**
 * Detection tuning. Deliberately self-contained: it uses only Material 3 primitives so a change
 * to any shared screen helper can never break it again. All values write straight through the
 * update lambda into the persisted settings.
 */
@Composable
fun DetectionScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DetectHeader(
            title = "Detection",
            subtitle = "Lower bars find more, and more false boxes",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DetectSection("Confidence bars", "Per class, tuned independently") {
                DetectSlider(
                    label = "Player",
                    value = settings.confPlayer,
                    range = 0.05f..0.80f,
                    onChange = { value -> onUpdate { it.copy(confPlayer = value) } }
                )
                DetectSlider(
                    label = "Bot",
                    value = settings.confBot,
                    range = 0.05f..0.90f,
                    onChange = { value -> onUpdate { it.copy(confBot = value) } }
                )
                DetectSlider(
                    label = "Beast",
                    value = settings.confBeast,
                    range = 0.05f..0.95f,
                    onChange = { value -> onUpdate { it.copy(confBeast = value) } }
                )
                DetectSlider(
                    label = "Snow particle",
                    value = settings.confSnow,
                    range = 0.05f..0.95f,
                    onChange = { value -> onUpdate { it.copy(confSnow = value) } }
                )
                DetectSlider(
                    label = "Duplicate merge (NMS IoU)",
                    value = settings.nmsIou,
                    range = 0.20f..0.90f,
                    onChange = { value -> onUpdate { it.copy(nmsIou = value) } }
                )
            }

            DetectSection("How the frame is read", null) {
                DetectSwitch(
                    label = "Long-axis tiling",
                    subtitle = "Cuts the screen into overlapping strips so far targets stay large",
                    checked = settings.tiling,
                    onChange = { value -> onUpdate { it.copy(tiling = value) } }
                )
                DetectSwitch(
                    label = "Centre upscale pass",
                    subtitle = "Second look at the middle of the screen, merged back",
                    checked = settings.upscalePass,
                    onChange = { value -> onUpdate { it.copy(upscalePass = value) } }
                )
                DetectSwitch(
                    label = "Dim partly hidden targets",
                    subtitle = "Kept and drawn faint instead of thrown away",
                    checked = settings.occlusionDim,
                    onChange = { value -> onUpdate { it.copy(occlusionDim = value) } }
                )
                DetectSwitch(
                    label = "HUD cloak",
                    subtitle = "Compass, minimap, kill feed, teammate bars and health strip are ignored",
                    checked = settings.hudCloakEnabled,
                    onChange = { value -> onUpdate { it.copy(hudCloakEnabled = value) } }
                )
            }

            DetectSection("Labelling", null) {
                DetectSlider(
                    label = "Bot cut-off (share of screen height)",
                    value = settings.botHeightCutoff,
                    range = 0.04f..0.30f,
                    onChange = { value -> onUpdate { it.copy(botHeightCutoff = value) } }
                )
                DetectSwitch(
                    label = "Draw bots",
                    subtitle = null,
                    checked = settings.showBots,
                    onChange = { value -> onUpdate { it.copy(showBots = value) } }
                )
                DetectSwitch(
                    label = "Only enemies (hide bots)",
                    subtitle = null,
                    checked = settings.onlyEnemies,
                    onChange = { value -> onUpdate { it.copy(onlyEnemies = value) } }
                )
                DetectSwitch(
                    label = "Health read-out",
                    subtitle = null,
                    checked = settings.healthEnabled,
                    onChange = { value -> onUpdate { it.copy(healthEnabled = value) } }
                )
            }
        }
    }
}

@Composable
private fun DetectHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = AccentGreen
            )
        }
        Spacer(Modifier.padding(horizontal = 2.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun DetectSection(
    title: String,
    subtitle: String?,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface1, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun DetectSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "%.2f".format(value),
                style = MaterialTheme.typography.labelLarge,
                color = AccentGreen
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range
        )
    }
}

@Composable
private fun DetectSwitch(
    label: String,
    subtitle: String?,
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
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
