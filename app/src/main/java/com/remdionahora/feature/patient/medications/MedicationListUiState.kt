package com.remdionahora.feature.patient.medications

import com.remdionahora.core.medication.domain.MedicationSummary

sealed interface MedicationListUiState {
    data object Loading : MedicationListUiState
    data object Empty : MedicationListUiState
    data class Success(val medications: List<MedicationSummary>) : MedicationListUiState
    data class Error(
        val reason: MedicationListErrorReason,
        val canRetry: Boolean,
    ) : MedicationListUiState
}

enum class MedicationListErrorReason {
    UNAVAILABLE,
    NOT_FOUND,
    OUT_OF_STOCK,
    UNKNOWN,
}
