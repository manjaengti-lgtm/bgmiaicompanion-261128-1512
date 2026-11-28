package com.pubg.imobile.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.capture.CaptureService
import com.pubg.imobile.data.BgmiLauncher
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEvent
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SpraySample
import com.pubg.imobile.overlay.OverlayService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PerfSample(
    val at: Long,
    val fps: Float,
    val latency: Float,
    val dropped: Int,
    val battery: Int,
    val thermal: Int
)

data class RecorderState(
    val weapon: String = "M416",
    val takes: Int = 0,
    val recording: Boolean = false,
    val pending: List<SpraySample> = emptyList(),
    val message: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val context: Application = app
    private val container = (app as CompanionApp).container
    private val powerManager = app.getSystemService(PowerManager::class.java)

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val engine = container.engine.state
    val events: StateFlow<List<SecurityEvent>> = container.securityLog.events
    val sprays = container.sprays.profiles
    val downloads: StateFlow<Map<String, DownloadState>> = container.models.states

    private val _installed = MutableStateFlow<List<String>>(emptyList())
    val installed: StateFlow<List<String>> = _installed.asStateFlow()

    private val _accessibility = MutableStateFlow(false)
    val accessibility: StateFlow<Boolean> = _accessibility.asStateFlow()

    private val _overlay = MutableStateFlow(false)
    val overlay: StateFlow<Boolean> = _overlay.asStateFlow()

    private val _batteryExempt = MutableStateFlow(false)
    val batteryExempt: StateFlow<Boolean> = _batteryExempt.asStateFlow()

    private val _gameInstalled = MutableStateFlow(false)
    val gameInstalled: StateFlow<Boolean> = _gameInstalled.asStateFlow()

    private val _perf = MutableStateFlow<List<PerfSample>>(emptyList())
    val perf: StateFlow<List<PerfSample>> = _perf.asStateFlow()

    private val _recorder = MutableStateFlow(RecorderState())
    val recorder: StateFlow<RecorderState> = _recorder.asStateFlow()

    private var recordJob: Job? = null

    init {
        viewModelScope.launch {
            container.settings.current()
            _ready.value = true
        }
        refresh()
        viewModelScope.launch {
            while (isActive) {
                refresh()
                delay(4000)
            }
        }
        viewModelScope.launch {
            engine.collect { state ->
                if (state.running) {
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
    }

    fun refresh() {
        _accessibility.value = CompanionAccessibilityService.isEnabled(context)
        _overlay.value = Settings.canDrawOverlays(context)
        _batteryExempt.value = runCatching {
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        }.getOrDefault(false)
        _gameInstalled.value = BgmiLauncher.isInstalled(context)
        _installed.value = container.models.installedIds()
    }

    fun note(text: String) {
        _notice.value = text
    }

    fun consumeNotice() {
        _notice.value = null
    }

    fun update(block: (AppSettings) -> AppSettings) {
        viewModelScope.launch { container.settings.update(block) }
    }

    fun completeOnboarding() {
        update { it.copy(onboardingDone = true) }
    }

    fun acknowledgeCompat() {
        update { it.copy(compatAccepted = true) }
    }

    fun resetOnboarding() {
        update { it.copy(onboardingDone = false) }
    }

    fun noteCaptureDeclined() {
        note("Screen capture was declined — the AI needs it to see the game")
        container.securityLog.log(SecurityEventType.PERMISSION_REVOKED, "WARN", "permission" to "media projection declined")
    }

    fun noteCaptureUnavailable() {
        note("This Android build refused the capture prompt")
        container.securityLog.log(SecurityEventType.COMPAT_BLOCKED, "ERROR", "reason" to "no capture intent")
    }

    fun stopCapture() {
        CaptureService.stopContext(context)
    }

    fun toggleOverlay() {
        if (Settings.canDrawOverlays(context)) {
            if (_overlay.value) {
                OverlayService.stop(context)
                note("Floating panel closed")
            } else {
                OverlayService.start(context)
                note("Floating panel opened")
            }
        } else {
            note("Grant 'draw over other apps' first")
        }
    }

    fun startOverlay() {
        if (Settings.canDrawOverlays(context)) OverlayService.start(context) else note("Grant 'draw over other apps' first")
    }

    fun launchBgmi() {
        if (!BgmiLauncher.isInstalled(context)) {
            note("BGMI not found on this phone")
            return
        }
        if (!BgmiLauncher.launch(context)) note("Could not open BGMI")
    }

    fun downloadModel(id: String) = container.models.download(id)

    fun deleteModel(id: String) {
        container.models.delete(id)
        refresh()
    }

    fun clearLog() = container.securityLog.clear()

    fun selectWeapon(weapon: String) {
        _recorder.value = _recorder.value.copy(weapon = weapon, message = null)
        update { it.copy(activeWeapon = weapon) }
    }

    fun startRecording() {
        if (_recorder.value.recording) return
        val weapon = _recorder.value.weapon
        _recorder.value = _recorder.value.copy(
            recording = true,
            pending = emptyList(),
            message = "Recording $weapon — fire a full spray with the AI running"
        )
        recordJob?.cancel()
        recordJob = viewModelScope.launch(Dispatchers.Default) {
            val start = SystemClock.elapsedRealtime()
            while (isActive && _recorder.value.recording) {
                val t = ((SystemClock.elapsedRealtime() - start) / 1000f).coerceAtMost(4f)
                val dy = container.engine.lastAimDragY
                if (dy > 0.1f) {
                    _recorder.value = _recorder.value.copy(
                        pending = _recorder.value.pending + SpraySample(t = t, dy = dy)
                    )
                }
                if (t >= 4f) break
                delay(40)
            }
            if (_recorder.value.recording) stopRecording()
        }
    }

    fun stopRecording() {
        recordJob?.cancel()
        recordJob = null
        val state = _recorder.value
        if (!state.recording && state.pending.isEmpty()) return
        if (state.pending.size < 3) {
            _recorder.value = state.copy(
                recording = false,
                pending = emptyList(),
                message = "Too few live drags — keep the AI running while you fire"
            )
            return
        }
        container.sprays.record(state.weapon, state.pending)
        _recorder.value = state.copy(
            recording = false,
            pending = emptyList(),
            takes = state.takes + 1,
            message = "Saved ${state.pending.size} live samples for ${state.weapon}"
        )
    }

    fun clearWeapon(weapon: String) = container.sprays.clearWeapon(weapon)

    fun curve(weapon: String): FloatArray = container.engine.previewSprayCurve(weapon)

    fun recommendation(): String {
        val state = engine.value
        val cfg = settings.value
        return when {
            state.thermalSeverity >= 3 -> "Phone is hot — drop the AI to 30 FPS and lower confidence sliders."
            state.dropped > 60 -> "Frames are being dropped — target 30 FPS or turn the upscale pass off."
            state.latencyMs > (1000f / cfg.targetFps) * 1.6f -> "Inference is slower than the frame budget — lower the target FPS."
            state.battery <= 20 -> "Battery low — 30 FPS keeps the phone alive longer."
            else -> "Headroom looks fine. 30 FPS is the accuracy default; raise it only while cool."
        }
    }

    fun openOverlayPermission() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openAccessibilitySettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openBatterySettings() {
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openAppInfo() {
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun panelLabel(): String = when (settings.value.aimMode) {
        AimMode.OFF -> "Aim off · ESP only"
        AimMode.ASSIST -> "Body assist"
        AimMode.HEADLOCK -> "Head lock"
    }
}
