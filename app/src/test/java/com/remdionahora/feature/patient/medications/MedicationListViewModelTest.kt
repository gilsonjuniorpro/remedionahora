package com.remdionahora.feature.patient.medications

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
class MedicationListViewModelTest {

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
    fun init_exposesSuccessWhenCatalogHasItems() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(
                listOf(
                    MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00")),
                ),
            ),
        )
        val viewModel = MedicationListViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(MedicationListUiState.Success::class.java)
        assertThat((state as MedicationListUiState.Success).content.medications).hasSize(1)
    }

    @Test
    fun init_exposesEmptyWhenCatalogIsEmpty() = runTest(dispatcher) {
        val viewModel = MedicationListViewModel(FakeMedicationRepository())
        advanceUntilIdle()
        assertThat(viewModel.uiState.value).isEqualTo(MedicationListUiState.Empty)
    }

    @Test
    fun refresh_exposesUnavailableError() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.failure(MedicationError.Unavailable()),
        )
        val viewModel = MedicationListViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value as MedicationListUiState.Error
        assertThat(state.reason).isEqualTo(MedicationListErrorReason.UNAVAILABLE)
        assertThat(state.canRetry).isTrue()
    }
}
