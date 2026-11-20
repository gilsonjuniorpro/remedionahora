package com.remdionahora.core.caregiver.data

import com.remdionahora.core.caregiver.data.dto.DependentDto
import com.remdionahora.core.caregiver.domain.CaregiverError
import com.remdionahora.core.caregiver.domain.CaregiverRepository
import com.remdionahora.core.caregiver.domain.DependentSummary
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CaregiverRepositoryImpl @Inject constructor(
    private val dataSource: CaregiverDataSource,
) : CaregiverRepository {
    override suspend fun listDependents(): Result<List<DependentSummary>> =
        runCatching {
            dataSource.listDependents().dependents.map { it.toDomain() }
        }.mapFailure()

    override suspend fun getDependent(dependentId: String): Result<DependentSummary> =
        runCatching {
            dataSource.getDependent(dependentId).toDomain()
        }.mapFailure()

    override suspend fun confirmRemoteDose(dependentId: String): Result<DependentSummary> =
        runCatching {
            dataSource.confirmRemoteDose(dependentId).toDomain()
        }.mapFailure()

    override suspend fun confirmAllPendingDoses(): Result<List<DependentSummary>> =
        runCatching {
            dataSource.confirmAllPendingDoses().dependents.map { it.toDomain() }
        }.mapFailure()

    override suspend fun updateNote(dependentId: String, note: String): Result<DependentSummary> =
        runCatching {
            dataSource.updateNote(dependentId, note).toDomain()
        }.mapFailure()

    override suspend fun clearAllNotes(): Result<List<DependentSummary>> =
        runCatching {
            dataSource.clearAllNotes().dependents.map { it.toDomain() }
        }.mapFailure()

    private fun DependentDto.toDomain(): DependentSummary =
        DependentSummary(id, displayName, relationshipLabel, pendingDoses, note)

    private fun <T> Result<T>.mapFailure(): Result<T> =
        recoverCatching { error ->
            throw when (error) {
                is CaregiverError -> error
                else -> CaregiverError.Unavailable(error.message ?: "Caregiver catalog unavailable")
            }
        }
}
