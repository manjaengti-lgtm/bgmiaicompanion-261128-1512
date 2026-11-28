package com.pubg.imobile.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

/**
 * Finds and launches BGMI by the game's own package id. Our companion now has a different
 * applicationId, so every lookup here must use AppPackages.BGMI_PACKAGE and nothing else.
 */
object BgmiLauncher {

    fun isInstalled(context: Context): Boolean = runCatching {
        val manager = context.packageManager
        if (manager.getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE) != null) {
            true
        } else {
            // Fallback for the case where the game is installed but has no launcher intent exposed.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                manager.getPackageInfo(
                    AppPackages.BGMI_PACKAGE,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                manager.getPackageInfo(AppPackages.BGMI_PACKAGE, 0)
            }
            true
        }
    }.getOrDefault(false)

    fun launch(context: Context): Boolean = runCatching {
        val intent = context.packageManager
            .getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE)
            ?: return@runCatching false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    /** True when the given package is the game, not us. */
    fun isGamePackage(name: String?): Boolean = name == AppPackages.BGMI_PACKAGE
}
