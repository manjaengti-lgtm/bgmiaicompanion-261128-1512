package com.pubg.imobile

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class CompanionApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createChannel()
        container.logCrashRecoveryIfNeeded()
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.capture_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.capture_channel_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "companion_capture"
        const val NOTIFICATION_ID = 4101
        const val BGMI_PACKAGE = "com.pubg.imobile"
    }
}
