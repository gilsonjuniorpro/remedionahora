package com.remdionahora.feature.caregiver.dependents

import com.remdionahora.core.caregiver.domain.DependentSummary

data class DependentListContent(
    val dependents: List<DependentSummary>,
    val showOnlyPending: Boolean = false,
    val searchQuery: String = "",
) {
    val visibleDependents: List<DependentSummary>
        get() = dependents
            .asSequence()
            .filter { !showOnlyPending || it.pendingDoses > 0 }
            .filter {
                searchQuery.isBlank() ||
                    it.displayName.contains(searchQuery.trim(), ignoreCase = true)
            }
            .toList()

    val isFilteredEmpty: Boolean
        get() = dependents.isNotEmpty() && visibleDependents.isEmpty()

    val totalPendingDoses: Int
        get() = dependents.sumOf { it.pendingDoses }
}

sealed interface DependentListUiState {
    data object Loading : DependentListUiState
    data object Empty : DependentListUiState
    data class Success(val content: DependentListContent) : DependentListUiState
    data class Error(val canRetry: Boolean) : DependentListUiState
}
