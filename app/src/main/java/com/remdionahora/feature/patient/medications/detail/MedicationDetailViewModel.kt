package com.remdionahora.feature.patient.medications.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.remdionahora.core.medication.domain.MedicationError
import com.remdionahora.core.medication.domain.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicationDetailViewModel @Inject constructor(
    private val medicationRepository: MedicationRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val medicationId: String = checkNotNull(savedStateHandle["medicationId"])
    private val _uiState = MutableStateFlow<MedicationDetailUiState>(MedicationDetailUiState.Loading)
    val uiState: StateFlow<MedicationDetailUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = MedicationDetailUiState.Loading
            _uiState.value = medicationRepository.getMedication(medicationId).fold(
                onSuccess = { MedicationDetailUiState.Ready(medication = it) },
                onFailure = { error ->
                    when (error) {
                        is MedicationError.NotFound -> MedicationDetailUiState.NotFound
                        else -> MedicationDetailUiState.Error(canRetry = true)
                    }
                },
            )
        }
    }

    fun onDoseTaken() {
        viewModelScope.launch {
            medicationRepository.markDoseTaken(medicationId)
                .onSuccess { medication ->
                    _uiState.value = MedicationDetailUiState.Ready(medication, statusMessage = "dose_taken")
                }
                .onFailure { error ->
                    _uiState.value = when (error) {
                        is MedicationError.NotFound -> MedicationDetailUiState.NotFound
                        else -> MedicationDetailUiState.Error(canRetry = true)
                    }
                }
        }
    }

    fun onRefillStock() {
        viewModelScope.launch {
            medicationRepository.refillStock(medicationId)
                .onSuccess { medication ->
                    _uiState.value = MedicationDetailUiState.Ready(medication, statusMessage = "refilled")
                }
                .onFailure { error ->
                    _uiState.value = when (error) {
                        is MedicationError.NotFound -> MedicationDetailUiState.NotFound
                        else -> MedicationDetailUiState.Error(canRetry = true)
                    }
                }
        }
    }

    fun onSkipDose() {
        viewModelScope.launch {
            medicationRepository.skipDose(medicationId)
                .onSuccess { medication ->
                    _uiState.value = MedicationDetailUiState.Ready(medication, statusMessage = "skipped")
                }
                .onFailure { error ->
                    _uiState.value = when (error) {
                        is MedicationError.NotFound -> MedicationDetailUiState.NotFound
                        else -> MedicationDetailUiState.Error(canRetry = true)
                    }
                }
        }
    }
}
