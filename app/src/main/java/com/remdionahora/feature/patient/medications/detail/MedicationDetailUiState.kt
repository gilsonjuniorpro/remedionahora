package com.remdionahora.feature.patient.medications.detail

import com.remdionahora.core.medication.domain.MedicationSummary

sealed interface MedicationDetailUiState {
    data object Loading : MedicationDetailUiState
    data object NotFound : MedicationDetailUiState
    data class Ready(val medication: MedicationSummary, val statusMessage: String? = null) : MedicationDetailUiState
    data class Error(val canRetry: Boolean) : MedicationDetailUiState
}
