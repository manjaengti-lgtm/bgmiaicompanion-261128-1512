package com.pubg.imobile.data

import android.content.Context
import android.content.pm.PackageManager

/**
 * Package ids are kept apart on purpose.
 * BGMI is com.pubg.imobile. Our own app is com.arin.bgmicompanion, so the two can coexist.
 */
object AppPackages {

    const val BGMI_PACKAGE = "com.pubg.imobile"

    fun isGameInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(BGMI_PACKAGE, 0)
        true
    }.getOrElse { error ->
        error is PackageManager.NameNotFoundException
    }
}
