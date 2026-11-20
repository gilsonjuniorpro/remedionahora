package com.remdionahora.core.medication.data.mapper

import com.remdionahora.core.medication.data.dto.MedicationDto
import com.remdionahora.core.medication.domain.MedicationSummary

fun MedicationDto.toDomain(): MedicationSummary =
    MedicationSummary(
        id = id,
        name = name,
        dosageLabel = dosageLabel,
        remainingDoses = remainingDoses,
        lowStockThreshold = lowStockThreshold,
        scheduleLabels = scheduleLabels,
        lastTakenLabel = lastTakenLabel,
    )
