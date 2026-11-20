package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.DoseEvent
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
class MedicationListClearHistoryViewModelTest {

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
    fun clearDoseHistory_emptiesEventsAndShowsStatus() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(
                listOf(MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00"))),
            ),
        )
        repository.setDoseEvents(listOf(DoseEvent("1", "Losartana", "Agora (demo)")))
        val viewModel = MedicationListViewModel(repository)
        advanceUntilIdle()

        viewModel.onClearDoseHistory()
        advanceUntilIdle()

        assertThat(repository.clearDoseEventsCalls).isEqualTo(1)
        val state = viewModel.uiState.value as MedicationListUiState.Success
        assertThat(state.content.doseEvents).isEmpty()
        assertThat(state.content.statusMessage).isEqualTo("history_cleared")
    }
}
