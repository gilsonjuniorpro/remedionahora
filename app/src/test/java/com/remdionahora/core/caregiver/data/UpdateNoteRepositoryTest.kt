package com.remdionahora.core.caregiver.data

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.test.runTest
import org.junit.Test

class UpdateNoteRepositoryTest {
    @Test
    fun updateNote_persistsOnSubsequentList() = runTest {
        val repository = CaregiverRepositoryImpl(
            MockCaregiverApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
        )
        repository.updateNote("dep_maria", "Checar estoque amanhã").getOrThrow()
        val listed = repository.listDependents().getOrThrow().first { it.id == "dep_maria" }
        assertThat(listed.note).isEqualTo("Checar estoque amanhã")
    }
}
