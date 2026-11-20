package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListScheduledCountTest {
    @Test
    fun scheduledCount_countsMedicationsWithLabels() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "1 mg", 5, 2, listOf("08:00")),
                MedicationSummary("2", "B", "1 mg", 5, 2, emptyList()),
            ),
        )
        assertThat(content.scheduledCount).isEqualTo(1)
    }
}
