package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import com.remdionahora.core.medication.domain.MedicationError
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RefillStockRepositoryTest {
    @Test
    fun refillStock_restoresSeedRemainingDoses() = runTest {
        val api = MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 })
        val repository = MedicationRepositoryImpl(api)
        repository.markDoseTaken("med_omeprazole")
        val afterMark = repository.listMedications().getOrThrow().first { it.id == "med_omeprazole" }

        val refilled = repository.refillStock("med_omeprazole").getOrThrow()

        assertThat(refilled.remainingDoses).isGreaterThan(afterMark.remainingDoses)
        assertThat(refilled.remainingDoses).isEqualTo(20)
    }

    @Test
    fun refillStock_returnsNotFoundForUnknownId() = runTest {
        val repository = MedicationRepositoryImpl(
            MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val result = repository.refillStock("missing")
        assertThat(result.exceptionOrNull()).isInstanceOf(MedicationError.NotFound::class.java)
    }
}
