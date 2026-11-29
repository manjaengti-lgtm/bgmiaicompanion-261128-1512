package com.pubg.imobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.theme.DeepBlack
import com.pubg.imobile.ui.theme.TextSecondary

/**
 * The shared page frame used by every settings page: dark background, optional back button,
 * a title, an optional one-line subtitle and a scrollable content column.
 *
 * The content lambda is typed `@Composable ColumnScope.() -> Unit` on purpose. Without that
 * annotation every `SectionCard`/`Text` written inside the trailing lambda is outside a
 * composable context and the compiler reports
 * "`@Composable` invocations can only happen from the context of a `@Composable` function`".
 */
@Composable
fun ScreenShell(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) {
                Text("\u2039 Back", color = TextSecondary)
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        if (subtitle.isNotEmpty()) {
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        content()
    }
}
