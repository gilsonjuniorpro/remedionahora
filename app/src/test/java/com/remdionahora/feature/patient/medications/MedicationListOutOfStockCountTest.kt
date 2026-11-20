package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListOutOfStockCountTest {
    @Test
    fun outOfStockCount_countsZeroRemaining() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "1 mg", 0, 2, listOf("08:00")),
                MedicationSummary("2", "B", "1 mg", 3, 2, listOf("08:00")),
                MedicationSummary("3", "C", "1 mg", 0, 2, emptyList()),
            ),
        )
        assertThat(content.outOfStockCount).isEqualTo(2)
    }
}
