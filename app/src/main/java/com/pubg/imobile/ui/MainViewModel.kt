package com.pubg.imobile.ui

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pubg.imobile.AppContainer
import com.pubg.imobile.data.CompanionPermissions
import com.pubg.imobile.data.DownloadState
import com.pubg.imobile.data.isBgmiInstalled
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEventType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PermissionSnapshot(
    val overlay: Boolean = false,
    val accessibility: Boolean = false,
    val notifications: Boolean = false,
    val battery: Boolean = false
) {
    val allReady: Boolean get() = overlay && accessibility
}

class MainViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val engineState: StateFlow<EngineState> = container.engine.state

    /** Live download progress per model id, straight from the model repository. */
    val downloads: StateFlow<Map<String, DownloadState>> = container.models.states

    /** Model ids that are fully installed on disk and verified with a stored checksum. */
    val installed: StateFlow<Set<String>> = container.models.states
        .map { states ->
            val finished = states.filterValues { it is DownloadState.Done }.keys
            (finished + container.models.installedIds()).toSet()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            container.models.installedIds().toSet()
        )

    private val _permissions = MutableStateFlow(PermissionSnapshot())
    val permissions: StateFlow<PermissionSnapshot> = _permissions.asStateFlow()

    private val _bgmiInstalled = MutableStateFlow(false)
    val bgmiInstalled: StateFlow<Boolean> = _bgmiInstalled.asStateFlow()

    private val _compatIssues = MutableStateFlow<List<String>>(emptyList())
    val compatIssues: StateFlow<List<String>> = _compatIssues.asStateFlow()

    fun refresh(context: Context) {
        _permissions.value = PermissionSnapshot(
            overlay = CompanionPermissions.hasOverlay(context),
            accessibility = CompanionAccessibilityService.isEnabled(context),
            notifications = CompanionPermissions.hasNotifications(context),
            battery = CompanionPermissions.ignoresBattery(context)
        )
        _bgmiInstalled.value = context.isBgmiInstalled()
        _compatIssues.value = container.engine.compatibilityIssues()
    }

    fun projectionManager(context: Context): MediaProjectionManager? =
        context.getSystemService(MediaProjectionManager::class.java)

    fun projectionIntent(context: Context): Intent? = runCatching {
        projectionManager(context)?.createScreenCaptureIntent()
    }.getOrNull()

    fun update(block: (AppSettings) -> AppSettings) {
        viewModelScope.launch { container.settings.update(block) }
    }

    fun setMaster(enabled: Boolean) {
        viewModelScope.launch {
            container.settings.update { it.copy(masterEnabled = enabled) }
            container.securityLog.log(
                if (enabled) SecurityEventType.ARM_ON else SecurityEventType.ARM_OFF,
                "INFO",
                "source" to "app"
            )
        }
    }

    fun toggleMaster() {
        setMaster(!settings.value.masterEnabled)
    }

    fun finishOnboarding() {
        viewModelScope.launch { container.settings.update { it.copy(onboardingDone = true) } }
    }

    fun acceptCompat() {
        viewModelScope.launch { container.settings.update { it.copy(compatAccepted = true) } }
    }

    fun clearLog() = container.securityLog.clear()

    fun logEvent(type: SecurityEventType, vararg fields: Pair<String, String>) {
        container.securityLog.log(type, "INFO", *fields)
    }

    fun downloadModel(id: String) = container.models.download(id)

    fun deleteModel(id: String) = container.models.delete(id)

    fun chooseModel(id: String) {
        viewModelScope.launch { container.settings.update { it.copy(activeModelId = id) } }
    }

    fun modelStates() = container.models.states

    fun modelRepo() = container.models

    fun securityEvents() = container.securityLog.events

    fun stopEngine() = container.engine.stop()

    fun sprayProfiles() = container.sprays

    fun recordSpray(weapon: String, samples: List<com.pubg.imobile.model.SpraySample>) =
        container.sprays.record(weapon, samples)

    fun clearSpray(weapon: String) = container.sprays.clearWeapon(weapon)

    val sdkInt: Int get() = Build.VERSION.SDK_INT
}
