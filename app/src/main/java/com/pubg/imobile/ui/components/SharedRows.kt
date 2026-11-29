package com.pubg.imobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.theme.AccentGreen
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary
import com.pubg.imobile.ui.theme.WarnAmber

/** One labelled value line, e.g. "Processed FPS — 29.8". Value colour is optional. */
@Composable
fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Small round indicator: green when active, amber when not. */
@Composable
fun StatusDot(active: Boolean) {
    Box(
        Modifier
            .size(12.dp)
            .clip(RoundedCornerShape(50))
            .background(if (active) AccentGreen else WarnAmber)
    )
}

/** Same dot with a label next to it, handy for set-up checklists. */
@Composable
fun ChecklistLine(text: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StatusDot(active = ok)
        androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (ok) TextPrimary else TextSecondary
        )
    }
}
