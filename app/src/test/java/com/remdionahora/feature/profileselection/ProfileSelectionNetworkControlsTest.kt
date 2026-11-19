package com.remdionahora.feature.profileselection

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.demo.fakes.FakeDemoSessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSelectionNetworkControlsTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onToggleForceFailure_updatesSimulatorAndUi() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator()
        val viewModel = ProfileSelectionViewModel(FakeDemoSessionRepository(), simulator)
        advanceUntilIdle()
        viewModel.onToggleForceFailure()
        advanceUntilIdle()
        assertThat(simulator.forceFailure).isTrue()
        assertThat(viewModel.uiState.value.forceFailure).isTrue()
    }

    @Test
    fun onToggleHighLatency_switchesBetweenDefaultAndTwoSeconds() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator()
        val viewModel = ProfileSelectionViewModel(FakeDemoSessionRepository(), simulator)
        advanceUntilIdle()
        viewModel.onToggleHighLatency()
        advanceUntilIdle()
        assertThat(simulator.latencyMillis).isEqualTo(2_000L)
        viewModel.onToggleHighLatency()
        advanceUntilIdle()
        assertThat(simulator.latencyMillis).isEqualTo(DemoNetworkSimulator.DEFAULT_LATENCY_MILLIS)
    }
}
