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
class ProfileSelectionViewModelTest {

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
    fun init_exposesPersistedProfileWhenPresent() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository(initialProfile = DemoProfile.PATIENT)
        val viewModel = ProfileSelectionViewModel(repository, DemoNetworkSimulator())

        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isLoading).isFalse()
        assertThat(viewModel.uiState.value.selectedProfile).isEqualTo(DemoProfile.PATIENT)
        assertThat(viewModel.uiState.value.availableProfiles)
            .containsExactlyElementsIn(DemoProfile.entries)
            .inOrder()
    }

    @Test
    fun onProfileSelected_updatesSessionAndUiState() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository()
        val viewModel = ProfileSelectionViewModel(repository, DemoNetworkSimulator())
        advanceUntilIdle()

        viewModel.onProfileSelected(DemoProfile.CAREGIVER)
        advanceUntilIdle()

        assertThat(repository.activeProfile.value).isEqualTo(DemoProfile.CAREGIVER)
        assertThat(viewModel.uiState.value.selectedProfile).isEqualTo(DemoProfile.CAREGIVER)
    }
}
