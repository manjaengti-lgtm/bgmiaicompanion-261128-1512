package com.pubg.imobile.data

import android.content.Context
import android.content.Intent

/**
 * Launches BGMI through its normal launcher intent. Nothing inside the game is touched.
 */
object BgmiLauncher {

    fun isInstalled(context: Context): Boolean = runCatching {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(AppPackages.BGMI_PACKAGE, 0)
        true
    }.getOrDefault(false)

    fun launch(context: Context): Boolean {
        val intent = runCatching {
            context.packageManager.getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE)
        }.getOrNull() ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}
