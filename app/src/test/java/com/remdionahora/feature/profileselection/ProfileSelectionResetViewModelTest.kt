package com.remdionahora.feature.profileselection

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.domain.DemoProfile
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
class ProfileSelectionResetViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onResetDemo_clearsPersistedProfile() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository(initialProfile = DemoProfile.PATIENT)
        val viewModel = ProfileSelectionViewModel(repository, DemoNetworkSimulator())
        advanceUntilIdle()
        viewModel.onResetDemo()
        advanceUntilIdle()
        assertThat(repository.resetCalls).isEqualTo(1)
        assertThat(repository.activeProfile.value).isNull()
    }
}
