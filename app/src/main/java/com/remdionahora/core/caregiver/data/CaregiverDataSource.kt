package com.remdionahora.core.caregiver.data

import com.remdionahora.core.caregiver.data.dto.ListDependentsResponseDto

interface CaregiverDataSource {
    suspend fun listDependents(): ListDependentsResponseDto
}
