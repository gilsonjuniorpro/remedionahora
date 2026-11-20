package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.DoseEvent
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListDoseHistorySearchTest {
    @Test
    fun visibleDoseEvents_filtersBySearchQuery() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "Losartana", "50 mg", 5, 2, listOf("08:00")),
            ),
            doseEvents = listOf(
                DoseEvent("1", "Losartana", "Agora (demo)"),
                DoseEvent("2", "Metformina", "Agora (demo)"),
            ),
            searchQuery = "losar",
        )
        assertThat(content.visibleDoseEvents.map { it.medicationName }).containsExactly("Losartana")
    }
}
