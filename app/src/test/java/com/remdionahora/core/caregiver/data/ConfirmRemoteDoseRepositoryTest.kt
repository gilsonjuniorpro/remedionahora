package com.remdionahora.core.caregiver.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.caregiver.domain.CaregiverError
import com.remdionahora.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ConfirmRemoteDoseRepositoryTest {

    @Test
    fun confirmRemoteDose_decrementsPendingDoses() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = CaregiverRepositoryImpl(MockCaregiverApi(simulator))
        val before = repository.listDependents().getOrThrow().first { it.id == "dep_maria" }

        val updated = repository.confirmRemoteDose("dep_maria").getOrThrow()

        assertThat(updated.pendingDoses).isEqualTo(before.pendingDoses - 1)
    }

    @Test
    fun confirmRemoteDose_returnsNotFoundForUnknownId() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = CaregiverRepositoryImpl(MockCaregiverApi(simulator))

        val result = repository.confirmRemoteDose("missing")

        assertThat(result.exceptionOrNull()).isInstanceOf(CaregiverError.NotFound::class.java)
    }

    @Test
    fun confirmRemoteDose_returnsNoPendingWhenZero() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = CaregiverRepositoryImpl(MockCaregiverApi(simulator))

        val result = repository.confirmRemoteDose("dep_joao")

        assertThat(result.exceptionOrNull()).isInstanceOf(CaregiverError.NoPendingDoses::class.java)
    }
}
