package com.pubg.imobile.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SprayProfile
import com.pubg.imobile.model.SpraySample
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as CompanionApp).container

    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val engineState = container.engine.state
    val events = container.securityLog.events
    val modelStates = container.models.states
    val profiles = container.sprays.profiles

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _installed = MutableStateFlow<List<String>>(emptyList())
    val installed: StateFlow<List<String>> = _installed.asStateFlow()

    init {
        viewModelScope.launch {
            container.settings.current()
            _loaded.value = true
        }
        refreshModels()
    }

    fun update(block: (AppSettings) -> AppSettings) {
        viewModelScope.launch { container.settings.update(block) }
    }

    fun refreshModels() {
        _installed.value = container.models.installedIds()
    }

    fun completeOnboarding() {
        update { it.copy(onboardingDone = true) }
    }

    fun setArmed(armed: Boolean) {
        update { it.copy(masterEnabled = armed) }
        logEvent(if (armed) SecurityEventType.ARM_ON else SecurityEventType.ARM_OFF, "source" to "app")
    }

    fun logEvent(type: SecurityEventType, vararg fields: Pair<String, String>) {
        container.securityLog.log(type, "INFO", *fields)
    }

    fun noteCapture(started: Boolean) {
        container.engine.noteStatus(if (started) "Capture request sent" else "Capture cancelled")
    }

    fun stopEngine() {
        com.pubg.imobile.capture.CaptureService.stopContext(getApplication())
    }

    fun downloadModel(id: String) {
        container.models.download(id)
    }

    fun deleteModel(id: String) {
        container.models.delete(id)
        refreshModels()
    }

    fun checksumFor(id: String): String? = container.models.recordedChecksum(id)

    fun sizeOnDisk(id: String): Long = container.models.sizeOnDisk(id)

    fun clearLog() = container.securityLog.clear()

    fun recordSpray(weapon: String, samples: List<SpraySample>) {
        container.sprays.record(weapon, samples)
    }

    fun clearWeapon(weapon: String) = container.sprays.clearWeapon(weapon)

    fun curveFor(weapon: String): SprayProfile = container.sprays.profileFor(weapon)

    fun isGeneric(weapon: String): Boolean = container.sprays.isGeneric(weapon)

    fun weaponList(): List<String> = com.pubg.imobile.data.SprayProfileRepository.COMMON_WEAPONS

    fun engineLastDragY(): Float = container.engine.lastAimDragY

    fun resetHud() {
        update { it.copy(hudMapsJson = "", lastScreenWidth = 0, lastScreenHeight = 0) }
    }
}
