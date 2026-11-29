package com.pubg.imobile.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

/**
 * Installed-app helpers. The game keeps its own package id (com.pubg.imobile) while this
 * companion uses com.arin.bgmicompanion, so both apps live side by side.
 */
fun Context.isBgmiInstalled(): Boolean {
    val manager = packageManager
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageInfo(AppPackages.BGMI_PACKAGE, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            manager.getPackageInfo(AppPackages.BGMI_PACKAGE, 0)
        }
    }.isSuccess
}

/** Normal Android launcher intent for BGMI, exactly as the home screen launcher would send. */
fun Context.bgmiLaunchIntent(): Intent? = runCatching {
    packageManager.getLaunchIntentForPackage(AppPackages.BGMI_PACKAGE)
        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}.getOrNull()
