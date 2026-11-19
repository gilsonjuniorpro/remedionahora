package com.remdionahora.core.medication.domain

/**
 * Read-side medication catalog used by the patient experience.
 * Independent of Android, Retrofit and JSON serialization.
 */
interface MedicationRepository {
    suspend fun listMedications(): Result<List<MedicationSummary>>
}
