package com.remdionahora.feature.patient.medications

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
class MedicationListFilterTest {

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
    fun onToggleLowStockFilter_showsOnlyLowStockMedications() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(
                listOf(
                    MedicationSummary("1", "A", "10 mg", 10, 5, listOf("08:00")),
                    MedicationSummary("2", "B", "10 mg", 2, 5, listOf("08:00")),
                ),
            ),
        )
        val viewModel = MedicationListViewModel(repository)
        advanceUntilIdle()

        viewModel.onToggleLowStockFilter()
        advanceUntilIdle()

        val state = viewModel.uiState.value as MedicationListUiState.Success
        assertThat(state.content.showOnlyLowStock).isTrue()
        assertThat(state.content.visibleMedications.map { it.id }).containsExactly("2")
    }
}
