package com.pubg.imobile.data

/**
 * The game's own package id. Our app is com.arin.bgmicompanion, so every check against
 * BGMI must use this constant and never our own packageName.
 */
object AppPackages {

    const val BGMI_PACKAGE = "com.pubg.imobile"

    fun isGame(packageName: String?): Boolean = packageName == BGMI_PACKAGE
}
