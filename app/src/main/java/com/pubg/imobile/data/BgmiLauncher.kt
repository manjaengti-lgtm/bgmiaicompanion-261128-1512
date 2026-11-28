package com.pubg.imobile.data

import android.content.Context
import android.content.Intent
import com.pubg.imobile.CompanionApp

object BgmiLauncher {

    fun isInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(CompanionApp.BGMI_PACKAGE, 0)
        true
    }.getOrDefault(false)

    fun launch(context: Context): Boolean = runCatching {
        val intent = context.packageManager
            .getLaunchIntentForPackage(CompanionApp.BGMI_PACKAGE)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
