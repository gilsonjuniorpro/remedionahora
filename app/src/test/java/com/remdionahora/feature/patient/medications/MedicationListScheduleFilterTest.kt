package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListScheduleFilterTest {
    @Test
    fun scheduleFilter_hidesMedicationsWithoutLabels() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "Com horário", "10 mg", 5, 2, listOf("08:00")),
                MedicationSummary("2", "Sem horário", "5 mg", 5, 2, emptyList()),
            ),
            showOnlyWithSchedule = true,
        )
        assertThat(content.visibleMedications.map { it.id }).containsExactly("1")
    }
}
