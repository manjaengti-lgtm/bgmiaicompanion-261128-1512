package com.pubg.imobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.MODEL_CATALOG
import com.pubg.imobile.ui.CompanionViewModel
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.OutlineSoft
import com.pubg.imobile.ui.theme.Surface1
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary

@Composable
fun ModelsScreen(
    vm: CompanionViewModel,
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Models",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )
            Text(
                text = "On-device only · frames never leave the phone",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Back") }

        MODEL_CATALOG.forEach { info ->
            val state: DownloadState? = vm.modelState(info.id)
            val installed = state is DownloadState.Done
            Panel(title = info.name, subtitle = info.description) {
                InfoRow("Size", "%.1f MB".format(info.approxBytes / 1_048_576f))
                InfoRow("Input", "${info.inputSize} × ${info.inputSize}")
                InfoRow("Installed", if (installed) "Yes" else "No")
                InfoRow(
                    label = "Checksum (SHA-256)",
                    value = when (state) {
                        is DownloadState.Done -> state.sha256.take(16) + "…"
                        else -> "—"
                    }
                )
                if (settings.activeModelId == info.id) {
                    Text(
                        text = "Selected",
                        color = AccentGreen,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                when (state) {
                    is DownloadState.Running -> {
                        val percent = if (state.total > 0)
                            (state.bytes * 100 / state.total).toInt() else 0
                        InfoRow("Downloading", "$percent%")
                    }
                    is DownloadState.Failed -> Text(
                        text = state.message,
                        color = DangerRed,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    else -> Unit
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { vm.downloadModel(info.id) },
                        enabled = state !is DownloadState.Running,
                        modifier = Modifier.weight(1f)
                    ) { Text(if (installed) "Re-download" else "Download") }
                    OutlinedButton(
                        onClick = { vm.deleteModel(info.id) },
                        enabled = installed && !info.bundled,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) { Text("Delete") }
                    OutlinedButton(
                        onClick = { onUpdate { it.copy(activeModelId = info.id) } },
                        enabled = installed,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) { Text("Use") }
                }
                if (info.bundled) {
                    Text(
                        text = "Bundled inside the APK, so detection works on the very first run with no internet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        Panel(title = "How verification works") {
            Text(
                text = "Each download is hashed with SHA-256 and the hash is stored beside the file. " +
                    "Start refuses to run a model whose hash no longer matches, so a half-written " +
                    "file can never be used silently.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun Panel(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OutlineSoft),
        colors = CardDefaults.cardColors(containerColor = Surface1)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
