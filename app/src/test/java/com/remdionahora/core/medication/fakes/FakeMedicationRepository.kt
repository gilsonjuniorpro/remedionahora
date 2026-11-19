package com.remdionahora.core.medication.fakes

import com.remdionahora.core.medication.domain.MedicationRepository
import com.remdionahora.core.medication.domain.MedicationSummary

class FakeMedicationRepository(
    private var result: Result<List<MedicationSummary>> = Result.success(emptyList()),
    private var markResult: Result<MedicationSummary> = Result.failure(IllegalStateException("unset")),
) : MedicationRepository {
    var listCalls: Int = 0
        private set
    var markCalls: Int = 0
        private set
    var lastMarkedId: String? = null
        private set

    fun setResult(value: Result<List<MedicationSummary>>) {
        result = value
    }

    fun setMarkResult(value: Result<MedicationSummary>) {
        markResult = value
    }

    override suspend fun listMedications(): Result<List<MedicationSummary>> {
        listCalls += 1
        return result
    }

    override suspend fun markDoseTaken(medicationId: String): Result<MedicationSummary> {
        markCalls += 1
        lastMarkedId = medicationId
        return markResult
    }
}
