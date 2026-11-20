package com.remdionahora.feature.caregiver

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.remdionahora.feature.caregiver.dependents.DependentListRoute

@Composable
fun CaregiverHubRoute(
    onSwitchProfile: () -> Unit,
    onOpenDependent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DependentListRoute(
        onSwitchProfile = onSwitchProfile,
        onOpenDependent = onOpenDependent,
        modifier = modifier,
    )
}
