package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard

@Composable
fun AboutScreen(onBack: () -> Unit) {
    ScreenScaffold(title = "About", subtitle = "What is claimed and what is not", onBack = onBack) {
        SectionCard("Anti-ban position") {
            Note("No injection inside BGMI. No memory access. No game file modification.")
            Note("No root, no hidden process, no anti-cheat concealment tricks.")
            Note(
                "Krafton publishes nothing about what the anti-cheat inspects, so this app says " +
                    "\"hardest to spot\", never \"undetectable\"."
            )
            Note(
                "Only the touch layer is visible to an observer: synthetic drags through Android's own " +
                    "accessibility route. The reaction delay, the overshoot and the per-weapon spray curve " +
                    "exist to keep those drags human-shaped."
            )
        }
        SectionCard("Estimates") {
            Note(
                "The head point is the top band of the body box unless the loaded model supplies a head " +
                    "keypoint — every head marker is labelled head est in that case."
            )
            Note(
                "Health is read from the bar and greyed out with the word Estimated until a calibrated " +
                    "reader produced it. No bar in frame shows an em dash."
            )
            Note("FPS, latency and dropped frames are measured, never projected.")
        }
        SectionCard("Vision") {
            Note(
                "Arctic-adaptive vision measures luminance, spread, blown coverage and colour cast per " +
                    "frame and picks a normalisation profile with hysteresis."
            )
            Note("HUD cloak excludes compass, minimap, kill feed, teammate bars and the health strip.")
        }
        SectionCard("Limits") {
            Note("It sees pixels only: nothing through walls, nothing off screen.")
            Note("Detection at sniper distance is unreliable and jitters by design.")
        }
    }
}
