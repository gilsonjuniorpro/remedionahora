package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListOutOfStockFilterTest {
    private val content = MedicationListContent(
        medications = listOf(
            MedicationSummary("1", "Losartana", "50 mg", 0, 5, listOf("08:00")),
            MedicationSummary("2", "Metformina", "500 mg", 12, 5, listOf("12:00")),
        ),
    )

    @Test
    fun outOfStockFilter_showsOnlyZeroRemaining() {
        val visible = content.copy(showOnlyOutOfStock = true).visibleMedications
        assertThat(visible.map { it.id }).containsExactly("1")
    }
}
