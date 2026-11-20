package com.remdionahora.feature.caregiver.dependents.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.remdionahora.core.caregiver.domain.CaregiverError
import com.remdionahora.core.caregiver.domain.CaregiverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DependentDetailViewModel @Inject constructor(
    private val caregiverRepository: CaregiverRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val dependentId: String = checkNotNull(savedStateHandle["dependentId"])
    private val _uiState = MutableStateFlow<DependentDetailUiState>(DependentDetailUiState.Loading)
    val uiState: StateFlow<DependentDetailUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DependentDetailUiState.Loading
            _uiState.value = caregiverRepository.getDependent(dependentId).fold(
                onSuccess = { DependentDetailUiState.Ready(it) },
                onFailure = { error ->
                    when (error) {
                        is CaregiverError.NotFound -> DependentDetailUiState.NotFound
                        else -> DependentDetailUiState.Error(canRetry = true)
                    }
                },
            )
        }
    }

    fun onConfirmRemoteDose() {
        viewModelScope.launch {
            caregiverRepository.confirmRemoteDose(dependentId)
                .onSuccess { dependent ->
                    _uiState.value = DependentDetailUiState.Ready(dependent, statusMessage = "dose_confirmed")
                }
                .onFailure { error ->
                    _uiState.value = when (error) {
                        is CaregiverError.NotFound -> DependentDetailUiState.NotFound
                        else -> DependentDetailUiState.Error(canRetry = true)
                    }
                }
        }
    }

    fun onSaveDemoNote() {
        viewModelScope.launch {
            caregiverRepository.updateNote(dependentId, DEMO_NOTE)
                .onSuccess { dependent ->
                    _uiState.value = DependentDetailUiState.Ready(dependent, statusMessage = "note_saved")
                }
                .onFailure { error ->
                    _uiState.value = when (error) {
                        is CaregiverError.NotFound -> DependentDetailUiState.NotFound
                        else -> DependentDetailUiState.Error(canRetry = true)
                    }
                }
        }
    }

    fun onClearNote() {
        viewModelScope.launch {
            caregiverRepository.updateNote(dependentId, "")
                .onSuccess { dependent ->
                    _uiState.value = DependentDetailUiState.Ready(dependent, statusMessage = "note_cleared")
                }
                .onFailure { error ->
                    _uiState.value = when (error) {
                        is CaregiverError.NotFound -> DependentDetailUiState.NotFound
                        else -> DependentDetailUiState.Error(canRetry = true)
                    }
                }
        }
    }

    private companion object {
        const val DEMO_NOTE = "Checar estoque amanhã"
    }
}
