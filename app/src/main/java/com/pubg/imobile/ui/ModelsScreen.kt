package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.model.MODEL_CATALOG
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.WarnAmber

@Composable
fun ModelsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings: com.pubg.imobile.model.AppSettings by viewModel.settings.collectAsState()
    val states: Map<String, DownloadState> by viewModel.downloads.collectAsState()
    val installed: Set<String> by viewModel.installed.collectAsState()

    ScreenFrame(
        title = "Models",
        subtitle = "AI files, checksum-verified before they can run",
        onBack = onBack
    ) {
        MODEL_CATALOG.forEach { info ->
            val state: DownloadState = states[info.id] ?: DownloadState.Idle
            val isInstalled: Boolean = installed.contains(info.id)
            val active: Boolean = settings.activeModelId == info.id
            SectionCard(title = info.name) {
                Text(
                    info.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "About %.1f MB · input %d x %d · %d labels".format(
                        info.approxBytes / 1_000_000f,
                        info.inputSize,
                        info.inputSize,
                        info.labels.size
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                when (state) {
                    is DownloadState.Running -> {
                        val progress = if (state.total > 0) state.bytes.toFloat() / state.total else 0f
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Downloading %.1f / %.1f MB".format(
                                state.bytes / 1_000_000f,
                                state.total / 1_000_000f
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is DownloadState.Failed -> Text(
                        "Failed: ${state.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DangerRed
                    )
                    is DownloadState.Done -> Text(
                        "Installed · SHA-256 ${state.sha256.take(16)}…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AccentGreen
                    )
                    DownloadState.Idle -> Text(
                        "Not installed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarnAmber
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isInstalled) {
                        ActionButton(
                            text = if (state is DownloadState.Running) "Downloading…" else "Download",
                            onClick = { viewModel.downloadModel(info.id) },
                            enabled = state !is DownloadState.Running
                        )
                    } else {
                        ActionButton(
                            text = if (active) "Active" else "Use this model",
                            onClick = { viewModel.update { it.copy(activeModelId = info.id) } },
                            enabled = !active
                        )
                        ActionButton(
                            text = "Delete",
                            onClick = { viewModel.deleteModel(info.id) }
                        )
                    }
                }
            }
        }
        SectionCard(title = "How verification works") {
            Text(
                "Each download is hashed with SHA-256 and the hash is stored beside the file. " +
                    "Start refuses to run a model whose hash no longer matches, so a half-written " +
                    "file can never be used silently.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}
