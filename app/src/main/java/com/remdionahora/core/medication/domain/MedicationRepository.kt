package com.remdionahora.core.medication.domain

/**
 * Medication catalog + dose actions used by the patient experience.
 * Independent of Android, Retrofit and JSON serialization.
 */
interface MedicationRepository {
    suspend fun listMedications(): Result<List<MedicationSummary>>

    suspend fun getMedication(medicationId: String): Result<MedicationSummary>

    suspend fun markDoseTaken(medicationId: String): Result<MedicationSummary>

    suspend fun refillStock(medicationId: String): Result<MedicationSummary>

    suspend fun skipDose(medicationId: String): Result<MedicationSummary>

    suspend fun listDoseEvents(): Result<List<DoseEvent>>

    suspend fun clearDoseEvents(): Result<Unit>
}
