package com.remdionahora.core.caregiver.domain

sealed class CaregiverError : Exception() {
    class Unavailable(override val message: String = "Caregiver catalog unavailable") : CaregiverError()
    class NotFound(override val message: String = "Dependent not found") : CaregiverError()
    class NoPendingDoses(override val message: String = "No pending doses") : CaregiverError()
}
