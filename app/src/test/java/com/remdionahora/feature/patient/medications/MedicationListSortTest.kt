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
class MedicationListSortTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onCycleSortOrder_sortsByRemainingAscending() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(
                listOf(
                    MedicationSummary("a", "Beta", "10 mg", 10, 5, listOf("08:00")),
                    MedicationSummary("b", "Alpha", "10 mg", 2, 5, listOf("08:00")),
                ),
            ),
        )
        val vm = MedicationListViewModel(repository)
        advanceUntilIdle()
        vm.onCycleSortOrder()
        advanceUntilIdle()
        val state = vm.uiState.value as MedicationListUiState.Success
        assertThat(state.content.sortOrder).isEqualTo(MedicationSortOrder.REMAINING_ASC)
        assertThat(state.content.visibleMedications.map { it.id }).containsExactly("b", "a").inOrder()
    }

    @Test
    fun content_sortsByNameByDefault() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("2", "Zeta", "10 mg", 1, 5, listOf("08:00")),
                MedicationSummary("1", "Alpha", "10 mg", 9, 5, listOf("08:00")),
            ),
        )
        assertThat(content.visibleMedications.map { it.name }).containsExactly("Alpha", "Zeta").inOrder()
    }
}
