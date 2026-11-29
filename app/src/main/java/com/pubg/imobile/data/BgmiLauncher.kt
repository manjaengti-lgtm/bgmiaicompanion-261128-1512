package com.pubg.imobile.data

import android.content.Context
import android.content.Intent

object BgmiLauncher {

    fun isInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(AppPackages.BGMI_PACKAGE, 0)
    }.isSuccess

    fun open(context: Context): Boolean = runCatching {
        val intent = context.packageManager.getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
