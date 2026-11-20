package com.remdionahora.feature.patient.medications.detail

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import com.remdionahora.core.medication.fakes.FakeMedicationRepository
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
class MedicationDetailRefillViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onRefillStock_updatesReadyMedication() = runTest(dispatcher) {
        val original = MedicationSummary("med-1", "Losartana", "50 mg", 2, 5, listOf("08:00"))
        val refilled = original.copy(remainingDoses = 12)
        val repository = FakeMedicationRepository(result = Result.success(listOf(original)))
        repository.setRefillResult(Result.success(refilled))
        val viewModel = MedicationDetailViewModel(repository, SavedStateHandle(mapOf("medicationId" to "med-1")))
        advanceUntilIdle()
        viewModel.onRefillStock()
        advanceUntilIdle()
        val state = viewModel.uiState.value as MedicationDetailUiState.Ready
        assertThat(state.medication.remainingDoses).isEqualTo(12)
        assertThat(repository.refillCalls).isEqualTo(1)
    }
}
