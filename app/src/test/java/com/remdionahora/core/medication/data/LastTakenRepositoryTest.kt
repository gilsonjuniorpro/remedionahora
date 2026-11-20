package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.test.runTest
import org.junit.Test

class LastTakenRepositoryTest {
    @Test
    fun markDoseTaken_setsDemoLastTakenLabel() = runTest {
        val repository = MedicationRepositoryImpl(
            MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val updated = repository.markDoseTaken("med_omeprazole").getOrThrow()
        assertThat(updated.lastTakenLabel).isEqualTo(MockMedicationApi.DEMO_LAST_TAKEN_LABEL)
        val listed = repository.listMedications().getOrThrow().first { it.id == "med_omeprazole" }
        assertThat(listed.lastTakenLabel).isEqualTo(MockMedicationApi.DEMO_LAST_TAKEN_LABEL)
    }
}
