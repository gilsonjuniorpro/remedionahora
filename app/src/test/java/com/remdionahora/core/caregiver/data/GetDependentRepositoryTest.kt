package com.remdionahora.core.caregiver.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.caregiver.domain.CaregiverError
import com.remdionahora.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetDependentRepositoryTest {
    @Test
    fun getDependent_returnsSummaryForKnownId() = runTest {
        val repository = CaregiverRepositoryImpl(
            MockCaregiverApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val dependent = repository.getDependent("dep_maria").getOrThrow()
        assertThat(dependent.displayName).isNotEmpty()
    }

    @Test
    fun getDependent_failsNotFoundForUnknownId() = runTest {
        val repository = CaregiverRepositoryImpl(
            MockCaregiverApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val result = repository.getDependent("missing-id")
        assertThat(result.exceptionOrNull()).isInstanceOf(CaregiverError.NotFound::class.java)
    }
}
