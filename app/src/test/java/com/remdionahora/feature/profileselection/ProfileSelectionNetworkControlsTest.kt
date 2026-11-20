package com.remdionahora.feature.profileselection

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.demo.fakes.FakeDemoSessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSelectionNetworkControlsTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onToggleForceFailure_flipsSimulatorFlag() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator()
        val viewModel = ProfileSelectionViewModel(FakeDemoSessionRepository(), simulator)
        viewModel.onToggleForceFailure()
        assertThat(simulator.forceFailure).isTrue()
        viewModel.onToggleForceFailure()
        assertThat(simulator.forceFailure).isFalse()
    }

    @Test
    fun onCycleLatencyPreset_walksThroughFixedPresets() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 250L }
        val viewModel = ProfileSelectionViewModel(FakeDemoSessionRepository(), simulator)
        viewModel.onCycleLatencyPreset()
        assertThat(simulator.latencyMillis).isEqualTo(1_000L)
        viewModel.onCycleLatencyPreset()
        assertThat(simulator.latencyMillis).isEqualTo(2_000L)
        viewModel.onCycleLatencyPreset()
        assertThat(simulator.latencyMillis).isEqualTo(0L)
        viewModel.onCycleLatencyPreset()
        assertThat(simulator.latencyMillis).isEqualTo(250L)
    }
}
