package com.remdionahora.core.medication.data.mock

import com.remdionahora.core.medication.data.dto.MedicationDto

object MedicationSeed {
    val medications: List<MedicationDto> = listOf(
        MedicationDto(
            id = "med_losartan",
            name = "Losartana",
            dosageLabel = "50 mg",
            remainingDoses = 12,
            lowStockThreshold = 5,
        ),
        MedicationDto(
            id = "med_metformin",
            name = "Metformina",
            dosageLabel = "850 mg",
            remainingDoses = 4,
            lowStockThreshold = 5,
        ),
        MedicationDto(
            id = "med_omeprazole",
            name = "Omeprazol",
            dosageLabel = "20 mg",
            remainingDoses = 20,
            lowStockThreshold = 5,
        ),
        MedicationDto(
            id = "med_vitamin_d",
            name = "Vitamina D",
            dosageLabel = "7.000 UI",
            remainingDoses = 2,
            lowStockThreshold = 3,
        ),
    )
}
