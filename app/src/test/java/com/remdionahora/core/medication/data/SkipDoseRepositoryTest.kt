package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SkipDoseRepositoryTest {
    @Test
    fun skipDose_keepsStockAndSetsSkippedLabel() = runTest {
        val repository = MedicationRepositoryImpl(
            MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val before = repository.listMedications().getOrThrow().first { it.id == "med_omeprazole" }
        val skipped = repository.skipDose("med_omeprazole").getOrThrow()
        assertThat(skipped.remainingDoses).isEqualTo(before.remainingDoses)
        assertThat(skipped.lastTakenLabel).isEqualTo(MockMedicationApi.DEMO_SKIPPED_LABEL)
    }
}
