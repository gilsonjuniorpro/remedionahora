package com.remdionahora.core.navigation

import androidx.navigation.NavController
import com.remdionahora.core.demo.domain.DemoProfile
import kotlinx.serialization.Serializable

@Serializable
data object ProfileSelectionRoute

@Serializable
data object PatientHubRoute

@Serializable
data object CaregiverHubRoute

@Serializable
data object AboutDemoRoute

@Serializable
data class MedicationDetailRoute(val medicationId: String)

@Serializable
data class DependentDetailRoute(val dependentId: String)

fun NavController.navigateToProfileHub(profile: DemoProfile) {
    when (profile) {
        DemoProfile.PATIENT -> navigate(PatientHubRoute) { launchSingleTop = true }
        DemoProfile.CAREGIVER -> navigate(CaregiverHubRoute) { launchSingleTop = true }
    }
}
