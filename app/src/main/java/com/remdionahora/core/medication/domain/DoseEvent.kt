package com.remdionahora.core.medication.domain

data class DoseEvent(
    val medicationId: String,
    val medicationName: String,
    val actionLabel: String,
)
