package com.pubg.imobile.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.capture.CaptureService
import com.pubg.imobile.data.AppPackages
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SpraySample
import com.pubg.imobile.model.modelById
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CompanionViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as CompanionApp).container

    val settings: StateFlow<AppSettings?> = container.settings.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val engineState = container.engine.state
    val logEvents = container.securityLog.events
    val modelStates = container.models.states
    val sprayProfiles = container.sprays.profiles

    fun update(block: (AppSettings) -> AppSettings) {
        viewModelScope.launch { container.settings.update(block) }
    }

    fun note(message: String) {
        container.securityLog.log(SecurityEventType.CRASH_RECOVERED, "INFO", "note" to message)
    }

    fun startCapture(context: Context, resultCode: Int, data: Intent) {
        CaptureService.startContext(context, resultCode, data)
    }

    fun stopCapture(context: Context) {
        CaptureService.stopContext(context)
    }

    fun bgmiInstalled(): Boolean = AppPackages.isInstalled(getApplication())

    fun openBgmi(context: Context): Boolean = AppPackages.launch(context)

    fun installedModelIds(): List<String> = container.models.installedIds()

    fun isModelInstalled(id: String): Boolean = container.models.isInstalled(id)

    fun modelSize(id: String): Long = container.models.sizeOnDisk(id)

    fun modelChecksum(id: String): String? = container.models.recordedChecksum(id)

    fun modelApproxSize(id: String): Long = modelById(id).approxBytes

    fun downloadModel(id: String) = container.models.download(id)

    fun deleteModel(id: String) = container.models.delete(id)

    fun compatibilityIssues(): List<String> = container.engine.compatibilityIssues()

    fun clearLog() = container.securityLog.clear()

    fun curveFor(weapon: String): FloatArray =
        container.sprays.profileFor(weapon).samples.map { it.dy }.toFloatArray()

    fun isGenericCurve(weapon: String): Boolean = container.sprays.isGeneric(weapon)

    fun recordingsFor(weapon: String): Int = container.sprays.profiles.value[weapon]?.recordings ?: 0

    fun clearWeapon(weapon: String) = container.sprays.clearWeapon(weapon)

    /** Samples the live recoil pull for 1.6 s and stores it as one take for the weapon. */
    fun recordTake(weapon: String, onFinished: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.Default) {
            val samples = ArrayList<SpraySample>()
            val start = SystemClock.elapsedRealtime()
            while (SystemClock.elapsedRealtime() - start < 1600) {
                delay(50)
                val pull = container.engine.lastAimDragY
                if (pull > 0.1f) {
                    val t = (SystemClock.elapsedRealtime() - start) / 1600f
                    samples.add(SpraySample(t = t, dy = pull))
                }
            }
            if (samples.size >= 3) container.sprays.record(weapon, samples)
            onFinished(samples.size)
        }
    }
}
