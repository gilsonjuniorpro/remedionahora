package com.remdionahora.core.medication.data

import com.remdionahora.core.medication.data.mapper.toDomain
import com.remdionahora.core.medication.domain.DoseEvent
import com.remdionahora.core.medication.domain.MedicationError
import com.remdionahora.core.medication.domain.MedicationRepository
import com.remdionahora.core.medication.domain.MedicationSummary
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicationRepositoryImpl @Inject constructor(
    private val dataSource: MedicationDataSource,
) : MedicationRepository {
    override suspend fun listMedications(): Result<List<MedicationSummary>> =
        runCatching {
            dataSource.listMedications().medications.map { it.toDomain() }
        }.mapFailure()

    override suspend fun getMedication(medicationId: String): Result<MedicationSummary> =
        runCatching {
            dataSource.getMedication(medicationId).toDomain()
        }.mapFailure()

    override suspend fun markDoseTaken(medicationId: String): Result<MedicationSummary> =
        runCatching {
            dataSource.markDoseTaken(medicationId).toDomain()
        }.mapFailure()

    override suspend fun refillStock(medicationId: String): Result<MedicationSummary> =
        runCatching {
            dataSource.refillStock(medicationId).toDomain()
        }.mapFailure()

    override suspend fun skipDose(medicationId: String): Result<MedicationSummary> =
        runCatching {
            dataSource.skipDose(medicationId).toDomain()
        }.mapFailure()

    override suspend fun listDoseEvents(): Result<List<DoseEvent>> =
        runCatching {
            dataSource.listDoseEvents().map {
                DoseEvent(it.medicationId, it.medicationName, it.actionLabel)
            }
        }.mapFailure()

    override suspend fun clearDoseEvents(): Result<Unit> =
        runCatching {
            dataSource.clearDoseEvents()
        }.mapFailure()

    private fun <T> Result<T>.mapFailure(): Result<T> =
        recoverCatching { error ->
            throw when (error) {
                is MedicationError -> error
                else -> MedicationError.Unavailable(error.message ?: "Medication catalog unavailable")
            }
        }
}
