package com.remdionahora.feature.caregiver.dependents.detail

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
fun DependentDetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DependentDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DependentDetailScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onConfirmRemoteDose = viewModel::onConfirmRemoteDose,
        onSaveDemoNote = viewModel::onSaveDemoNote,
        onClearNote = viewModel::onClearNote,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun DependentDetailScreen(
    uiState: DependentDetailUiState,
    onRetry: () -> Unit,
    onConfirmRemoteDose: () -> Unit,
    onSaveDemoNote: () -> Unit,
    onClearNote: () -> Unit,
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
            text = stringResource(R.string.caregiver_dependent_detail_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_back))
        }
        when (uiState) {
            DependentDetailUiState.Loading -> {
                val loading = stringResource(R.string.caregiver_dependents_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loading },
                )
            }
            DependentDetailUiState.NotFound -> {
                DemoStatusMessage(message = stringResource(R.string.caregiver_dependent_detail_not_found))
            }
            is DependentDetailUiState.Error -> {
                DemoStatusMessage(
                    message = stringResource(R.string.caregiver_dependents_error),
                    isError = true,
                    actionLabel = if (uiState.canRetry) stringResource(R.string.action_retry) else null,
                    onAction = if (uiState.canRetry) onRetry else null,
                )
            }
            is DependentDetailUiState.Ready -> {
                val dependent = uiState.dependent
                uiState.statusMessage?.let { key ->
                    val message = when (key) {
                        "dose_confirmed" -> stringResource(R.string.caregiver_status_dose_confirmed)
                        "note_saved" -> stringResource(R.string.caregiver_status_note_saved)
                        "note_cleared" -> stringResource(R.string.caregiver_status_note_cleared)
                        else -> key
                    }
                    DemoStatusMessage(message = message)
                }
                Text(dependent.displayName, style = MaterialTheme.typography.titleLarge)
                Text(
                    dependent.relationshipLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(R.string.caregiver_dependent_pending, dependent.pendingDoses),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (dependent.pendingDoses > 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onConfirmRemoteDose,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = dependent.pendingDoses > 0,
                ) {
                    Text(stringResource(R.string.action_confirm_remote_dose))
                }
                if (dependent.note.isNotBlank()) {
                    Text(
                        stringResource(R.string.caregiver_dependent_note, dependent.note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onClearNote,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.action_clear_demo_note))
                    }
                }
                OutlinedButton(
                    onClick = onSaveDemoNote,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_add_demo_note))
                }
            }
        }
    }
}
