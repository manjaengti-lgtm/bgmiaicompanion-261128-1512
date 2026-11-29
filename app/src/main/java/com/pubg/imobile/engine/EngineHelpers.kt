package com.pubg.imobile.engine

import android.os.SystemClock

/**
 * Small public helpers the overlay panel and the screens use so the engine internals
 * stay private. Kept in their own file so CompanionEngine needs no edits for them.
 */
fun CompanionEngine.clearAimEngagement() {
    val current = state.value
    if (current.aimEngaged || current.aimTarget != null) {
        pushState(current.copy(aimEngaged = false))
    }
}

/** Milliseconds since boot, used by callers that need a monotonic stamp. */
fun monotonicMs(): Long = SystemClock.elapsedRealtime()
