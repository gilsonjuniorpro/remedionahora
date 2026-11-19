package com.remdionahora.core.caregiver.domain

sealed class CaregiverError : Exception() {
    class Unavailable(override val message: String = "Caregiver catalog unavailable") : CaregiverError()
}
