package com.remdionahora.feature.patient.medications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.remdionahora.core.medication.domain.MedicationError
import com.remdionahora.core.medication.domain.MedicationRepository
import com.remdionahora.core.medication.domain.DoseEvent
import com.remdionahora.core.medication.domain.MedicationSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicationListViewModel @Inject constructor(
    private val medicationRepository: MedicationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MedicationListUiState>(MedicationListUiState.Loading)
    val uiState: StateFlow<MedicationListUiState> = _uiState.asStateFlow()

    private var showOnlyLowStock: Boolean = false
    private var showOnlyOutOfStock: Boolean = false
    private var showOnlyWithSchedule: Boolean = false
    private var searchQuery: String = ""
    private var sortOrder: MedicationSortOrder = MedicationSortOrder.NAME
    private var cached: List<MedicationSummary> = emptyList()
    private var cachedEvents: List<DoseEvent> = emptyList()

    init {
        refresh()
    }

    fun refresh(statusMessage: String? = null) {
        viewModelScope.launch {
            _uiState.value = MedicationListUiState.Loading
            val result = medicationRepository.listMedications()
            val events = medicationRepository.listDoseEvents().getOrDefault(emptyList())
            cachedEvents = events
            _uiState.value = result.fold(
                onSuccess = { medications ->
                    cached = medications
                    if (medications.isEmpty()) MedicationListUiState.Empty
                    else MedicationListUiState.Success(currentContent(medications, statusMessage))
                },
                onFailure = { error ->
                    MedicationListUiState.Error(reason = error.toReason(), canRetry = true)
                },
            )
        }
    }

    fun onToggleLowStockFilter() {
        showOnlyLowStock = !showOnlyLowStock
        if (showOnlyLowStock) showOnlyOutOfStock = false
        publishCachedSuccess()
    }

    fun onToggleOutOfStockFilter() {
        showOnlyOutOfStock = !showOnlyOutOfStock
        if (showOnlyOutOfStock) showOnlyLowStock = false
        publishCachedSuccess()
    }

    fun onToggleScheduleFilter() {
        showOnlyWithSchedule = !showOnlyWithSchedule
        publishCachedSuccess()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        publishCachedSuccess()
    }

    fun onCycleSortOrder() {
        sortOrder = when (sortOrder) {
            MedicationSortOrder.NAME -> MedicationSortOrder.REMAINING_ASC
            MedicationSortOrder.REMAINING_ASC -> MedicationSortOrder.REMAINING_DESC
            MedicationSortOrder.REMAINING_DESC -> MedicationSortOrder.NAME
        }
        publishCachedSuccess()
    }

    fun onDoseTaken(medicationId: String) {
        viewModelScope.launch {
            val result = medicationRepository.markDoseTaken(medicationId)
            result.onSuccess { refresh(statusMessage = STATUS_DOSE_TAKEN) }
                .onFailure { error ->
                    _uiState.value = MedicationListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onRefillStock(medicationId: String) {
        viewModelScope.launch {
            medicationRepository.refillStock(medicationId)
                .onSuccess { refresh(statusMessage = STATUS_REFILLED) }
                .onFailure { error ->
                    _uiState.value = MedicationListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onSkipDose(medicationId: String) {
        viewModelScope.launch {
            medicationRepository.skipDose(medicationId)
                .onSuccess { refresh(statusMessage = STATUS_SKIPPED) }
                .onFailure { error ->
                    _uiState.value = MedicationListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onClearDoseHistory() {
        viewModelScope.launch {
            medicationRepository.clearDoseEvents()
                .onSuccess { refresh(statusMessage = STATUS_HISTORY_CLEARED) }
                .onFailure { error ->
                    _uiState.value = MedicationListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    private fun publishCachedSuccess() {
        val current = _uiState.value
        if (current is MedicationListUiState.Success) {
            _uiState.value = MedicationListUiState.Success(
                current.content.copy(
                    showOnlyLowStock = showOnlyLowStock,
                    showOnlyOutOfStock = showOnlyOutOfStock,
                    showOnlyWithSchedule = showOnlyWithSchedule,
                    searchQuery = searchQuery,
                    sortOrder = sortOrder,
                    doseEvents = cachedEvents,
                ),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = MedicationListUiState.Success(currentContent(cached))
        }
    }

    private fun currentContent(
        medications: List<MedicationSummary>,
        statusMessage: String? = null,
    ): MedicationListContent =
        MedicationListContent(
            medications = medications,
            showOnlyLowStock = showOnlyLowStock,
            showOnlyOutOfStock = showOnlyOutOfStock,
            showOnlyWithSchedule = showOnlyWithSchedule,
            searchQuery = searchQuery,
            sortOrder = sortOrder,
            doseEvents = cachedEvents,
            statusMessage = statusMessage,
        )

    private companion object {
        const val STATUS_DOSE_TAKEN = "dose_taken"
        const val STATUS_REFILLED = "refilled"
        const val STATUS_SKIPPED = "skipped"
        const val STATUS_HISTORY_CLEARED = "history_cleared"
    }
}

private fun Throwable.toReason(): MedicationListErrorReason =
    when (this) {
        is MedicationError.Unavailable -> MedicationListErrorReason.UNAVAILABLE
        is MedicationError.NotFound -> MedicationListErrorReason.NOT_FOUND
        is MedicationError.OutOfStock -> MedicationListErrorReason.OUT_OF_STOCK
        else -> MedicationListErrorReason.UNKNOWN
    }
