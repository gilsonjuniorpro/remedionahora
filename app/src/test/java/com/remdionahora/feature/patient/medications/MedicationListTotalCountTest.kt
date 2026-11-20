package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListTotalCountTest {
    @Test
    fun totalMedicationCount_matchesCatalogSize() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "10 mg", 10, 5, listOf("08:00")),
                MedicationSummary("2", "B", "10 mg", 2, 5, emptyList()),
                MedicationSummary("3", "C", "10 mg", 0, 5, listOf("08:00")),
            ),
        )
        assertThat(content.totalMedicationCount).isEqualTo(3)
    }
}
