package com.remdionahora.feature.caregiver.dependents.detail

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import com.remdionahora.core.caregiver.fakes.FakeCaregiverRepository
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
class DependentDetailConfirmViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onConfirmRemoteDose_updatesReadyDependent() = runTest(dispatcher) {
        val original = DependentSummary("1", "Ana", "Filha", 2)
        val updated = original.copy(pendingDoses = 1)
        val repository = FakeCaregiverRepository(result = Result.success(listOf(original)))
        repository.setConfirmResult(Result.success(updated))
        val viewModel = DependentDetailViewModel(repository, SavedStateHandle(mapOf("dependentId" to "1")))
        advanceUntilIdle()
        viewModel.onConfirmRemoteDose()
        advanceUntilIdle()
        val state = viewModel.uiState.value as DependentDetailUiState.Ready
        assertThat(state.dependent.pendingDoses).isEqualTo(1)
        assertThat(repository.confirmCalls).isEqualTo(1)
    }
}
