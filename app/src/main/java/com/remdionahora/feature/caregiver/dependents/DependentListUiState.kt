package com.remdionahora.feature.caregiver.dependents

import com.remdionahora.core.caregiver.domain.DependentSummary

sealed interface DependentListUiState {
    data object Loading : DependentListUiState
    data object Empty : DependentListUiState
    data class Success(val dependents: List<DependentSummary>) : DependentListUiState
    data class Error(val canRetry: Boolean) : DependentListUiState
}
