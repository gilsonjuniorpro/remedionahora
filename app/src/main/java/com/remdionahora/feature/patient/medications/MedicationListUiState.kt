package com.remdionahora.feature.patient.medications

import com.remdionahora.core.medication.domain.DoseEvent
import com.remdionahora.core.medication.domain.MedicationSummary

enum class MedicationSortOrder {
    NAME,
    REMAINING_ASC,
    REMAINING_DESC,
}

data class MedicationListContent(
    val medications: List<MedicationSummary>,
    val showOnlyLowStock: Boolean = false,
    val showOnlyOutOfStock: Boolean = false,
    val showOnlyWithSchedule: Boolean = false,
    val searchQuery: String = "",
    val sortOrder: MedicationSortOrder = MedicationSortOrder.NAME,
    val doseEvents: List<DoseEvent> = emptyList(),
    val statusMessage: String? = null,
) {
    val visibleMedications: List<MedicationSummary>
        get() {
            val filtered = medications
                .asSequence()
                .filter { !showOnlyLowStock || it.isLowStock }
                .filter { !showOnlyOutOfStock || it.isOutOfStock }
                .filter { !showOnlyWithSchedule || it.scheduleLabels.isNotEmpty() }
                .filter {
                    searchQuery.isBlank() || it.name.contains(searchQuery.trim(), ignoreCase = true)
                }
            return when (sortOrder) {
                MedicationSortOrder.NAME -> filtered.sortedBy { it.name.lowercase() }.toList()
                MedicationSortOrder.REMAINING_ASC -> filtered.sortedBy { it.remainingDoses }.toList()
                MedicationSortOrder.REMAINING_DESC -> filtered.sortedByDescending { it.remainingDoses }.toList()
            }
        }


    val visibleDoseEvents: List<DoseEvent>
        get() = doseEvents.filter {
            searchQuery.isBlank() ||
                it.medicationName.contains(searchQuery.trim(), ignoreCase = true)
        }

    val isFilteredEmpty: Boolean
        get() = medications.isNotEmpty() && visibleMedications.isEmpty()

    val lowStockCount: Int
        get() = medications.count { it.isLowStock }

    val scheduledCount: Int
        get() = medications.count { it.scheduleLabels.isNotEmpty() }

    val outOfStockCount: Int
        get() = medications.count { it.isOutOfStock }

    val totalRemainingDoses: Int
        get() = medications.sumOf { it.remainingDoses }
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
