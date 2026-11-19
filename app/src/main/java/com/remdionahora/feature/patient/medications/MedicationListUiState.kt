package com.remdionahora.feature.patient.medications

import com.remdionahora.core.medication.domain.MedicationSummary

data class MedicationListContent(
    val medications: List<MedicationSummary>,
    val showOnlyLowStock: Boolean = false,
    val searchQuery: String = "",
) {
    val visibleMedications: List<MedicationSummary>
        get() = medications
            .asSequence()
            .filter { !showOnlyLowStock || it.isLowStock }
            .filter {
                searchQuery.isBlank() || it.name.contains(searchQuery.trim(), ignoreCase = true)
            }
            .toList()

    val isFilteredEmpty: Boolean
        get() = medications.isNotEmpty() && visibleMedications.isEmpty()
}

sealed interface MedicationListUiState {
    data object Loading : MedicationListUiState
    data object Empty : MedicationListUiState
    data class Success(val content: MedicationListContent) : MedicationListUiState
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
