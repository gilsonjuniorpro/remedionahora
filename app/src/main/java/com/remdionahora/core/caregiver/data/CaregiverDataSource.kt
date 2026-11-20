package com.remdionahora.core.caregiver.data

import com.remdionahora.core.caregiver.data.dto.DependentDto
import com.remdionahora.core.caregiver.data.dto.ListDependentsResponseDto

interface CaregiverDataSource {
    suspend fun listDependents(): ListDependentsResponseDto
    suspend fun getDependent(dependentId: String): DependentDto
    suspend fun confirmRemoteDose(dependentId: String): DependentDto
    suspend fun confirmAllPendingDoses(): ListDependentsResponseDto
    suspend fun updateNote(dependentId: String, note: String): DependentDto
    suspend fun clearAllNotes(): ListDependentsResponseDto
}
