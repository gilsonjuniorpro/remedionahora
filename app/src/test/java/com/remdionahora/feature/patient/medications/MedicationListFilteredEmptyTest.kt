package com.remdionahora.feature.patient.medications

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Test

class MedicationListFilteredEmptyTest {

    @Test
    fun isFilteredEmpty_trueWhenLowStockFilterHidesAllRows() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "10 mg", 10, 5, listOf("08:00")),
                MedicationSummary("2", "B", "10 mg", 8, 5, listOf("08:00")),
            ),
            showOnlyLowStock = true,
        )

        assertThat(content.visibleMedications).isEmpty()
        assertThat(content.isFilteredEmpty).isTrue()
    }

    @Test
    fun isFilteredEmpty_falseWhenCatalogTrulyEmpty() {
        val content = MedicationListContent(
            medications = emptyList(),
            showOnlyLowStock = true,
        )

        assertThat(content.isFilteredEmpty).isFalse()
    }

    @Test
    fun isFilteredEmpty_falseWhenFilterOff() {
        val content = MedicationListContent(
            medications = listOf(
                MedicationSummary("1", "A", "10 mg", 10, 5, listOf("08:00")),
            ),
            showOnlyLowStock = false,
        )

        assertThat(content.isFilteredEmpty).isFalse()
    }
}
