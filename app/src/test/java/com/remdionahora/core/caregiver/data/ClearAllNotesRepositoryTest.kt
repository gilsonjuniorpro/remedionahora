package com.remdionahora.core.caregiver.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ClearAllNotesRepositoryTest {
    @Test
    fun clearAllNotes_emptiesNotesAfterUpdate() = runTest {
        val api = MockCaregiverApi(DemoNetworkSimulator().apply { latencyMillis = 0 })
        val repository = CaregiverRepositoryImpl(api)
        repository.updateNote("dep_maria", "nota").getOrThrow()
        assertThat(repository.getDependent("dep_maria").getOrThrow().note).isEqualTo("nota")
        repository.clearAllNotes().getOrThrow()
        assertThat(repository.getDependent("dep_maria").getOrThrow().note).isEmpty()
    }
}
