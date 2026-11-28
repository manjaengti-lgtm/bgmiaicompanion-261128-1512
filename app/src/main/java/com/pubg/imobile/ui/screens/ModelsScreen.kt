package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.model.MODEL_CATALOG
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.DangerButton
import com.pubg.imobile.ui.components.Panel
import com.pubg.imobile.ui.components.PrimaryButton
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionTitle
import com.pubg.imobile.ui.components.SecondaryButton
import com.pubg.imobile.ui.components.Tag

@Composable
fun ModelsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val states by viewModel.downloads.collectAsState()
    val installed by viewModel.installed.collectAsState()

    ScreenScaffold(
        title = "Models",
        subtitle = "local only · checksum verified",
        onBack = onBack
    ) {
        Panel {
            SectionTitle("How models work")
            Text(
                "Models are stored in app-private storage. Each download writes a SHA-256 sidecar and the " +
                    "engine refuses to load a file whose checksum does not match. Nothing runs from the network " +
                    "directly — the download manager is the only part of the app that touches it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (installed.isEmpty()) {
            Text(
                "No model installed yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        MODEL_CATALOG.forEach { info ->
            val state = states[info.id] ?: DownloadState.Idle
            val isInstalled = installed.contains(info.id)
            val active = settings.activeModelId == info.id
            Panel(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (active) Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                        else Modifier
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        info.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (active) Tag("active")
                    if (info.providesHeadKeypoint) Tag("head keypoint", MaterialTheme.colorScheme.tertiary)
                }
                Text(
                    info.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "%.1f MB · %d×%d input · %d labels".format(
                        info.approxBytes / 1_048_576f,
                        info.inputSize,
                        info.inputSize,
                        info.labels.size
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (val s = state) {
                    is DownloadState.Running -> {
                        val fraction = if (s.total > 0) s.bytes.toFloat() / s.total.toFloat() else 0f
                        LinearProgressIndicator(
                            progress = { fraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                        Text(
                            "%.1f / %.1f MB".format(s.bytes / 1_048_576f, s.total / 1_048_576f),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is DownloadState.Failed -> Text(
                        "Download failed: ${s.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    is DownloadState.Done -> {
                        Text(
                            "Installed · SHA-256 ${s.sha256.take(16)}…",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Size on disk: %.1f MB".format(viewModel.sizeOnDisk(info.id) / 1_048_576f),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DownloadState.Idle -> Unit
                }

                if (!isInstalled) {
                    PrimaryButton(
                        text = if (state is DownloadState.Running) "Downloading…" else "Download",
                        enabled = state !is DownloadState.Running,
                        onClick = { viewModel.downloadModel(info.id) }
                    )
                } else {
                    if (!active) {
                        SecondaryButton("Use this model") { viewModel.setModel(info.id) }
                    }
                    DangerButton("Delete from device") {
                        viewModel.deleteModel(info.id)
                        if (active) viewModel.setModel(MODEL_CATALOG.first().id)
                    }
                }
                val recorded = viewModel.checksum(info.id)
                if (recorded != null) {
                    Text(
                        "Recorded checksum: $recorded",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        Panel {
            SectionTitle("Notes")
            Text(
                "The stock models detect the COCO person class only. Bot, beast and snow_particle thresholds are " +
                    "still applied — they simply stay silent until a model that emits those classes is installed. " +
                    "A model that supplies a head keypoint removes the “head estimate” label.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}
