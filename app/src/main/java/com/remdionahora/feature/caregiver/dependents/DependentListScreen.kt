package com.remdionahora.feature.caregiver.dependents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remdionahora.R
import com.remdionahora.core.caregiver.domain.DependentSummary
import com.remdionahora.core.ui.DemoStatusMessage

@Composable
fun DependentListRoute(
    onSwitchProfile: () -> Unit,
    onOpenDependent: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DependentListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DependentListScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onTogglePendingFilter = viewModel::onTogglePendingFilter,
        onConfirmRemoteDose = viewModel::onConfirmRemoteDose,
        onConfirmAllPending = viewModel::onConfirmAllPending,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCycleSortOrder = viewModel::onCycleSortOrder,
        onCycleRelationshipFilter = viewModel::onCycleRelationshipFilter,
        onToggleNotesFilter = viewModel::onToggleNotesFilter,
        onSaveNote = viewModel::onSaveNote,
        onClearNote = viewModel::onClearNote,
        onClearAllNotes = viewModel::onClearAllNotes,
        onOpenDependent = onOpenDependent,
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}

@Composable
fun DependentListScreen(
    uiState: DependentListUiState,
    onRetry: () -> Unit,
    onTogglePendingFilter: () -> Unit,
    onConfirmRemoteDose: (String) -> Unit,
    onConfirmAllPending: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSortOrder: () -> Unit,
    onCycleRelationshipFilter: () -> Unit,
    onToggleNotesFilter: () -> Unit,
    onSaveNote: (String, String) -> Unit,
    onClearNote: (String) -> Unit,
    onClearAllNotes: () -> Unit,
    onOpenDependent: (String) -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.caregiver_dependents_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.caregiver_dependents_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onSwitchProfile, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_switch_demo_profile))
        }
        OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_refresh_list))
        }
        when (uiState) {
            DependentListUiState.Loading -> {
                val loading = stringResource(R.string.caregiver_dependents_loading)
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loading },
                )
            }
            DependentListUiState.Empty -> {
                DemoStatusMessage(message = stringResource(R.string.caregiver_dependents_empty))
            }
            is DependentListUiState.Error -> {
                DemoStatusMessage(
                    message = stringResource(R.string.caregiver_dependents_error),
                    isError = true,
                    actionLabel = if (uiState.canRetry) stringResource(R.string.action_retry) else null,
                    onAction = if (uiState.canRetry) onRetry else null,
                )
            }
            is DependentListUiState.Success -> {
                Text(
                    text = stringResource(
                        R.string.caregiver_total_pending,
                        uiState.content.totalPendingDoses,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.content.totalPendingDoses > 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.caregiver_zero_pending_count,
                        uiState.content.zeroPendingCount,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.caregiver_pending_dependent_count,
                        uiState.content.pendingDependentCount,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.content.pendingDependentCount > 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.caregiver_notes_count,
                        uiState.content.notesCount,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val searchLabel = stringResource(R.string.caregiver_dependents_search_label)
                OutlinedTextField(
                    value = uiState.content.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = searchLabel },
                    label = { Text(searchLabel) },
                    singleLine = true,
                )
                val filterState = if (uiState.content.showOnlyPending) {
                    stringResource(R.string.caregiver_dependents_filter_a11y_on)
                } else {
                    stringResource(R.string.caregiver_dependents_filter_a11y_off)
                }
                Button(
                    onClick = onConfirmAllPending,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.content.dependents.any { it.pendingDoses > 0 },
                ) {
                    Text(stringResource(R.string.action_confirm_all_pending))
                }
                OutlinedButton(
                    onClick = onClearAllNotes,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.content.dependents.any { it.note.isNotBlank() },
                ) {
                    Text(stringResource(R.string.action_clear_all_notes))
                }
                OutlinedButton(
                    onClick = onCycleSortOrder,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = when (uiState.content.sortOrder) {
                            DependentSortOrder.NAME -> stringResource(R.string.action_sort_dependents_by_name)
                            DependentSortOrder.PENDING_DESC ->
                                stringResource(R.string.action_sort_dependents_by_pending_desc)
                            DependentSortOrder.PENDING_ASC ->
                                stringResource(R.string.action_sort_dependents_by_pending_asc)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onCycleRelationshipFilter,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = uiState.content.relationshipFilter?.let {
                            stringResource(R.string.action_filter_relationship, it)
                        } ?: stringResource(R.string.action_filter_relationship_all),
                    )
                }
                OutlinedButton(
                    onClick = onToggleNotesFilter,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (uiState.content.showOnlyWithNotes) {
                            stringResource(R.string.action_show_all_dependents)
                        } else {
                            stringResource(R.string.action_show_notes_only)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onTogglePendingFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { stateDescription = filterState },
                ) {
                    Text(
                        if (uiState.content.showOnlyPending) stringResource(R.string.action_show_all_dependents)
                        else stringResource(R.string.action_show_pending_only),
                    )
                }
                if (uiState.content.isFilteredEmpty) {
                    val emptyMessage = when {
                        uiState.content.searchQuery.isNotBlank() ->
                            stringResource(R.string.caregiver_dependents_search_empty)
                        uiState.content.showOnlyWithNotes ->
                            stringResource(R.string.caregiver_dependents_notes_empty)
                        else -> stringResource(R.string.caregiver_dependents_filter_empty)
                    }
                    DemoStatusMessage(
                        message = emptyMessage,
                        actionLabel = stringResource(R.string.action_show_all_dependents),
                        onAction = {
                            if (uiState.content.searchQuery.isNotBlank()) onSearchQueryChange("")
                            if (uiState.content.showOnlyPending) onTogglePendingFilter()
                            if (uiState.content.showOnlyWithNotes) onToggleNotesFilter()
                        },
                    )
                } else {
                    uiState.content.visibleDependents.forEach { dependent ->
                        DependentRow(
                            dependent = dependent,
                            onConfirmRemoteDose = onConfirmRemoteDose,
                            onSaveNote = onSaveNote,
                            onClearNote = onClearNote,
                            onOpenDependent = onOpenDependent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DependentRow(
    dependent: DependentSummary,
    onConfirmRemoteDose: (String) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onClearNote: (String) -> Unit,
    onOpenDependent: (String) -> Unit,
) {
    val a11y = stringResource(
        R.string.caregiver_dependent_row_a11y,
        dependent.displayName,
        dependent.relationshipLabel,
        dependent.pendingDoses,
    )
    Column(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = a11y },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(dependent.displayName, style = MaterialTheme.typography.titleMedium)
        Text(
            "${dependent.relationshipLabel} · " +
                stringResource(R.string.caregiver_dependent_pending, dependent.pendingDoses),
            style = MaterialTheme.typography.bodyMedium,
            color = if (dependent.pendingDoses > 0) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = { onOpenDependent(dependent.id) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_open_dependent_detail))
        }
        if (dependent.note.isNotBlank()) {
            Text(
                text = stringResource(R.string.caregiver_dependent_note, dependent.note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { onClearNote(dependent.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_clear_demo_note))
            }
        }
        Button(
            onClick = { onConfirmRemoteDose(dependent.id) },
            modifier = Modifier.fillMaxWidth(),
            enabled = dependent.pendingDoses > 0,
        ) {
            Text(stringResource(R.string.action_confirm_remote_dose))
        }
        OutlinedButton(
            onClick = {
                onSaveNote(dependent.id, "Checar estoque amanhã")
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_add_demo_note))
        }
    }
}
