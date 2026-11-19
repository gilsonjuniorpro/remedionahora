package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import com.remdionahora.core.medication.domain.MedicationError
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MarkDoseTakenRepositoryTest {

    @Test
    fun markDoseTaken_decrementsRemainingDoses() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = MedicationRepositoryImpl(MockMedicationApi(simulator))
        val before = repository.listMedications().getOrThrow().first { it.id == "med_omeprazole" }

        val updated = repository.markDoseTaken("med_omeprazole").getOrThrow()

        assertThat(updated.remainingDoses).isEqualTo(before.remainingDoses - 1)
    }

    @Test
    fun markDoseTaken_returnsNotFoundForUnknownId() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = MedicationRepositoryImpl(MockMedicationApi(simulator))

        val result = repository.markDoseTaken("missing")

        assertThat(result.exceptionOrNull()).isInstanceOf(MedicationError.NotFound::class.java)
    }
}
