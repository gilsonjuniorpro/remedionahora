package com.remdionahora.feature.caregiver.dependents

import com.remdionahora.core.caregiver.domain.DependentSummary

data class DependentListContent(
    val dependents: List<DependentSummary>,
    val showOnlyPending: Boolean = false,
) {
    val visibleDependents: List<DependentSummary>
        get() = if (showOnlyPending) dependents.filter { it.pendingDoses > 0 } else dependents

    val isFilteredEmpty: Boolean
        get() = showOnlyPending && dependents.isNotEmpty() && visibleDependents.isEmpty()
}

sealed interface DependentListUiState {
    data object Loading : DependentListUiState
    data object Empty : DependentListUiState
    data class Success(val content: DependentListContent) : DependentListUiState
    data class Error(val canRetry: Boolean) : DependentListUiState
}
