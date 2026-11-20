package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListNotesFilterTest {
    @Test
    fun notesFilter_showsOnlyDependentsWithNotes() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "Maria", "Mãe", 1, "nota"),
                DependentSummary("2", "João", "Pai", 0),
            ),
            showOnlyWithNotes = true,
        )
        assertThat(content.visibleDependents.map { it.id }).containsExactly("1")
    }
}
