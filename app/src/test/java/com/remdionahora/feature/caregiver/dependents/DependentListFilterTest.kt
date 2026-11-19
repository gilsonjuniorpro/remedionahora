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
class DependentListFilterTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onTogglePendingFilter_showsOnlyPendingDependents() = runTest(dispatcher) {
        val vm = DependentListViewModel(
            FakeCaregiverRepository(
                Result.success(
                    listOf(
                        DependentSummary("1", "Maria", "Mãe", 2),
                        DependentSummary("2", "João", "Pai", 0),
                    ),
                ),
            ),
        )
        advanceUntilIdle()
        vm.onTogglePendingFilter()
        advanceUntilIdle()
        val state = vm.uiState.value as DependentListUiState.Success
        assertThat(state.content.visibleDependents.map { it.id }).containsExactly("1")
    }
}
