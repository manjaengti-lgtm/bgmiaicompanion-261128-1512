package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard

@Composable
fun AboutScreen(onBack: () -> Unit, onOpenConsent: () -> Unit) {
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
            OutlinedButton(onClick = onOpenConsent, modifier = Modifier.fillMaxWidth()) {
                Text("Read the full statement again")
            }
        }

        SectionCard(title = "Why the anti-ban layer is shaped this way") {
            Text("• One permanent signing key, one package name, no reinstall tricks.")
            Text("• Touch only through the accessibility service, and only while BGMI owns the screen.")
            Text("• Human-shaped curves with a 60–110 ms reaction and per-pull jitter, never a fixed rhythm.")
            Text("• Inference entirely on the phone; frames are never uploaded and never written to disk.")
            Text("• No VPN, no emulator tricks, no concealment hooks.")
        }

        SectionCard(title = "Packages") {
            Text("This app: com.arin.bgmicompanion")
            Text("The game: com.pubg.imobile")
            Text(
                "The package ids differ, so this app installs beside BGMI and never replaces it. " +
                    "An older companion with a different package id stays as its own separate app."
            )
        }
    }
}
