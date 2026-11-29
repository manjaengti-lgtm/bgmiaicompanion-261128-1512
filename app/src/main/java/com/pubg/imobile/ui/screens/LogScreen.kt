package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pubg.imobile.model.SecurityEvent
import com.pubg.imobile.ui.components.ScreenShell
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(events: List<SecurityEvent>, onClear: () -> Unit, onBack: () -> Unit) {
    val stamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    ScreenShell(title = "Security log", subtitle = "${events.size} typed events", onBack = onBack) {
        OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) { Text("Clear log") }
        if (events.isEmpty()) {
            Text(
                "Nothing logged yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        events.forEach { event ->
            val colour = when (event.level) {
                "ERROR" -> MaterialTheme.colorScheme.error
                "WARN" -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(10.dp)) {
                    Text(
                        buildString {
                            append(stamp.format(Date(event.timestamp)))
                            append("  ")
                            append(event.type)
                            if (event.fields.isNotEmpty()) {
                                append("  ")
                                append(event.fields.entries.joinToString(" ") { "${it.key}=${it.value}" })
                            }
                        },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = colour
                    )
                }
            }
        }
    }
}
