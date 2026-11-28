package com.pubg.imobile.ui

import android.app.Application
import android.os.Build
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEvent
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SpraySample
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PerfSample(
    val at: Long,
    val fps: Float,
    val latency: Float,
    val dropped: Int,
    val battery: Int,
    val thermal: Int
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as CompanionApp).container

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val engine = container.engine.state
    val events: StateFlow<List<SecurityEvent>> = container.securityLog.events
    val sprays = container.sprays.profiles
    val downloads: StateFlow<Map<String, DownloadState>> = container.models.states

    private val _installed = MutableStateFlow<List<String>>(emptyList())
    val installed: StateFlow<List<String>> = _installed.asStateFlow()

    private val _perf = MutableStateFlow<List<PerfSample>>(emptyList())
    val perf: StateFlow<List<PerfSample>> = _perf.asStateFlow()

    val weapons: List<String> = SprayProfileRepository.COMMON_WEAPONS

    init {
        viewModelScope.launch {
            container.settings.current()
            refreshInstalled()
            _ready.value = true
        }
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = container.engine.state.value
                val sample = PerfSample(
                    at = SystemClock.elapsedRealtime(),
                    fps = state.fps,
                    latency = state.latencyMs,
                    dropped = state.dropped,
                    battery = state.battery,
                    thermal = state.thermalSeverity
                )
                _perf.value = (_perf.value + sample).takeLast(120)
            }
        }
    }

    fun update(block: (AppSettings) -> AppSettings) {
        viewModelScope.launch { container.settings.update(block) }
    }

    fun completeOnboarding() {
        update { it.copy(onboardingDone = true, compatAccepted = true) }
    }

    fun setAimMode(mode: AimMode) = update { it.copy(aimMode = mode) }

    fun setShowBots(value: Boolean) = update { it.copy(showBots = value) }

    fun setOnlyEnemies(value: Boolean) = update { it.copy(onlyEnemies = value) }

    fun setUpscale(value: Boolean) = update { it.copy(upscalePass = value) }

    fun setHealthEnabled(value: Boolean) = update { it.copy(healthEnabled = value) }

    fun setShowHud(value: Boolean) = update { it.copy(showHudOverlay = value) }

    fun setTargetFps(value: Int) = update { it.copy(targetFps = value) }

    fun setEdgeSnap(value: Boolean) = update { it.copy(edgeSnap = value) }

    fun setRecoil(value: Boolean) = update { it.copy(recoilEnabled = value) }

    fun setAimRadius(value: Float) = update { it.copy(aimRadiusPx = value) }

    fun setWeapon(weapon: String) = update { it.copy(activeWeapon = weapon) }

    fun setModel(id: String) = update { it.copy(activeModelId = id) }

    fun resetPanelPosition() = update { it.copy(panelX = 28, panelY = 240) }

    fun recalibrateHud() = update {
        it.copy(hudMapsJson = "", lastScreenWidth = 0, lastScreenHeight = 0)
    }

    fun setThermalStepDown(value: Boolean) = update { it.copy(thermalStepDown = value) }

    fun setPreferNnapi(value: Boolean) = update { it.copy(preferNnapi = value) }

    fun setJitter(value: Boolean) = update { it.copy(jitterEnabled = value) }

    fun refreshInstalled() {
        _installed.value = container.models.installedIds()
    }

    fun sizeOnDisk(id: String): Long = container.models.sizeOnDisk(id)

    fun checksum(id: String): String? = container.models.recordedChecksum(id)

    fun isInstalled(id: String): Boolean = container.models.isInstalled(id)

    fun downloadModel(id: String) {
        container.models.download(id)
        viewModelScope.launch(Dispatchers.IO) {
            delay(600)
            refreshInstalled()
        }
    }

    fun deleteModel(id: String) {
        container.models.delete(id)
        refreshInstalled()
    }

    fun noteCaptureDeclined() {
        container.securityLog.log(SecurityEventType.CAPTURE_STOPPED, "WARN", "reason" to "consent declined")
        container.engine.noteStatus("Capture consent declined")
    }

    fun noteCaptureUnavailable() {
        container.engine.noteStatus("Screen capture is not available on this device")
    }

    fun stopAll() {
        com.pubg.imobile.capture.CaptureService.stopContext(getApplication())
    }

    fun clearLog() {
        container.securityLog.clear()
    }

    fun recordSpray(weapon: String, samples: List<SpraySample>) {
        container.sprays.record(weapon, samples)
        container.securityLog.log(
            SecurityEventType.RECOIL_BURST,
            "INFO",
            "weapon" to weapon,
            "samples" to samples.size.toString()
        )
    }

    fun clearSpray(weapon: String) {
        container.sprays.clearWeapon(weapon)
    }

    fun recordingsFor(weapon: String): Int = sprays.value[weapon]?.recordings ?: 0

    fun isGeneric(weapon: String): Boolean = container.sprays.isGeneric(weapon)

    fun curveFor(weapon: String): FloatArray = container.sprays.profileFor(weapon).samples
        .map { it.dy }
        .toFloatArray()

    fun compatIssues(): List<String> {
        val list = ArrayList<String>()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            list.add("Android 11 (API 30) or newer is required")
        }
        if (_installed.value.isEmpty()) {
            list.add("No detection model installed — download one in Models")
        }
        return list
    }

    fun thermalRecommendation(): Int? {
        val state = engine.value
        if (!state.running) return null
        if (!settings.value.thermalStepDown) return null
        if (state.thermalSeverity < 3) return null
        val current = settings.value.targetFps
        return when {
            current > 90 -> 90
            current > 60 -> 60
            current > 30 -> 30
            else -> null
        }
    }

    fun batteryRecommendation(): Boolean {
        val state = engine.value
        if (!state.running) return false
        return state.battery in 1..settings.value.batteryStopPercent
    }

    override fun onCleared() {
        super.onCleared()
    }

    fun sprayProfilesSnapshot(): Map<String, com.pubg.imobile.model.SprayProfile> = sprays.value
}
