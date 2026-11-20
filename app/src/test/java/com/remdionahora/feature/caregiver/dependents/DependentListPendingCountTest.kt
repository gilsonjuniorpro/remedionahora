package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListPendingCountTest {
    @Test
    fun pendingDependentCount_countsPositivePending() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "Ana", "Avó", 2),
                DependentSummary("2", "Bruno", "Pai", 0),
                DependentSummary("3", "Carla", "Mãe", 1),
            ),
        )
        assertThat(content.pendingDependentCount).isEqualTo(2)
    }
}
