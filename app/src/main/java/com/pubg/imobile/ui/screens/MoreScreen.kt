package com.pubg.imobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pubg.imobile.ui.components.NavTile
import com.pubg.imobile.ui.components.ScreenTitle
import com.pubg.imobile.ui.components.SectionCard

@Composable
fun MoreScreen(
    onPerformance: () -> Unit,
    onPanel: () -> Unit,
    onModels: () -> Unit,
    onDashboard: () -> Unit,
    onPermissions: () -> Unit,
    onLog: () -> Unit,
    onRecorder: () -> Unit,
    onAbout: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        ScreenTitle("More", "Everything else")
        Spacer(Modifier.height(14.dp))
        NavTile("Performance", "Processing target, latency, heat and battery guards", onPerformance)
        Spacer(Modifier.height(10.dp))
        NavTile("Panel", "Transparency, size, snapping, numbers and colours", onPanel)
        Spacer(Modifier.height(10.dp))
        NavTile("Spray recorder", "Record and clear per-weapon recoil curves", onRecorder)
        Spacer(Modifier.height(10.dp))
        NavTile("Models", "Install, verify and delete detectors", onModels)
        Spacer(Modifier.height(10.dp))
        NavTile("Dashboard", "Measured numbers only", onDashboard)
        Spacer(Modifier.height(10.dp))
        NavTile("Permissions", "Live state and the Samsung note", onPermissions)
        Spacer(Modifier.height(10.dp))
        NavTile("Security log", "Typed events", onLog)
        Spacer(Modifier.height(10.dp))
        NavTile("About", "Consent text and build facts", onAbout)
        Spacer(Modifier.height(18.dp))
        SectionCard {
            Text("ARM OFF means boxes only, zero touch. Nothing at all reaches the game.")
        }
        Spacer(Modifier.height(24.dp))
    }
}
