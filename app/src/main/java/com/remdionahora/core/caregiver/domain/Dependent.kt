package com.remdionahora.core.caregiver.domain

data class DependentSummary(
    val id: String,
    val displayName: String,
    val relationshipLabel: String,
    val pendingDoses: Int,
    val note: String = "",
)
