package com.pubg.imobile.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.pubg.imobile.data.AppPackages
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard

@Composable
fun AboutScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings: AppSettings by viewModel.settings.collectAsState()

    ScreenShell(title = "About", subtitle = "What this is, honestly", onBack = onBack) {
        SectionCard(title = "Consent statement") {
            Text(
                "Sanjoy Hack is external assistance. It reads the screen through Android's own " +
                    "screen-capture permission and draws boxes on top of the game. It never enters " +
                    "the game's process: no root, no memory reading, no hooks, no patched game files."
            )
            Text(
                "Because it drags your crosshair, it is cheating in the ordinary sense. Krafton has " +
                    "not blessed it, so the risk is nonzero. Many players run overlays like this for " +
                    "months without trouble, but that is experience, not a guarantee."
            )
            Text(
                "ARM OFF is the zero-touch mode: boxes are drawn, nothing touches the game at all."
            )
        }

        SectionCard(title = "Why the anti-ban layer is shaped this way") {
            Text("• One permanent signing key, one package name, no reinstall tricks.")
            Text("• Touch only through the accessibility service, and only while BGMI owns the screen.")
            Text("• Human-shaped curves with a 60–110 ms reaction and per-pull jitter, never a fixed rhythm.")
            Text("• Inference entirely on the phone; frames are never uploaded and never written to disk.")
            Text("• No VPN, no emulator tricks, no concealment hooks.")
        }

        SectionCard(title = "Honesty rules") {
            Text("Enemy health is shown only when a bar was actually read; otherwise a dash.")
            Text("A read that is partly hidden is labelled Estimated, never stated as fact.")
            Text("Frame rate is always the measured value, never a claimed one.")
        }

        SectionCard(title = "Packages") {
            Text("This app: ${context.packageName}")
            Text("The game: ${AppPackages.BGMI_PACKAGE}")
            Text(
                "The package ids differ, so this app installs beside BGMI and never replaces it. " +
                    "An older companion with a different package id stays as its own separate app."
            )
        }

        SectionCard(title = "Walkthrough") {
            Text(
                "The onboarding flag is currently " +
                    (if (settings.onboardingDone) "set." else "clear.")
            )
            OutlinedButton(
                onClick = { viewModel.update { it.copy(onboardingDone = false) } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Replay the walkthrough next launch")
            }
        }
    }
}
