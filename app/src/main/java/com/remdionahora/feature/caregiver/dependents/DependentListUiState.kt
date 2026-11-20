package com.remdionahora.feature.caregiver.dependents

import com.remdionahora.core.caregiver.domain.DependentSummary

data class DependentListContent(
    val dependents: List<DependentSummary>,
    val showOnlyPending: Boolean = false,
    val searchQuery: String = "",
    val sortOrder: DependentSortOrder = DependentSortOrder.NAME,
    val relationshipFilter: String? = null,
    val showOnlyWithNotes: Boolean = false,
) {
    val visibleDependents: List<DependentSummary>
        get() {
            val filtered = dependents
                .asSequence()
                .filter { !showOnlyPending || it.pendingDoses > 0 }
                .filter { relationshipFilter == null || it.relationshipLabel == relationshipFilter }
                .filter { !showOnlyWithNotes || it.note.isNotBlank() }
                .filter {
                    searchQuery.isBlank() ||
                        it.displayName.contains(searchQuery.trim(), ignoreCase = true)
                }
            return when (sortOrder) {
                DependentSortOrder.NAME -> filtered.sortedBy { it.displayName.lowercase() }.toList()
                DependentSortOrder.PENDING_DESC -> filtered.sortedByDescending { it.pendingDoses }.toList()
                DependentSortOrder.PENDING_ASC -> filtered.sortedBy { it.pendingDoses }.toList()
            }
        }

    val isFilteredEmpty: Boolean
        get() = dependents.isNotEmpty() && visibleDependents.isEmpty()

    val totalPendingDoses: Int
        get() = dependents.sumOf { it.pendingDoses }

    val notesCount: Int
        get() = dependents.count { it.note.isNotBlank() }

    val zeroPendingCount: Int
        get() = dependents.count { it.pendingDoses == 0 }

    val pendingDependentCount: Int
        get() = dependents.count { it.pendingDoses > 0 }
}

sealed interface DependentListUiState {
    data object Loading : DependentListUiState
    data object Empty : DependentListUiState
    data class Success(val content: DependentListContent) : DependentListUiState
    data class Error(val canRetry: Boolean) : DependentListUiState
}
