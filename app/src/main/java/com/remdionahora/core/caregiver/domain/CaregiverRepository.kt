package com.remdionahora.core.caregiver.domain

interface CaregiverRepository {
    suspend fun listDependents(): Result<List<DependentSummary>>

    suspend fun getDependent(dependentId: String): Result<DependentSummary>

    suspend fun confirmRemoteDose(dependentId: String): Result<DependentSummary>

    suspend fun confirmAllPendingDoses(): Result<List<DependentSummary>>

    suspend fun updateNote(dependentId: String, note: String): Result<DependentSummary>

    suspend fun clearAllNotes(): Result<List<DependentSummary>>
}
