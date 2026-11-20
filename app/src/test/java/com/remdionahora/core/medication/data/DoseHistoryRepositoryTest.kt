package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DoseHistoryRepositoryTest {
    @Test
    fun markAndSkip_appendDoseEvents() = runTest {
        val repository = MedicationRepositoryImpl(
            MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        repository.markDoseTaken("med_omeprazole")
        repository.skipDose("med_losartan")
        val events = repository.listDoseEvents().getOrThrow()
        assertThat(events).hasSize(2)
        assertThat(events.first().medicationId).isEqualTo("med_losartan")
    }
}
