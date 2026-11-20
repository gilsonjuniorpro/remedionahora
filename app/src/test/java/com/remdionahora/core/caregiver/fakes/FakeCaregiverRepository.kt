package com.remdionahora.core.caregiver.fakes

import com.remdionahora.core.caregiver.domain.CaregiverRepository
import com.remdionahora.core.caregiver.domain.DependentSummary

class FakeCaregiverRepository(
    private var result: Result<List<DependentSummary>> = Result.success(emptyList()),
    private var confirmResult: Result<DependentSummary> = Result.failure(IllegalStateException("unset")),
    private var confirmAllResult: Result<List<DependentSummary>> = Result.failure(IllegalStateException("unset")),
) : CaregiverRepository {
    var listCalls: Int = 0
        private set
    var confirmCalls: Int = 0
        private set
    var confirmAllCalls: Int = 0
        private set
    var lastConfirmedId: String? = null
        private set

    fun setResult(value: Result<List<DependentSummary>>) {
        result = value
    }

    fun setConfirmResult(value: Result<DependentSummary>) {
        confirmResult = value
    }

    override suspend fun listDependents(): Result<List<DependentSummary>> {
        listCalls += 1
        return result
    }

    override suspend fun getDependent(dependentId: String): Result<DependentSummary> =
        result.fold(
            onSuccess = { list ->
                list.firstOrNull { it.id == dependentId }
                    ?.let { Result.success(it) }
                    ?: Result.failure(com.remdionahora.core.caregiver.domain.CaregiverError.NotFound())
            },
            onFailure = { Result.failure(it) },
        )

    override suspend fun confirmRemoteDose(dependentId: String): Result<DependentSummary> {
        confirmCalls += 1
        lastConfirmedId = dependentId
        return confirmResult
    }

    fun setConfirmAllResult(value: Result<List<DependentSummary>>) {
        confirmAllResult = value
    }

    override suspend fun confirmAllPendingDoses(): Result<List<DependentSummary>> {
        confirmAllCalls += 1
        return confirmAllResult
    }

    override suspend fun updateNote(dependentId: String, note: String): Result<DependentSummary> =
        Result.success(
            DependentSummary(dependentId, "n/a", "n/a", 0, note),
        )

    override suspend fun clearAllNotes(): Result<List<DependentSummary>> {
        result = result.map { list -> list.map { it.copy(note = "") } }
        return result
    }
}
