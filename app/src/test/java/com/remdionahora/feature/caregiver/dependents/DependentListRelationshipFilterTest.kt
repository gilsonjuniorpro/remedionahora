package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListRelationshipFilterTest {
    private val content = DependentListContent(
        dependents = listOf(
            DependentSummary("1", "Maria", "Mãe", 2),
            DependentSummary("2", "João", "Pai", 0),
            DependentSummary("3", "Ana", "Avó", 1),
        ),
    )

    @Test
    fun relationshipFilter_showsOnlyMatchingLabel() {
        val visible = content.copy(relationshipFilter = "Mãe").visibleDependents
        assertThat(visible.map { it.id }).containsExactly("1")
    }
}
