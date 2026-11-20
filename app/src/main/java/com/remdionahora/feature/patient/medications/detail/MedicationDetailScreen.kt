package com.remdionahora.feature.patient.medications.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remdionahora.R
import com.remdionahora.core.ui.DemoStatusMessage

@Composable
fun MedicationDetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MedicationDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MedicationDetailScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onDoseTaken = viewModel::onDoseTaken,
        onRefillStock = viewModel::onRefillStock,
        onSkipDose = viewModel::onSkipDose,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun MedicationDetailScreen(
    uiState: MedicationDetailUiState,
    onRetry: () -> Unit,
    onDoseTaken: () -> Unit,
    onRefillStock: () -> Unit,
    onSkipDose: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.patient_medication_detail_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_back))
        }
        when (uiState) {
            MedicationDetailUiState.Loading -> {
                val loading = stringResource(R.string.patient_medications_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loading },
                )
            }
            MedicationDetailUiState.NotFound -> {
                DemoStatusMessage(message = stringResource(R.string.patient_medication_detail_not_found))
            }
            is MedicationDetailUiState.Error -> {
                DemoStatusMessage(
                    message = stringResource(R.string.patient_medications_error),
                    isError = true,
                    actionLabel = if (uiState.canRetry) stringResource(R.string.action_retry) else null,
                    onAction = if (uiState.canRetry) onRetry else null,
                )
            }
            is MedicationDetailUiState.Ready -> {
                val med = uiState.medication
                uiState.statusMessage?.let { key ->
                    val message = when (key) {
                        "dose_taken" -> stringResource(R.string.patient_status_dose_taken)
                        "refilled" -> stringResource(R.string.patient_status_refilled)
                        "skipped" -> stringResource(R.string.patient_status_skipped)
                        else -> key
                    }
                    DemoStatusMessage(message = message)
                }
                Text(med.name, style = MaterialTheme.typography.titleLarge)
                Text(med.dosageLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    stringResource(R.string.patient_medication_remaining, med.remainingDoses),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (med.isLowStock) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                med.nextDoseLabel?.let {
                    Text(
                        stringResource(R.string.patient_medication_next_dose, it),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                med.lastTakenLabel?.let {
                    Text(
                        stringResource(R.string.patient_medication_last_taken, it),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (med.scheduleLabels.isNotEmpty()) {
                    Text(
                        stringResource(
                            R.string.patient_medication_detail_schedule,
                            med.scheduleLabels.joinToString(", "),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = onDoseTaken,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = med.remainingDoses > 0,
                ) {
                    Text(stringResource(R.string.action_mark_dose_taken))
                }
                OutlinedButton(
                    onClick = onRefillStock,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_refill_stock))
                }
                OutlinedButton(
                    onClick = onSkipDose,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_skip_dose))
                }
            }
        }
    }
}
