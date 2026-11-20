package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import com.remdionahora.core.medication.domain.MedicationError
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetMedicationRepositoryTest {
    @Test
    fun getMedication_returnsSummaryForKnownId() = runTest {
        val repository = MedicationRepositoryImpl(
            MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val medication = repository.getMedication("med_losartan").getOrThrow()
        assertThat(medication.name).isEqualTo("Losartana")
    }

    @Test
    fun getMedication_failsNotFoundForUnknownId() = runTest {
        val repository = MedicationRepositoryImpl(
            MockMedicationApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val result = repository.getMedication("missing-id")
        assertThat(result.exceptionOrNull()).isInstanceOf(MedicationError.NotFound::class.java)
    }
}
