package com.remdionahora.core.medication.data.dto

data class ListMedicationsResponseDto(
    val medications: List<MedicationDto>,
)

data class MedicationDto(
    val id: String,
    val name: String,
    val dosageLabel: String,
    val remainingDoses: Int,
    val lowStockThreshold: Int,
    val scheduleLabels: List<String>,
    val lastTakenLabel: String? = null,
)

data class DoseEventDto(
    val medicationId: String,
    val medicationName: String,
    val actionLabel: String,
)
