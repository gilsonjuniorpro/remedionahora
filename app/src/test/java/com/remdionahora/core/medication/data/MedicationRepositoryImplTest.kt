package com.remdionahora.core.medication.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import com.remdionahora.core.medication.domain.MedicationError
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MedicationRepositoryImplTest {

    @Test
    fun listMedications_returnsSeededSummaries() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = MedicationRepositoryImpl(MockMedicationApi(simulator))

        val result = repository.listMedications()

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow()).isNotEmpty()
        assertThat(result.getOrThrow().map { it.id }).contains("med_metformin")
    }

    @Test
    fun listMedications_mapsForcedFailureToUnavailable() = runTest {
        val simulator = DemoNetworkSimulator().apply {
            latencyMillis = 0
            forceFailure = true
        }
        val repository = MedicationRepositoryImpl(MockMedicationApi(simulator))

        val result = repository.listMedications()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(MedicationError.Unavailable::class.java)
    }
}
