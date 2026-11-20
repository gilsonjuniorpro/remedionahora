package com.remdionahora.feature.patient.medications.detail

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationError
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
class MedicationDetailViewModelTest {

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
    fun init_exposesReadyWhenMedicationExists() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(
                listOf(
                    MedicationSummary("med-1", "Losartana", "50 mg", 12, 5, listOf("08:00")),
                ),
            ),
        )
        val viewModel = MedicationDetailViewModel(
            repository,
            SavedStateHandle(mapOf("medicationId" to "med-1")),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(MedicationDetailUiState.Ready::class.java)
        assertThat((state as MedicationDetailUiState.Ready).medication.name).isEqualTo("Losartana")
    }

    @Test
    fun init_exposesNotFoundWhenMedicationMissing() = runTest(dispatcher) {
        val viewModel = MedicationDetailViewModel(
            FakeMedicationRepository(result = Result.success(emptyList())),
            SavedStateHandle(mapOf("medicationId" to "missing")),
        )
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(MedicationDetailUiState.NotFound)
    }

    @Test
    fun refresh_exposesErrorWhenUnavailable() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.failure(MedicationError.Unavailable()),
        )
        val viewModel = MedicationDetailViewModel(
            repository,
            SavedStateHandle(mapOf("medicationId" to "med-1")),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as MedicationDetailUiState.Error
        assertThat(state.canRetry).isTrue()
    }
}
