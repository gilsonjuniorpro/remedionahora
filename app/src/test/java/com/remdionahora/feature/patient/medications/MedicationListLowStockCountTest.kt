package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListLowStockCountTest {
    @Test
    fun lowStockCount_countsBelowThreshold() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "10 mg", 10, 5, listOf("08:00")),
                MedicationSummary("2", "B", "10 mg", 2, 5, listOf("08:00")),
                MedicationSummary("3", "C", "10 mg", 5, 5, listOf("08:00")),
            ),
        )
        assertThat(content.lowStockCount).isEqualTo(2)
    }
}
