package com.remdionahora.core.medication.data.mock

import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.MedicationDataSource
import com.remdionahora.core.medication.data.dto.ListMedicationsResponseDto
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-process medication API for the demo environment.
 */
@Singleton
class MockMedicationApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : MedicationDataSource {
    override suspend fun listMedications(): ListMedicationsResponseDto =
        networkSimulator.run {
            ListMedicationsResponseDto(medications = MedicationSeed.medications)
        }
}
