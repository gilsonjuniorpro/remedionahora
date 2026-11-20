package com.remdionahora.core.medication.fakes

import com.remdionahora.core.medication.domain.DoseEvent
import com.remdionahora.core.medication.domain.MedicationError
import com.remdionahora.core.medication.domain.MedicationRepository
import com.remdionahora.core.medication.domain.MedicationSummary

class FakeMedicationRepository(
    private var result: Result<List<MedicationSummary>> = Result.success(emptyList()),
    private var markResult: Result<MedicationSummary> = Result.failure(IllegalStateException("unset")),
    private var refillResult: Result<MedicationSummary> = Result.failure(IllegalStateException("unset")),
    private var skipResult: Result<MedicationSummary> = Result.failure(IllegalStateException("unset")),
) : MedicationRepository {
    var listCalls: Int = 0
        private set
    var markCalls: Int = 0
        private set
    var refillCalls: Int = 0
        private set
    var skipCalls: Int = 0
        private set
    var lastMarkedId: String? = null
        private set
    var lastRefilledId: String? = null
        private set

    fun setResult(value: Result<List<MedicationSummary>>) {
        result = value
    }

    fun setMarkResult(value: Result<MedicationSummary>) {
        markResult = value
    }

    fun setRefillResult(value: Result<MedicationSummary>) {
        refillResult = value
    }

    override suspend fun listMedications(): Result<List<MedicationSummary>> {
        listCalls += 1
        return result
    }

    override suspend fun getMedication(medicationId: String): Result<MedicationSummary> =
        result.fold(
            onSuccess = { list ->
                list.firstOrNull { it.id == medicationId }
                    ?.let { Result.success(it) }
                    ?: Result.failure(MedicationError.NotFound())
            },
            onFailure = { Result.failure(it) },
        )

    override suspend fun markDoseTaken(medicationId: String): Result<MedicationSummary> {
        markCalls += 1
        lastMarkedId = medicationId
        return markResult
    }

    override suspend fun refillStock(medicationId: String): Result<MedicationSummary> {
        refillCalls += 1
        lastRefilledId = medicationId
        return refillResult
    }

    fun setSkipResult(value: Result<MedicationSummary>) {
        skipResult = value
    }

    override suspend fun skipDose(medicationId: String): Result<MedicationSummary> {
        skipCalls += 1
        return skipResult
    }

    var clearDoseEventsCalls: Int = 0
        private set
    private var doseEvents: List<DoseEvent> = emptyList()
    private var clearDoseEventsResult: Result<Unit> = Result.success(Unit)

    fun setDoseEvents(value: List<DoseEvent>) {
        doseEvents = value
    }

    fun setClearDoseEventsResult(value: Result<Unit>) {
        clearDoseEventsResult = value
    }

    override suspend fun listDoseEvents(): Result<List<DoseEvent>> = Result.success(doseEvents)

    override suspend fun clearDoseEvents(): Result<Unit> {
        clearDoseEventsCalls += 1
        return clearDoseEventsResult.onSuccess { doseEvents = emptyList() }
    }
}
