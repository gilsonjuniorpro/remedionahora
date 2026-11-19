package com.remdionahora.core.demo.data

import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.domain.DemoProfile
import com.remdionahora.core.demo.domain.DemoSessionRepository
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoSessionRepositoryImpl @Inject constructor(
    private val dataSource: DemoSessionPreferencesDataSource,
    private val medicationApi: MockMedicationApi,
    private val caregiverApi: MockCaregiverApi,
) : DemoSessionRepository {
    override val activeProfile: Flow<DemoProfile?> =
        dataSource.activeProfileKey.map(DemoProfile::fromStorageKey)

    override suspend fun selectProfile(profile: DemoProfile) {
        dataSource.setActiveProfileKey(profile.storageKey)
    }

    override suspend fun clearProfile() {
        dataSource.clearActiveProfileKey()
    }

    override suspend fun resetDemo() {
        medicationApi.resetStock()
        caregiverApi.resetPendingDoses()
        dataSource.clearActiveProfileKey()
    }
}
