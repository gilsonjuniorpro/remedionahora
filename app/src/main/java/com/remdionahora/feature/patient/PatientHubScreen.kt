package com.remdionahora.feature.patient

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.remdionahora.R
import com.remdionahora.core.ui.DemoHubScaffold

@Composable
fun PatientHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DemoHubScaffold(
        title = stringResource(R.string.patient_hub_title),
        supporting = stringResource(R.string.patient_hub_supporting),
        switchProfileLabel = stringResource(R.string.action_switch_demo_profile),
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
