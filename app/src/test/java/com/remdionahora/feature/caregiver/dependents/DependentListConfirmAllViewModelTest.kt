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
class DependentListConfirmAllViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onConfirmAllPending_refreshesList() = runTest(dispatcher) {
        val deps = listOf(DependentSummary("1", "Maria", "Mãe", 2))
        val repository = FakeCaregiverRepository(
            result = Result.success(deps),
            confirmAllResult = Result.success(deps.map { it.copy(pendingDoses = 0) }),
        )
        val vm = DependentListViewModel(repository)
        advanceUntilIdle()
        vm.onConfirmAllPending()
        advanceUntilIdle()
        assertThat(repository.confirmAllCalls).isEqualTo(1)
        assertThat(repository.listCalls).isAtLeast(2)
    }
}
