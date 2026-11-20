package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListTotalCountTest {
    @Test
    fun totalDependentCount_matchesCatalogSize() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "Ana", "Avó", 1),
                DependentSummary("2", "Bruno", "Pai", 0),
            ),
        )
        assertThat(content.totalDependentCount).isEqualTo(2)
    }
}
