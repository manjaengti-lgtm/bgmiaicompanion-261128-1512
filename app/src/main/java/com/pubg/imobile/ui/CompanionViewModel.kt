package com.pubg.imobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pubg.imobile.AppContainer
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.engine.RecordState
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEvent
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SprayProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CompanionViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<AppSettings> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val engine: StateFlow<EngineState> = container.engine.state
    val record: StateFlow<RecordState> = container.engine.record
    val events: StateFlow<List<SecurityEvent>> = container.securityLog.events
    val downloads = container.models.states
    val sprayProfiles: StateFlow<Map<String, SprayProfile>> = container.sprays.profiles

    private val _banner = MutableStateFlow<String?>(null)
    val banner: StateFlow<String?> = _banner.asStateFlow()

    fun update(block: (AppSettings) -> AppSettings) {
        viewModelScope.launch { container.settings.update(block) }
    }

    fun showBanner(text: String?) {
        _banner.value = text
    }

    fun log(type: SecurityEventType, level: String = "INFO", vararg fields: Pair<String, String>) {
        container.securityLog.log(type, level, *fields)
    }

    fun clearLog() {
        container.securityLog.clear()
    }

    fun installedModels(): List<String> = container.models.installedIds()

    fun modelState(id: String) = container.models.stateFor(id)

    fun downloadModel(id: String) = container.models.download(id)

    fun deleteModel(id: String) = container.models.delete(id)

    fun modelSize(id: String): Long = container.models.sizeOnDisk(id)

    fun recordedChecksum(id: String): String? = container.models.recordedChecksum(id)

    fun startRecording(weapon: String, take: Int) = container.engine.startRecording(weapon, take)

    fun finishRecording(weapon: String) {
        val samples = container.engine.finishRecording()
        container.sprays.record(weapon, samples)
        container.securityLog.log(
            SecurityEventType.SPRAY_RECORDED,
            "INFO",
            "weapon" to weapon,
            "samples" to samples.size.toString()
        )
    }

    fun clearWeapon(weapon: String) {
        container.sprays.clearWeapon(weapon)
        container.securityLog.log(SecurityEventType.SETTING_CHANGED, "INFO", "cleared spray" to weapon)
    }

    fun previewCurve(weapon: String): FloatArray = container.engine.previewSprayCurve(weapon)

    fun isGenericWeapon(weapon: String): Boolean = container.sprays.isGeneric(weapon)

    fun compatibilityIssues(): List<String> = container.engine.compatibilityIssues()

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { CompanionViewModel(container) }
        }
    }
}
