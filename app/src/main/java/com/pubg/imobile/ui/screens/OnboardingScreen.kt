package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pubg.imobile.ui.components.ScreenShell
import com.pubg.imobile.ui.components.SectionCard

@Composable
fun OnboardingScreen(onAccept: () -> Unit) {
    ScreenShell(title = "Before you start", subtitle = "Read this once, plainly") {
        SectionCard(title = "What it does") {
            Text(
                "The app takes a copy of your screen, looks at it on the phone, and draws boxes " +
                    "around players and bots. When you arm it, it also drags your crosshair onto the " +
                    "head and pulls down against recoil."
            )
        }
        SectionCard(title = "What it is not") {
            Text(
                "It is not inside BGMI. Nothing is injected, no memory is read, no game file is " +
                    "patched. Hidden enemies behind walls are still invisible to it."
            )
        }
        SectionCard(title = "The risk, plainly") {
            Text(
                "This is external assistance and it counts as cheating. Krafton has not blessed it, " +
                    "so the ban risk is nonzero."
            )
            Text(
                "ARM OFF is the zero-touch mode. With it off, only boxes are drawn and the game is " +
                    "never touched at all.",
                color = MaterialTheme.colorScheme.primary
            )
        }
        SectionCard(title = "What Android will ask") {
            Text("• Screen capture — choose Entire screen, not one app.")
            Text("• Draw over other apps — for the boxes and the panel.")
            Text("• Accessibility — only needed for head aim and recoil.")
        }
        Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
            Text("I understand — continue")
        }
    }
}
