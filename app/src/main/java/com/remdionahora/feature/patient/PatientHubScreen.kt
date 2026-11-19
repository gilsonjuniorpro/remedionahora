package com.remdionahora.feature.patient

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.remdionahora.feature.patient.medications.MedicationListRoute

@Composable
fun PatientHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MedicationListRoute(
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
