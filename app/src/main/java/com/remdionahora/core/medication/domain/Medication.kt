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
    val scheduleLabels: List<String>,
    val lastTakenLabel: String? = null,
) {
    val isLowStock: Boolean get() = remainingDoses <= lowStockThreshold
    val isOutOfStock: Boolean get() = remainingDoses <= 0
    val nextDoseLabel: String? get() = scheduleLabels.firstOrNull()
}
