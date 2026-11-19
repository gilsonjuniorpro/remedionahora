package com.remdionahora.core.medication.domain

sealed class MedicationError : Exception() {
    class Unavailable(override val message: String = "Medication catalog unavailable") : MedicationError()
    class NotFound(override val message: String = "Medication not found") : MedicationError()
    class OutOfStock(override val message: String = "No doses remaining") : MedicationError()
}
