package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.DoseEvent
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListDoseHistoryCountTest {
    @Test
    fun doseHistoryCount_matchesEventListSize() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "10 mg", 10, 5, listOf("08:00")),
            ),
            doseEvents = listOf(
                DoseEvent("1", "A", "taken"),
                DoseEvent("1", "A", "skipped"),
            ),
        )
        assertThat(content.doseHistoryCount).isEqualTo(2)
    }
}
