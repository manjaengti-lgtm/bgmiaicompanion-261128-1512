package com.pubg.imobile.data

/**
 * The two identities, kept in one place. The game's package is never derived from
 * context.packageName, because our own applicationId is now different from the game's.
 */
object AppPackages {

    /** BGMI itself. Used for the installed check, the launch intent and the manifest <queries>. */
    const val BGMI_PACKAGE: String = "com.pubg.imobile"

    /** Us. Different from the Kotlin namespace on purpose so we install as a separate app. */
    const val OUR_APPLICATION_ID: String = "com.arin.bgmicompanion"
}
