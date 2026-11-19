package com.remdionahora.core.medication.domain

sealed class MedicationError : Exception() {
    class Unavailable(override val message: String = "Medication catalog unavailable") : MedicationError()
}
