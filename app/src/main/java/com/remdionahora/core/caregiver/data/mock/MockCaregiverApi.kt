package com.remdionahora.core.caregiver.data.mock

import com.remdionahora.core.caregiver.data.CaregiverDataSource
import com.remdionahora.core.caregiver.data.dto.ListDependentsResponseDto
import com.remdionahora.core.demo.DemoNetworkSimulator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockCaregiverApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : CaregiverDataSource {
    override suspend fun listDependents(): ListDependentsResponseDto =
        networkSimulator.run {
            ListDependentsResponseDto(dependents = CaregiverSeed.dependents)
        }
}
