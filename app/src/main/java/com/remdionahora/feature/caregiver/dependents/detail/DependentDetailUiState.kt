package com.remdionahora.feature.caregiver.dependents.detail

import com.remdionahora.core.caregiver.domain.DependentSummary

sealed interface DependentDetailUiState {
    data object Loading : DependentDetailUiState
    data object NotFound : DependentDetailUiState
    data class Ready(val dependent: DependentSummary, val statusMessage: String? = null) : DependentDetailUiState
    data class Error(val canRetry: Boolean) : DependentDetailUiState
}
