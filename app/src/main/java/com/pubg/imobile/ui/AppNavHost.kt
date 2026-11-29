package com.pubg.imobile.ui

import androidx.compose.runtime.Composable

/**
 * Pass-through root. Every screen lives behind [AppRoot], which owns its own view model,
 * navigation graph, capture launcher and message stream, so this entry point only has to
 * forward. Both call shapes keep working: MainActivity may call this with the full set of
 * arguments, or call AppRoot directly.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun AppNavHost(
    viewModel: MainViewModel? = null,
    startRoute: String = Routes.HOME,
    onRequestCapture: () -> Unit = {},
    onOpenOverlaySettings: () -> Unit = {},
    onOpenAccessibilitySettings: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {}
) {
    AppRoot()
}
