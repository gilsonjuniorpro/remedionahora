package com.remdionahora.core.demo.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.demo.domain.DemoProfile
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DemoSessionRepositoryImplTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun selectProfile_persistsAndExposesActiveProfile() = runTest {
        val repository = createRepository()

        assertThat(repository.activeProfile.first()).isNull()

        repository.selectProfile(DemoProfile.CAREGIVER)

        assertThat(repository.activeProfile.first()).isEqualTo(DemoProfile.CAREGIVER)
    }

    @Test
    fun clearProfile_removesPersistedSelection() = runTest {
        val repository = createRepository()
        repository.selectProfile(DemoProfile.PATIENT)

        repository.clearProfile()

        assertThat(repository.activeProfile.first()).isNull()
    }

    @Test
    fun selectProfile_replacesPreviousSelection() = runTest {
        val repository = createRepository()
        repository.selectProfile(DemoProfile.PATIENT)
        repository.selectProfile(DemoProfile.CAREGIVER)

        assertThat(repository.activeProfile.first()).isEqualTo(DemoProfile.CAREGIVER)
    }

    private fun TestScope.createRepository(): DemoSessionRepositoryImpl {
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = {
                temporaryFolder.newFile("demo_session_${System.nanoTime()}.preferences_pb")
            },
        )
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        return DemoSessionRepositoryImpl(
            dataSource = DemoSessionPreferencesDataSource(dataStore),
            medicationApi = MockMedicationApi(simulator),
            caregiverApi = MockCaregiverApi(simulator),
        )
    }
}
