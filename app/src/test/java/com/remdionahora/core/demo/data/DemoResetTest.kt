package com.remdionahora.core.demo.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.CaregiverRepositoryImpl
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.demo.domain.DemoProfile
import com.remdionahora.core.medication.data.MedicationRepositoryImpl
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DemoResetTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun resetDemo_clearsProfileAndRestoresStock() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { temporaryFolder.newFile("demo_${System.nanoTime()}.preferences_pb") },
        )
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val api = MockMedicationApi(simulator)
        val caregiverApi = MockCaregiverApi(simulator)
        val session = DemoSessionRepositoryImpl(
            DemoSessionPreferencesDataSource(dataStore),
            api,
            caregiverApi,
        )
        val meds = MedicationRepositoryImpl(api)

        session.selectProfile(DemoProfile.PATIENT)
        meds.markDoseTaken("med_omeprazole")
        val afterMark = meds.listMedications().getOrThrow().first { it.id == "med_omeprazole" }.remainingDoses

        session.resetDemo()

        assertThat(session.activeProfile.first()).isNull()
        val restored = meds.listMedications().getOrThrow().first { it.id == "med_omeprazole" }.remainingDoses
        assertThat(restored).isGreaterThan(afterMark)
    }

    @Test
    fun resetDemo_restoresCaregiverPendingDoses() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { temporaryFolder.newFile("demo_pending_${System.nanoTime()}.preferences_pb") },
        )
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val medicationApi = MockMedicationApi(simulator)
        val caregiverApi = MockCaregiverApi(simulator)
        val session = DemoSessionRepositoryImpl(
            DemoSessionPreferencesDataSource(dataStore),
            medicationApi,
            caregiverApi,
        )
        val caregivers = CaregiverRepositoryImpl(caregiverApi)
        val before = caregivers.listDependents().getOrThrow().first { it.id == "dep_maria" }.pendingDoses
        caregivers.confirmRemoteDose("dep_maria")
        val afterConfirm = caregivers.listDependents().getOrThrow().first { it.id == "dep_maria" }.pendingDoses

        session.resetDemo()

        val restored = caregivers.listDependents().getOrThrow().first { it.id == "dep_maria" }.pendingDoses
        assertThat(afterConfirm).isEqualTo(before - 1)
        assertThat(restored).isEqualTo(before)
    }
}
