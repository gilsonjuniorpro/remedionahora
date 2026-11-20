package com.remdionahora.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.remdionahora.core.demo.DemoSessionViewModel
import com.remdionahora.core.demo.domain.DemoProfile
import com.remdionahora.feature.about.AboutDemoRoute
import com.remdionahora.feature.caregiver.CaregiverHubRoute
import com.remdionahora.feature.caregiver.dependents.detail.DependentDetailRoute
import com.remdionahora.feature.patient.PatientHubRoute
import com.remdionahora.feature.patient.medications.detail.MedicationDetailRoute
import com.remdionahora.feature.profileselection.ProfileSelectionRoute

@Composable
fun RemedioNaHoraNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    sessionViewModel: DemoSessionViewModel = hiltViewModel(),
) {
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    var didRestoreNavigation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(sessionState.isLoading, sessionState.activeProfile, didRestoreNavigation) {
        if (sessionState.isLoading || didRestoreNavigation) return@LaunchedEffect
        val profile = sessionState.activeProfile ?: return@LaunchedEffect
        navController.navigateToProfileHub(profile)
        didRestoreNavigation = true
    }

    fun navigateToProfile(profile: DemoProfile) {
        didRestoreNavigation = true
        navController.navigateToProfileHub(profile)
    }

    fun switchProfile() {
        sessionViewModel.clearProfile()
        didRestoreNavigation = true
        navController.navigate(ProfileSelectionRoute) {
            popUpTo(ProfileSelectionRoute) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = ProfileSelectionRoute,
        modifier = modifier,
    ) {
        composable<ProfileSelectionRoute> {
            ProfileSelectionRoute(
                onProfileChosen = ::navigateToProfile,
                onOpenAbout = { navController.navigate(AboutDemoRoute) },
            )
        }
        composable<AboutDemoRoute> {
            AboutDemoRoute(onBack = { navController.popBackStack() })
        }
        composable<PatientHubRoute> {
            PatientHubRoute(
                onSwitchProfile = ::switchProfile,
                onOpenMedication = { id -> navController.navigate(MedicationDetailRoute(id)) },
            )
        }
        composable<MedicationDetailRoute> {
            MedicationDetailRoute(onBack = { navController.popBackStack() })
        }
        composable<CaregiverHubRoute> {
            CaregiverHubRoute(
                onSwitchProfile = ::switchProfile,
                onOpenDependent = { id -> navController.navigate(DependentDetailRoute(id)) },
            )
        }
        composable<DependentDetailRoute> {
            DependentDetailRoute(onBack = { navController.popBackStack() })
        }
    }
}
