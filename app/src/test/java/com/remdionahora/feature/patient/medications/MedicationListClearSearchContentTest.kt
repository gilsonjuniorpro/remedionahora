package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListClearSearchContentTest {
    @Test
    fun blankingSearchQuery_restoresVisibleMedications() {
        val meds = listOf(
            MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00")),
            MedicationSummary("2", "Metformina", "500 mg", 8, 5, listOf("08:00")),
        )
        val filtered = MedicationListContent(medications = meds, searchQuery = "xyz")
        assertThat(filtered.isFilteredEmpty).isTrue()
        val cleared = filtered.copy(searchQuery = "")
        assertThat(cleared.visibleMedications).hasSize(2)
    }
}
