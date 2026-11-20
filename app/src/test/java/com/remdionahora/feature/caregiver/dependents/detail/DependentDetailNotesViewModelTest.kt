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
class DependentDetailNotesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onSaveDemoNote_updatesReadyNote() = runTest(dispatcher) {
        val original = DependentSummary("1", "Ana", "Filha", 1)
        val repository = FakeCaregiverRepository(result = Result.success(listOf(original)))
        val viewModel = DependentDetailViewModel(repository, SavedStateHandle(mapOf("dependentId" to "1")))
        advanceUntilIdle()
        viewModel.onSaveDemoNote()
        advanceUntilIdle()
        val state = viewModel.uiState.value as DependentDetailUiState.Ready
        assertThat(state.dependent.note).isEqualTo("Checar estoque amanhã")
    }

    @Test
    fun onClearNote_clearsReadyNote() = runTest(dispatcher) {
        val original = DependentSummary("1", "Ana", "Filha", 1, "nota")
        val repository = FakeCaregiverRepository(result = Result.success(listOf(original)))
        val viewModel = DependentDetailViewModel(repository, SavedStateHandle(mapOf("dependentId" to "1")))
        advanceUntilIdle()
        viewModel.onClearNote()
        advanceUntilIdle()
        val state = viewModel.uiState.value as DependentDetailUiState.Ready
        assertThat(state.dependent.note).isEmpty()
    }
}
