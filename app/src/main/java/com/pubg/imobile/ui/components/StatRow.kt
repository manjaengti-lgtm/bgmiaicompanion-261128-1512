package com.pubg.imobile.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.theme.OutlineSoft
import com.pubg.imobile.ui.theme.Surface1
import com.pubg.imobile.ui.theme.TextDim
import com.pubg.imobile.ui.theme.TextPrimary
import com.pubg.imobile.ui.theme.TextSecondary

/**
 * One label on the left, one value on the right. Declared here because several screens use it
 * and it was never defined anywhere in the project.
 */
@Composable
fun StatRow(
    label: String,
    value: String,
    accent: Boolean = false
) {
    StatRowWithColor(
        label = label,
        value = value,
        valueColor = if (accent) MaterialTheme.colorScheme.primary else TextPrimary
    )
}

/** Same row, but with an explicit colour for the value. */
@Composable
fun StatRow(
    label: String,
    value: String,
    valueColor: Color
) {
    StatRowWithColor(label = label, value = value, valueColor = valueColor)
}

@Composable
private fun StatRowWithColor(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextDim,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Card with a title and a one-line description underneath. Added as an extra overload so calls
 * that pass a description keep working while the existing title-only card stays untouched.
 */
@Composable
fun SectionCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            content()
        }
    }
}
