package com.remdionahora.core.medication.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MedicationSummaryTest {

    @Test
    fun isLowStock_whenRemainingAtOrBelowThreshold() {
        val medication = MedicationSummary(
            id = "med_1",
            name = "Losartana",
            dosageLabel = "50 mg",
            remainingDoses = 5,
            lowStockThreshold = 5,
            scheduleLabels = listOf("08:00"),
        )
        assertThat(medication.isLowStock).isTrue()
    }

    @Test
    fun isLowStock_falseWhenAboveThreshold() {
        val medication = MedicationSummary(
            id = "med_1",
            name = "Losartana",
            dosageLabel = "50 mg",
            remainingDoses = 6,
            lowStockThreshold = 5,
            scheduleLabels = listOf("08:00"),
        )
        assertThat(medication.isLowStock).isFalse()
    }



    @Test
    fun nextDoseLabel_returnsFirstScheduleEntry() {
        val medication = MedicationSummary(
            id = "med_1",
            name = "Losartana",
            dosageLabel = "50 mg",
            remainingDoses = 6,
            lowStockThreshold = 5,
            scheduleLabels = listOf("08:00", "20:00"),
        )
        assertThat(medication.nextDoseLabel).isEqualTo("08:00")
    }

    @Test
    fun nextDoseLabel_nullWhenScheduleEmpty() {
        val medication = MedicationSummary(
            id = "med_1",
            name = "Losartana",
            dosageLabel = "50 mg",
            remainingDoses = 6,
            lowStockThreshold = 5,
            scheduleLabels = emptyList(),
        )
        assertThat(medication.nextDoseLabel).isNull()
    }
}
