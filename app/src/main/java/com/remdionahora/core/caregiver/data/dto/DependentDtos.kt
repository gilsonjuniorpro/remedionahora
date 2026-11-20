package com.remdionahora.core.caregiver.data.dto

data class ListDependentsResponseDto(val dependents: List<DependentDto>)

data class DependentDto(
    val id: String,
    val displayName: String,
    val relationshipLabel: String,
    val pendingDoses: Int,
    val note: String = "",
)
