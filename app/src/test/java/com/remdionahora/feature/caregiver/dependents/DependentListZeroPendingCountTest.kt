package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListZeroPendingCountTest {
    @Test
    fun zeroPendingCount_countsClearedDependents() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "A", "Mãe", 0),
                DependentSummary("2", "B", "Pai", 2),
                DependentSummary("3", "C", "Avó", 0),
            ),
        )
        assertThat(content.zeroPendingCount).isEqualTo(2)
    }
}
