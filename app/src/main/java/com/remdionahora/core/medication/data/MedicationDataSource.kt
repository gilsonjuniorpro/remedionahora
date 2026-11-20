package com.remdionahora.core.medication.data

import com.remdionahora.core.medication.data.dto.DoseEventDto
import com.remdionahora.core.medication.data.dto.ListMedicationsResponseDto
import com.remdionahora.core.medication.data.dto.MedicationDto

interface MedicationDataSource {
    suspend fun listMedications(): ListMedicationsResponseDto
    suspend fun getMedication(medicationId: String): MedicationDto
    suspend fun markDoseTaken(medicationId: String): MedicationDto
    suspend fun refillStock(medicationId: String): MedicationDto
    suspend fun skipDose(medicationId: String): MedicationDto
    suspend fun listDoseEvents(): List<DoseEventDto>
    suspend fun clearDoseEvents()
}
