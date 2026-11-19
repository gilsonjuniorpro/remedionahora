package com.remdionahora.core.medication.data

import com.remdionahora.core.medication.data.dto.ListMedicationsResponseDto

/**
 * Transport boundary for medication catalog. Mock today; Retrofit later.
 */
interface MedicationDataSource {
    suspend fun listMedications(): ListMedicationsResponseDto
}
