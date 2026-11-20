package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListPendingSummaryTest {
    @Test
    fun totalPendingDoses_sumsAllDependents() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "A", "Mãe", 2),
                DependentSummary("2", "B", "Pai", 0),
                DependentSummary("3", "C", "Avó", 1),
            ),
        )
        assertThat(content.totalPendingDoses).isEqualTo(3)
    }
}
