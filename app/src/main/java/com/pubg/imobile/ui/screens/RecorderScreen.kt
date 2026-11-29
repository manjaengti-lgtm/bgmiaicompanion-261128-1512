package com.pubg.imobile.ui.screens

import androidx.compose.runtime.Composable
import com.pubg.imobile.ui.MainViewModel

/**
 * Same recorder screen, reachable through the screens package. Delegates to the one
 * implementation in the ui package so both call sites keep working.
 */
@Composable
fun RecorderScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    com.pubg.imobile.ui.RecorderScreen(viewModel = viewModel, onBack = onBack)
}
