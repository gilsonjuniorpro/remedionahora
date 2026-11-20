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
class DependentListClearAllNotesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun onClearAllNotes_refreshesList() = runTest(dispatcher) {
        val repository = FakeCaregiverRepository(
            result = Result.success(listOf(DependentSummary("1", "Ana", "Filha", 1, "nota"))),
        )
        val viewModel = DependentListViewModel(repository)
        advanceUntilIdle()
        val before = repository.listCalls
        viewModel.onClearAllNotes()
        advanceUntilIdle()
        assertThat(repository.listCalls).isGreaterThan(before)
    }
}
