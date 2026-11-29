package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.MODEL_CATALOG
import com.pubg.imobile.ui.CompanionViewModel
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow

@Composable
fun ModelsScreen(
    vm: CompanionViewModel,
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    ScreenShell(
        title = "Models",
        subtitle = "On-device only · frames never leave the phone",
        onBack = onBack
    ) {
        MODEL_CATALOG.forEach { info ->
            val state = vm.modelState(info.id)
            val installed = state is DownloadState.Done
            SectionCard(
                title = info.name,
                subtitle = info.description
            ) {
                StatRow("Size", "%.1f MB".format(info.approxBytes / 1_048_576f))
                StatRow("Input", "${info.inputSize} × ${info.inputSize}")
                StatRow("Installed", if (installed) "Yes" else "No")
                StatRow(
                    "Checksum (SHA-256)",
                    when (state) {
                        is DownloadState.Done -> state.sha256.take(16) + "…"
                        else -> "—"
                    }
                )
                if (settings.activeModelId == info.id) {
                    Text("Selected", color = MaterialTheme.colorScheme.primary)
                }
                when (state) {
                    is DownloadState.Running -> {
                        val percent = if (state.total > 0)
                            (state.bytes * 100 / state.total).toInt() else 0
                        StatRow("Downloading", "$percent%")
                    }
                    is DownloadState.Failed -> Text(
                        state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    else -> Unit
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { vm.downloadModel(info.id) },
                        enabled = state !is DownloadState.Running,
                        modifier = Modifier.weight(1f)
                    ) { Text(if (installed) "Re-download" else "Download") }
                    OutlinedButton(
                        onClick = { vm.deleteModel(info.id) },
                        enabled = installed && !info.bundled,
                        modifier = Modifier.weight(1f)
                    ) { Text("Delete") }
                    OutlinedButton(
                        onClick = { onUpdate { it.copy(activeModelId = info.id) } },
                        enabled = installed,
                        modifier = Modifier.weight(1f)
                    ) { Text("Use") }
                }
                if (info.bundled) {
                    Text(
                        "Bundled inside the APK, so detection works on the very first run with no internet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
