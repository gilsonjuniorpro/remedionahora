package com.remdionahora.core.demo

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DemoNetworkSimulatorLatencyTest {
    @Test
    fun nextLatencyPreset_cyclesFixedValues() {
        assertThat(DemoNetworkSimulator.nextLatencyPreset(250L)).isEqualTo(1_000L)
        assertThat(DemoNetworkSimulator.nextLatencyPreset(1_000L)).isEqualTo(2_000L)
        assertThat(DemoNetworkSimulator.nextLatencyPreset(2_000L)).isEqualTo(0L)
        assertThat(DemoNetworkSimulator.nextLatencyPreset(0L)).isEqualTo(250L)
    }

    @Test
    fun cycleLatencyPreset_updatesSimulatorValue() {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 250L }
        simulator.cycleLatencyPreset()
        assertThat(simulator.latencyMillis).isEqualTo(1_000L)
    }
}
