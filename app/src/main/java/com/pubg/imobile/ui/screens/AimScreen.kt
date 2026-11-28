package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.ui.MainViewModel
import com.pubg.imobile.ui.components.GhostButton
import com.pubg.imobile.ui.components.LabeledSlider
import com.pubg.imobile.ui.components.Note
import com.pubg.imobile.ui.components.OptionChips
import com.pubg.imobile.ui.components.ScreenScaffold
import com.pubg.imobile.ui.components.SectionCard
import com.pubg.imobile.ui.components.StatRow
import com.pubg.imobile.ui.components.ToggleRow

@Composable
fun AimScreen(
    viewModel: MainViewModel,
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenRecorder: () -> Unit
) {
    ScreenScaffold(
        title = "Aim & recoil",
        subtitle = "Touch is sent through the accessibility service only",
        onBack = onBack
    ) {
        SectionCard(title = "Master") {
            ToggleRow(
                label = "Touch layer enabled",
                description = "Off means boxes only, no touches at all.",
                checked = settings.masterEnabled
            ) { value -> viewModel.update { it.copy(masterEnabled = value) } }
        }

        SectionCard(title = "Aim mode") {
            Note("Head-lock is the default.")
            val modes = listOf(AimMode.OFF, AimMode.ASSIST, AimMode.HEADLOCK)
            val labels = listOf("Off (view only)", "Assist", "Head-lock")
            OptionChips(
                options = labels,
                selected = modes.indexOf(settings.aimMode).coerceAtLeast(0)
            ) { index -> viewModel.setAimMode(modes[index]) }
            Note(
                "Head-lock targets the head point of the best track, chosen by confidence, distance from " +
                    "the crosshair and track age. Assist waits the reaction delay, then eases on."
            )
            LabeledSlider(
                label = "Aim sensitivity",
                value = settings.aimSensitivity,
                range = 0.2f..2.0f,
                valueText = "%.2f".format(settings.aimSensitivity)
            ) { value -> viewModel.update { it.copy(aimSensitivity = value) } }
            LabeledSlider(
                label = "Engage radius from crosshair (px)",
                value = settings.aimRadiusPx,
                range = 80f..900f,
                valueText = settings.aimRadiusPx.toInt().toString()
            ) { value -> viewModel.setAimRadius(value) }
        }

        SectionCard(title = "Reaction delay") {
            Note("Inside human reaction time, 60–110 ms.")
            LabeledSlider(
                label = "Minimum delay",
                value = settings.assistDelayMinMs.toFloat(),
                range = 40f..160f,
                valueText = "${settings.assistDelayMinMs} ms"
            ) { value -> viewModel.update { it.copy(assistDelayMinMs = value.toInt()) } }
            LabeledSlider(
                label = "Maximum delay",
                value = settings.assistDelayMaxMs.toFloat(),
                range = 60f..220f,
                valueText = "${settings.assistDelayMaxMs} ms"
            ) { value -> viewModel.update { it.copy(assistDelayMaxMs = value.toInt()) } }
        }

        SectionCard(title = "Crosshair position") {
            Note("Fractions of the screen, used as the aim reference.")
            LabeledSlider(
                label = "Crosshair X",
                value = settings.crosshairX,
                range = 0.2f..0.8f,
                valueText = "%.2f".format(settings.crosshairX)
            ) { value -> viewModel.update { it.copy(crosshairX = value) } }
            LabeledSlider(
                label = "Crosshair Y",
                value = settings.crosshairY,
                range = 0.2f..0.8f,
                valueText = "%.2f".format(settings.crosshairY)
            ) { value -> viewModel.update { it.copy(crosshairY = value) } }
        }

        SectionCard(title = "Recoil") {
            Note("On by default and independent of the aim mode.")
            ToggleRow(
                label = "Recoil control",
                checked = settings.recoilEnabled
            ) { value -> viewModel.setRecoil(value) }
            LabeledSlider(
                label = "Recoil sensitivity",
                value = settings.recoilSensitivity,
                range = 0.2f..2.0f,
                valueText = "%.2f".format(settings.recoilSensitivity)
            ) { value -> viewModel.update { it.copy(recoilSensitivity = value) } }
            val weapons = viewModel.weapons
            val generic = viewModel.isGeneric(settings.activeWeapon)
            OptionChips(
                options = weapons,
                selected = weapons.indexOf(settings.activeWeapon).coerceAtLeast(0)
            ) { index -> viewModel.setWeapon(weapons[index]) }
            StatRow("Active weapon", settings.activeWeapon)
            StatRow("Curve", if (generic) "generic fallback" else "recorded")
            StatRow("Recordings stored", viewModel.recordingsFor(settings.activeWeapon).toString())
            GhostButton(text = "Record sprays for ${settings.activeWeapon}") { onOpenRecorder() }
            Note("Three recorded sprays per weapon are replayed as your own curve, rescaled slightly per shot.")
        }
    }
}
