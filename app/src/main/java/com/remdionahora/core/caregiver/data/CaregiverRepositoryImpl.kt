package com.remdionahora.core.caregiver.data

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
            dataSource.listDependents().dependents.map {
                DependentSummary(it.id, it.displayName, it.relationshipLabel, it.pendingDoses)
            }
        }.recoverCatching { error ->
            throw CaregiverError.Unavailable(error.message ?: "Caregiver catalog unavailable")
        }
}
