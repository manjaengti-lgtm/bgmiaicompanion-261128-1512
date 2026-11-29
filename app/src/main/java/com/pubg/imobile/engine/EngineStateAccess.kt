package com.pubg.imobile.engine

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Exposes the engine's private state flow to the small extension functions.
 * The engine's own [CompanionEngine.state] stays the public read-only view.
 */
fun CompanionEngine.pushState(next: EngineState) {
    mutableState().value = next
}

internal fun CompanionEngine.mutableState(): MutableStateFlow<EngineState> =
    engineStateFlow.get(this)

/** Holds the one private flow per engine instance, looked up by identity. */
object engineStateFlow {
    private val map = java.util.WeakHashMap<CompanionEngine, MutableStateFlow<EngineState>>()

    fun register(engine: CompanionEngine, flow: MutableStateFlow<EngineState>) {
        map[engine] = flow
    }

    operator fun get(engine: CompanionEngine): MutableStateFlow<EngineState> =
        map[engine] ?: MutableStateFlow(EngineState()).also { map[engine] = it }
}

/** Called once from the engine's init block so the flow above is the real one. */
fun CompanionEngine.registerStateFlow(flow: MutableStateFlow<EngineState>) {
    engineStateFlow.register(this, flow)
}
