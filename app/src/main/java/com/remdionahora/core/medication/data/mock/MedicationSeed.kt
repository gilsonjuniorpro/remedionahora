package com.remdionahora.core.medication.data.mock

import com.remdionahora.core.medication.data.dto.MedicationDto

object MedicationSeed {
    val medications: List<MedicationDto> = listOf(
        MedicationDto("med_losartan", "Losartana", "50 mg", 12, 5, listOf("08:00", "20:00")),
        MedicationDto("med_metformin", "Metformina", "850 mg", 4, 5, listOf("07:30", "12:30", "19:30")),
        MedicationDto("med_omeprazole", "Omeprazol", "20 mg", 20, 5, listOf("07:00")),
        MedicationDto("med_vitamin_d", "Vitamina D", "7.000 UI", 2, 3, listOf("09:00")),
    )
}
