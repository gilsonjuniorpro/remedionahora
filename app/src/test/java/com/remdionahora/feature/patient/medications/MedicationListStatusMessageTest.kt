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
class MedicationListStatusMessageTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onDoseTaken_exposesStatusMessage() = runTest(dispatcher) {
        val med = MedicationSummary("1", "A", "10 mg", 5, 3, listOf("08:00"))
        val repository = FakeMedicationRepository(
            result = Result.success(listOf(med)),
            markResult = Result.success(med.copy(remainingDoses = 4)),
        )
        val vm = MedicationListViewModel(repository)
        advanceUntilIdle()
        vm.onDoseTaken("1")
        advanceUntilIdle()
        val state = vm.uiState.value as MedicationListUiState.Success
        assertThat(state.content.statusMessage).isEqualTo("dose_taken")
    }
}
