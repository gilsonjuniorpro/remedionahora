package com.remdionahora.feature.caregiver.dependents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.remdionahora.core.caregiver.domain.CaregiverRepository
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

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DependentListUiState.Loading
            _uiState.value = caregiverRepository.listDependents().fold(
                onSuccess = { if (it.isEmpty()) DependentListUiState.Empty else DependentListUiState.Success(it) },
                onFailure = { DependentListUiState.Error(canRetry = true) },
            )
        }
    }
}
