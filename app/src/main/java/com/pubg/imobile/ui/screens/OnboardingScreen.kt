package com.pubg.imobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.Panel
import com.pubg.imobile.ui.components.PrimaryButton
import com.pubg.imobile.ui.components.SecondaryButton
import com.pubg.imobile.ui.components.SectionTitle
import com.pubg.imobile.ui.components.Tag

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            "BGMI AI COMPANION",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "A screen-reading companion. Boxes, head markers, enemy health and recoil control — drawn on top of the game, never inside it.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Panel {
            SectionTitle("What it actually does")
            Text(
                "It watches a copy of your own screen through Android's own screen capture, runs a small " +
                    "detector locally on the phone, and draws the results in a floating window. Head-lock and " +
                    "recoil control are synthetic touches sent through Android's accessibility layer.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Panel {
            SectionTitle("What it does not do")
            Text(
                "No root. No BGMI process injection. No game memory reading. No game files modified. " +
                    "No account login, nothing uploaded.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag("no root")
                Tag("no memory")
                Tag("no injection")
            }
        }

        Panel {
            SectionTitle("The honest risk")
            Text(
                "Nothing here is guaranteed undetectable. Krafton does not publish what the anti-cheat checks. " +
                    "What we control is that the game sees only one ordinary app drawing a window and sending " +
                    "normal touches. It is built to be the hardest kind of companion to notice — not invisible by proof.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Panel {
            SectionTitle("Consent you will be asked for")
            Text(
                "Screen capture (Android shows its own prompt), the floating-window permission, the " +
                    "accessibility service for aim and recoil, and a battery-optimisation exemption so " +
                    "the service is not killed mid-match. All four are optional — the app runs with less " +
                    "without them and tells you what is missing.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Panel {
            SectionTitle("First steps")
            Text(
                "1. Grant the permissions.  2. Download a detection model.  3. Start the AI.  4. Open BGMI.  " +
                    "The floating panel can be dragged, resized and collapsed while you play.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SecondaryButton("Review permissions", onClick = onOpenPermissions)
        PrimaryButton("I understand — continue", onClick = onFinish)
        Spacer(Modifier.height(24.dp))
        Text(
            "Screen frames stay in memory and are never written to disk.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                .padding(10.dp)
        )
    }
}
