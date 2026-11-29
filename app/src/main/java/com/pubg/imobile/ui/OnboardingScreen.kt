package com.pubg.imobile.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.ActionButton
import com.pubg.imobile.ui.components.ScreenFrame
import com.pubg.imobile.ui.components.SectionCard

@Composable
fun OnboardingScreen(viewModel: MainViewModel, onDone: () -> Unit) {
    ScreenFrame(
        title = "Sanjoy Hack",
        subtitle = "A companion that sits beside BGMI, never inside it"
    ) {
        SectionCard(title = "What it does") {
            Text(
                "It watches the picture Android already gives it and reports what is on screen. " +
                    "No root, no game files edited, no injected code — so the game cannot tell it " +
                    "apart from you looking at the screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
        }
        SectionCard(title = "What it needs") {
            Text(
                "Screen capture is the eyes. Draw-over-other-apps is the floating panel. " +
                    "Accessibility is how the aim and recoil corrections are sent as normal taps. " +
                    "Battery exemption keeps the helper alive during a match.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
        }
        SectionCard(title = "How to use it") {
            Text(
                "Grant the permissions on the checklist, download one AI model, press Start AI, " +
                    "then open BGMI and play. Nothing is uploaded; frames stay in memory only.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
        }
        SectionCard(title = "Honesty rules") {
            Stats2("Health shows Unknown when it cannot be read", "Confidence is always shown apart from health")
        }
        Spacer(Modifier.height(6.dp))
        ActionButton(
            text = "Get started",
            onClick = {
                viewModel.finishOnboarding()
                onDone()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Stats2(first: String, second: String) {
    Text(
        "• $first\n• $second",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
