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
class MedicationListMarkDoseViewModelTest {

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
    fun onDoseTaken_refreshesListAfterSuccessfulMark() = runTest(dispatcher) {
        val med = MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00"))
        val repository = FakeMedicationRepository(
            result = Result.success(listOf(med)),
            markResult = Result.success(med.copy(remainingDoses = 11)),
        )
        val viewModel = MedicationListViewModel(repository)
        advanceUntilIdle()

        viewModel.onDoseTaken("1")
        advanceUntilIdle()

        assertThat(repository.markCalls).isEqualTo(1)
        assertThat(repository.lastMarkedId).isEqualTo("1")
        assertThat(repository.listCalls).isAtLeast(2)
    }
}
