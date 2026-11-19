package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import com.remdionahora.core.caregiver.fakes.FakeCaregiverRepository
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
class DependentListConfirmDoseViewModelTest {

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
    fun onConfirmRemoteDose_refreshesListAfterSuccess() = runTest(dispatcher) {
        val dependent = DependentSummary("dep_maria", "Maria Souza", "Mãe", 2)
        val repository = FakeCaregiverRepository(
            result = Result.success(listOf(dependent)),
            confirmResult = Result.success(dependent.copy(pendingDoses = 1)),
        )
        val viewModel = DependentListViewModel(repository)
        advanceUntilIdle()

        viewModel.onConfirmRemoteDose("dep_maria")
        advanceUntilIdle()

        assertThat(repository.confirmCalls).isEqualTo(1)
        assertThat(repository.lastConfirmedId).isEqualTo("dep_maria")
        assertThat(repository.listCalls).isAtLeast(2)
    }
}
