package com.remdionahora.feature.caregiver.dependents.detail

import androidx.lifecycle.SavedStateHandle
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
class DependentDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun init_exposesReadyWhenDependentExists() = runTest(dispatcher) {
        val repository = FakeCaregiverRepository(
            result = Result.success(listOf(DependentSummary("1", "Ana", "Filha", 2, "nota"))),
        )
        val viewModel = DependentDetailViewModel(repository, SavedStateHandle(mapOf("dependentId" to "1")))
        advanceUntilIdle()
        val state = viewModel.uiState.value as DependentDetailUiState.Ready
        assertThat(state.dependent.displayName).isEqualTo("Ana")
    }

    @Test
    fun init_exposesNotFoundWhenMissing() = runTest(dispatcher) {
        val viewModel = DependentDetailViewModel(
            FakeCaregiverRepository(result = Result.success(emptyList())),
            SavedStateHandle(mapOf("dependentId" to "missing")),
        )
        advanceUntilIdle()
        assertThat(viewModel.uiState.value).isEqualTo(DependentDetailUiState.NotFound)
    }
}
