package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ClearDoseEventsRepositoryTest {
    @Test
    fun clearDoseEvents_emptiesHistoryAfterMark() = runTest {
        val api = MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 })
        val repository = MedicationRepositoryImpl(api)
        repository.markDoseTaken("med_losartan").getOrThrow()
        assertThat(repository.listDoseEvents().getOrThrow()).isNotEmpty()
        repository.clearDoseEvents().getOrThrow()
        assertThat(repository.listDoseEvents().getOrThrow()).isEmpty()
    }
}
