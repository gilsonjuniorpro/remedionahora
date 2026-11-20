package com.remdionahora.feature.caregiver.dependents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.remdionahora.core.caregiver.domain.CaregiverRepository
import com.remdionahora.core.caregiver.domain.DependentSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DependentListViewModel @Inject constructor(
    private val caregiverRepository: CaregiverRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<DependentListUiState>(DependentListUiState.Loading)
    val uiState: StateFlow<DependentListUiState> = _uiState.asStateFlow()
    private var showOnlyPending = false
    private var searchQuery = ""
    private var sortOrder: DependentSortOrder = DependentSortOrder.NAME
    private var relationshipFilter: String? = null
    private var cached: List<DependentSummary> = emptyList()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DependentListUiState.Loading
            _uiState.value = caregiverRepository.listDependents().fold(
                onSuccess = { dependents ->
                    cached = dependents
                    if (dependents.isEmpty()) DependentListUiState.Empty
                    else DependentListUiState.Success(
                        DependentListContent(dependents, showOnlyPending, searchQuery, sortOrder, relationshipFilter),
                    )
                },
                onFailure = { DependentListUiState.Error(canRetry = true) },
            )
        }
    }

    fun onTogglePendingFilter() {
        showOnlyPending = !showOnlyPending
        publishCachedSuccess()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        publishCachedSuccess()
    }

    fun onCycleSortOrder() {
        sortOrder = when (sortOrder) {
            DependentSortOrder.NAME -> DependentSortOrder.PENDING_DESC
            DependentSortOrder.PENDING_DESC -> DependentSortOrder.PENDING_ASC
            DependentSortOrder.PENDING_ASC -> DependentSortOrder.NAME
        }
        publishCachedSuccess()
    }

    fun onCycleRelationshipFilter() {
        val options = listOf<String?>(null) + cached.map { it.relationshipLabel }.distinct().sorted()
        val index = options.indexOf(relationshipFilter).let { if (it < 0) 0 else it }
        relationshipFilter = options[(index + 1) % options.size]
        publishCachedSuccess()
    }

    private fun publishCachedSuccess() {
        val current = _uiState.value
        if (current is DependentListUiState.Success) {
            _uiState.value = DependentListUiState.Success(
                current.content.copy(
                    showOnlyPending = showOnlyPending,
                    searchQuery = searchQuery,
                    sortOrder = sortOrder,
                    relationshipFilter = relationshipFilter,
                ),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = DependentListUiState.Success(
                DependentListContent(cached, showOnlyPending, searchQuery, sortOrder, relationshipFilter),
            )
        }
    }

    fun onConfirmRemoteDose(dependentId: String) {
        viewModelScope.launch {
            caregiverRepository.confirmRemoteDose(dependentId)
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = DependentListUiState.Error(canRetry = true)
                }
        }
    }

    fun onConfirmAllPending() {
        viewModelScope.launch {
            caregiverRepository.confirmAllPendingDoses()
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = DependentListUiState.Error(canRetry = true)
                }
        }
    }

    fun onSaveNote(dependentId: String, note: String) {
        viewModelScope.launch {
            caregiverRepository.updateNote(dependentId, note)
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = DependentListUiState.Error(canRetry = true)
                }
        }
    }

    fun onClearAllNotes() {
        viewModelScope.launch {
            caregiverRepository.clearAllNotes()
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = DependentListUiState.Error(canRetry = true)
                }
        }
    }

    fun onClearNote(dependentId: String) {
        onSaveNote(dependentId, "")
    }
}
