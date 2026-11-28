package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.GhostButton
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.theme.DangerRed
import com.pubg.imobile.ui.theme.WarnAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val events by viewModel.events.collectAsState()
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    ScreenScaffold(
        title = "Security log",
        subtitle = "${events.size} events, newest first",
        onBack = onBack
    ) {
        GhostButton("Clear log") { viewModel.clearLog() }
        if (events.isEmpty()) {
            Note("No events recorded yet.")
        }
        events.forEach { event ->
            SectionCard(event.type) {
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        formatter.format(Date(event.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        event.level,
                        style = MaterialTheme.typography.labelSmall,
                        color = when (event.level) {
                            "ERROR" -> DangerRed
                            "WARN" -> WarnAmber
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }
                if (event.fields.isNotEmpty()) {
                    Column(Modifier.padding(top = 4.dp)) {
                        event.fields.forEach { (key, value) ->
                            Text(
                                "$key = $value",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
