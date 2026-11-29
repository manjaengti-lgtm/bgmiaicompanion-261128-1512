package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.WarnAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Typed security log. Every entry carries a type and a level, so a revoked permission,
 * a lost surface or a stalled decoder is never a silent mystery.
 *
 * The live list comes straight from the persisted security log repository, which exposes a
 * typed StateFlow<List<SecurityEvent>>; that keeps the list, its size and the per-entry
 * rendering fully typed inside the composable.
 */
@Composable
fun LogScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as CompanionApp).container
    val events by container.securityLog.events.collectAsStateWithLifecycle()
    val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    ScreenFrame(
        title = "Event log",
        subtitle = "Kept across restarts, newest first",
        onBack = onBack
    ) {
        SectionCard(title = "${events.size} events") {
            Button(
                onClick = { viewModel.clearLog() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear log")
            }
            Spacer(Modifier.height(6.dp))
            if (events.isEmpty()) {
                Text(
                    "Nothing logged yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                events.take(60).forEach { event ->
                    Text(
                        "${format.format(Date(event.timestamp))}  ${event.type}  [${event.level}]",
                        style = MaterialTheme.typography.labelSmall,
                        color = when (event.level) {
                            "ERROR" -> DangerRed
                            "WARN" -> WarnAmber
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (event.fields.isNotEmpty()) {
                        Text(
                            event.fields.entries.joinToString("  ") { "${it.key}=${it.value}" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
