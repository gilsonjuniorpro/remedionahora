package com.remdionahora.core.caregiver.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ConfirmAllPendingRepositoryTest {
    @Test
    fun confirmAllPendingDoses_clearsEveryPendingCount() = runTest {
        val repository = CaregiverRepositoryImpl(
            MockCaregiverApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        val updated = repository.confirmAllPendingDoses().getOrThrow()
        assertThat(updated.all { it.pendingDoses == 0 }).isTrue()
    }
}
