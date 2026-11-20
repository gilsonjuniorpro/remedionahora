package com.remdionahora.core.demo

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class DemoNetworkSimulatorFailureTest {
    @Test
    fun run_throwsWhenForceFailureEnabled() = runTest {
        val simulator = DemoNetworkSimulator().apply {
            latencyMillis = 0
            forceFailure = true
        }
        val error = runCatching { simulator.run { "ok" } }.exceptionOrNull()
        assertThat(error).isNotNull()
        assertThat(error!!.message).isEqualTo(DemoNetworkSimulator.FORCED_FAILURE_MESSAGE)
    }
}
