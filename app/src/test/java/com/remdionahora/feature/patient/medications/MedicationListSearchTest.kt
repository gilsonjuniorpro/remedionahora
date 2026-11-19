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
class MedicationListSearchTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onSearchQueryChange_filtersByNameIgnoreCase() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(
                listOf(
                    MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00")),
                    MedicationSummary("2", "Metformina", "850 mg", 4, 5, listOf("08:00")),
                ),
            ),
        )
        val viewModel = MedicationListViewModel(repository)
        advanceUntilIdle()

        viewModel.onSearchQueryChange("los")
        advanceUntilIdle()

        val state = viewModel.uiState.value as MedicationListUiState.Success
        assertThat(state.content.searchQuery).isEqualTo("los")
        assertThat(state.content.visibleMedications.map { it.id }).containsExactly("1")
    }

    @Test
    fun searchWithNoMatch_marksFilteredEmpty() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00")),
            ),
            searchQuery = "xyz",
        )
        assertThat(content.isFilteredEmpty).isTrue()
        assertThat(content.visibleMedications).isEmpty()
    }
}
