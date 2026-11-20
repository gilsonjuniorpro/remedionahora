package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListNotesCountTest {
    @Test
    fun notesCount_countsNonBlankNotes() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "A", "Mãe", 1, "x"),
                DependentSummary("2", "B", "Pai", 0),
                DependentSummary("3", "C", "Avó", 1, "y"),
            ),
        )
        assertThat(content.notesCount).isEqualTo(2)
    }
}
