package com.pubg.imobile.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.ValueRow

@Composable
fun AboutScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()

    ScreenFrame(
        title = "About",
        subtitle = "What this app does, and what it refuses to do",
        onBack = onBack
    ) {
        SectionCard(
            title = "Never touched",
            body = "No root. No code injected into the game's process. No memory reading. No game files edited. " +
                "Nothing in the game is modified, so anti-cheat has nothing to find in its own process."
        ) { Spacer(Modifier.height(2.dp)) }

        SectionCard(
            title = "What it actually does",
            body = "Android hands it the screen picture. A YOLO model finds people in that picture. " +
                "Boxes are drawn on an overlay. Corrections go back in as ordinary accessibility gestures — " +
                "the same taps a person could make."
        ) { Spacer(Modifier.height(2.dp)) }

        SectionCard(
            title = "Honesty rules",
            body = "Enemy health is shown only when a bar was actually read; otherwise Unknown. " +
                "Estimated reads are labelled Estimated, never as fact. Frame rate is always the measured value."
        ) { Spacer(Modifier.height(2.dp)) }

        SectionCard(title = "Build") {
            ValueRow("App", "Sanjoy Hack")
            ValueRow("Our package", context.packageName)
            ValueRow("Game package", com.pubg.imobile.data.AppPackages.BGMI_PACKAGE)
            Spacer(Modifier.height(6.dp))
            ActionButton(
                text = "Replay the walkthrough",
                onClick = { viewModel.resetOnboarding() },
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Onboarding shows again next launch. Onboarding flag is currently " +
                    if (settings.onboardingDone) "set." else "clear.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
