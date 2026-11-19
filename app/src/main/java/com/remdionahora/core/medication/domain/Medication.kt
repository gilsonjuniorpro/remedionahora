package com.remdionahora.core.medication.domain

/**
 * Patient-facing medication summary for the offline demo catalog.
 */
data class MedicationSummary(
    val id: String,
    val name: String,
    val dosageLabel: String,
    val remainingDoses: Int,
    val lowStockThreshold: Int,
) {
    val isLowStock: Boolean get() = remainingDoses <= lowStockThreshold
}
