package com.remdionahora.feature.caregiver

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.remdionahora.feature.caregiver.dependents.DependentListRoute

@Composable
fun CaregiverHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DependentListRoute(onSwitchProfile = onSwitchProfile, modifier = modifier)
}
