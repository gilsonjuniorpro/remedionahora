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
class MedicationListRefreshViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun refresh_reloadsCatalog() = runTest(dispatcher) {
        val repository = FakeMedicationRepository(
            result = Result.success(listOf(MedicationSummary("1", "A", "10 mg", 5, 3, listOf("08:00")))),
        )
        val vm = MedicationListViewModel(repository)
        advanceUntilIdle()
        val before = repository.listCalls
        vm.refresh()
        advanceUntilIdle()
        assertThat(repository.listCalls).isEqualTo(before + 1)
    }
}
