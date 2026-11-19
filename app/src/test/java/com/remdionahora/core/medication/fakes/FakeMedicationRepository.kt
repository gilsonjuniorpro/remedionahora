package com.remdionahora.core.medication.fakes

import com.remdionahora.core.medication.domain.MedicationRepository
import com.remdionahora.core.medication.domain.MedicationSummary

class FakeMedicationRepository(
    private var result: Result<List<MedicationSummary>> = Result.success(emptyList()),
) : MedicationRepository {
    var listCalls: Int = 0
        private set

    fun setResult(value: Result<List<MedicationSummary>>) {
        result = value
    }

    override suspend fun listMedications(): Result<List<MedicationSummary>> {
        listCalls += 1
        return result
    }
}
