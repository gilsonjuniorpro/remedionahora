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
    private var cached: List<DependentSummary> = emptyList()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DependentListUiState.Loading
            _uiState.value = caregiverRepository.listDependents().fold(
                onSuccess = { dependents ->
                    cached = dependents
                    if (dependents.isEmpty()) DependentListUiState.Empty
                    else DependentListUiState.Success(DependentListContent(dependents, showOnlyPending))
                },
                onFailure = { DependentListUiState.Error(canRetry = true) },
            )
        }
    }

    fun onTogglePendingFilter() {
        showOnlyPending = !showOnlyPending
        val current = _uiState.value
        if (current is DependentListUiState.Success) {
            _uiState.value = DependentListUiState.Success(current.content.copy(showOnlyPending = showOnlyPending))
        } else if (cached.isNotEmpty()) {
            _uiState.value = DependentListUiState.Success(DependentListContent(cached, showOnlyPending))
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
}
