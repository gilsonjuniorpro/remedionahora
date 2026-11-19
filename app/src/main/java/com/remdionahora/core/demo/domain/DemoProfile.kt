package com.remdionahora.core.demo.domain

/**
 * Demo access profiles that share the same in-app mock backend.
 * Paciente manages own doses; Cuidador manages dependents' schedules.
 */
enum class DemoProfile(val storageKey: String) {
    PATIENT("patient"),
    CAREGIVER("caregiver");

    companion object {
        fun fromStorageKey(key: String?): DemoProfile? =
            entries.firstOrNull { it.storageKey == key }
    }
}
