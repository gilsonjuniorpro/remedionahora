package com.remdionahora.core.caregiver.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CaregiverRepositoryImplTest {
    @Test
    fun listDependents_returnsSeed() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = CaregiverRepositoryImpl(MockCaregiverApi(simulator))
        val result = repository.listDependents().getOrThrow()
        assertThat(result.map { it.id }).contains("dep_maria")
    }
}
