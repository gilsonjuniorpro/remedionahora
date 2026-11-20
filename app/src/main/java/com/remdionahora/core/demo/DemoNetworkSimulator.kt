package com.remdionahora.core.demo

import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Controllable latency / failure knobs for the in-app mock backend.
 */
@Singleton
class DemoNetworkSimulator @Inject constructor() {
    @Volatile
    var latencyMillis: Long = DEFAULT_LATENCY_MILLIS

    @Volatile
    var forceFailure: Boolean = false

    suspend fun <T> run(block: suspend () -> T): T {
        if (latencyMillis > 0) {
            delay(latencyMillis)
        }
        if (forceFailure) {
            error(FORCED_FAILURE_MESSAGE)
        }
        return block()
    }

    fun cycleLatencyPreset() {
        latencyMillis = nextLatencyPreset(latencyMillis)
    }

    companion object {
        const val DEFAULT_LATENCY_MILLIS = 250L
        const val FORCED_FAILURE_MESSAGE = "Demo network failure"
        val LATENCY_PRESETS_MILLIS: List<Long> = listOf(0L, 250L, 1_000L, 2_000L)

        fun nextLatencyPreset(current: Long): Long {
            val index = LATENCY_PRESETS_MILLIS.indexOf(current)
            return if (index < 0) {
                DEFAULT_LATENCY_MILLIS
            } else {
                LATENCY_PRESETS_MILLIS[(index + 1) % LATENCY_PRESETS_MILLIS.size]
            }
        }
    }
}
