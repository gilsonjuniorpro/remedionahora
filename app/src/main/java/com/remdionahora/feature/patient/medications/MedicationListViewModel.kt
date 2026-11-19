package com.remdionahora.feature.patient.medications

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
class MedicationListViewModel @Inject constructor(
    private val medicationRepository: MedicationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MedicationListUiState>(MedicationListUiState.Loading)
    val uiState: StateFlow<MedicationListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = MedicationListUiState.Loading
            val result = medicationRepository.listMedications()
            _uiState.value = result.fold(
                onSuccess = { medications ->
                    if (medications.isEmpty()) MedicationListUiState.Empty
                    else MedicationListUiState.Success(medications)
                },
                onFailure = { error ->
                    MedicationListUiState.Error(reason = error.toReason(), canRetry = true)
                },
            )
        }
    }

    fun onDoseTaken(medicationId: String) {
        viewModelScope.launch {
            val result = medicationRepository.markDoseTaken(medicationId)
            result.onSuccess {
                refresh()
            }.onFailure { error ->
                _uiState.value = MedicationListUiState.Error(
                    reason = error.toReason(),
                    canRetry = true,
                )
            }
        }
    }
}

private fun Throwable.toReason(): MedicationListErrorReason =
    when (this) {
        is MedicationError.Unavailable -> MedicationListErrorReason.UNAVAILABLE
        is MedicationError.NotFound -> MedicationListErrorReason.NOT_FOUND
        is MedicationError.OutOfStock -> MedicationListErrorReason.OUT_OF_STOCK
        else -> MedicationListErrorReason.UNKNOWN
    }
