package com.remdionahora.feature.patient.medications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.remdionahora.core.medication.domain.MedicationSummary
import com.remdionahora.core.ui.DemoStatusMessage

@Composable
fun MedicationListRoute(
    onSwitchProfile: () -> Unit,
    onOpenMedication: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MedicationListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MedicationListScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onOpenMedication = onOpenMedication,
        onDoseTaken = viewModel::onDoseTaken,
        onRefillStock = viewModel::onRefillStock,
        onSkipDose = viewModel::onSkipDose,
        onToggleLowStockFilter = viewModel::onToggleLowStockFilter,
        onToggleOutOfStockFilter = viewModel::onToggleOutOfStockFilter,
        onToggleScheduleFilter = viewModel::onToggleScheduleFilter,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCycleSortOrder = viewModel::onCycleSortOrder,
        onClearDoseHistory = viewModel::onClearDoseHistory,
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}

@Composable
fun MedicationListScreen(
    uiState: MedicationListUiState,
    onRetry: () -> Unit,
    onOpenMedication: (String) -> Unit,
    onDoseTaken: (String) -> Unit,
    onRefillStock: (String) -> Unit,
    onSkipDose: (String) -> Unit,
    onToggleLowStockFilter: () -> Unit,
    onToggleOutOfStockFilter: () -> Unit,
    onToggleScheduleFilter: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSortOrder: () -> Unit,
    onClearDoseHistory: () -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.patient_medications_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.patient_medications_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = onSwitchProfile,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_switch_demo_profile))
        }
        OutlinedButton(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_refresh_list))
        }

        when (uiState) {
            MedicationListUiState.Loading -> {
                val loading = stringResource(R.string.patient_medications_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loading },
                )
            }
            MedicationListUiState.Empty -> {
                DemoStatusMessage(message = stringResource(R.string.patient_medications_empty))
            }
            is MedicationListUiState.Error -> {
                DemoStatusMessage(
                    message = stringResource(R.string.patient_medications_error),
                    isError = true,
                    actionLabel = if (uiState.canRetry) stringResource(R.string.action_retry) else null,
                    onAction = if (uiState.canRetry) onRetry else null,
                )
            }
            is MedicationListUiState.Success -> {
                Text(
                    text = stringResource(
                        R.string.patient_low_stock_count,
                        uiState.content.lowStockCount,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.content.lowStockCount > 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.patient_out_of_stock_count,
                        uiState.content.outOfStockCount,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.content.outOfStockCount > 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.patient_scheduled_count,
                        uiState.content.scheduledCount,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                uiState.content.statusMessage?.let { key ->
                    val message = when (key) {
                        "dose_taken" -> stringResource(R.string.patient_status_dose_taken)
                        "refilled" -> stringResource(R.string.patient_status_refilled)
                        "skipped" -> stringResource(R.string.patient_status_skipped)
                        "history_cleared" -> stringResource(R.string.patient_status_history_cleared)
                        else -> key
                    }
                    DemoStatusMessage(message = message)
                }
                val searchLabel = stringResource(R.string.patient_medications_search_label)
                OutlinedTextField(
                    value = uiState.content.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = searchLabel },
                    label = { Text(searchLabel) },
                    singleLine = true,
                )
                val filterState = if (uiState.content.showOnlyLowStock) {
                    stringResource(R.string.patient_medications_filter_a11y_on)
                } else {
                    stringResource(R.string.patient_medications_filter_a11y_off)
                }
                OutlinedButton(
                    onClick = onCycleSortOrder,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = when (uiState.content.sortOrder) {
                            MedicationSortOrder.NAME -> stringResource(R.string.action_sort_by_name)
                            MedicationSortOrder.REMAINING_ASC -> stringResource(R.string.action_sort_by_stock_asc)
                            MedicationSortOrder.REMAINING_DESC -> stringResource(R.string.action_sort_by_stock_desc)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onToggleLowStockFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { stateDescription = filterState },
                ) {
                    Text(
                        text = if (uiState.content.showOnlyLowStock) {
                            stringResource(R.string.action_show_all_medications)
                        } else {
                            stringResource(R.string.action_show_low_stock_only)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onToggleOutOfStockFilter,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (uiState.content.showOnlyOutOfStock) {
                            stringResource(R.string.action_show_all_medications)
                        } else {
                            stringResource(R.string.action_show_out_of_stock_only)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onToggleScheduleFilter,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (uiState.content.showOnlyWithSchedule) {
                            stringResource(R.string.action_show_all_medications)
                        } else {
                            stringResource(R.string.action_show_scheduled_only)
                        },
                    )
                }
                if (uiState.content.isFilteredEmpty) {
                    val emptyMessage = when {
                        uiState.content.searchQuery.isNotBlank() ->
                            stringResource(R.string.patient_medications_search_empty)
                        uiState.content.showOnlyOutOfStock ->
                            stringResource(R.string.patient_medications_out_of_stock_empty)
                        uiState.content.showOnlyWithSchedule ->
                            stringResource(R.string.patient_medications_schedule_empty)
                        else -> stringResource(R.string.patient_medications_filter_empty)
                    }
                    DemoStatusMessage(
                        message = emptyMessage,
                        actionLabel = stringResource(R.string.action_show_all_medications),
                        onAction = {
                            if (uiState.content.searchQuery.isNotBlank()) onSearchQueryChange("")
                            if (uiState.content.showOnlyLowStock) onToggleLowStockFilter()
                            if (uiState.content.showOnlyOutOfStock) onToggleOutOfStockFilter()
                            if (uiState.content.showOnlyWithSchedule) onToggleScheduleFilter()
                        },
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (uiState.content.visibleDoseEvents.isNotEmpty()) {
                            item(key = "dose_history_header") {
                                Text(
                                    text = stringResource(R.string.patient_dose_history_title),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            item(key = "dose_history_clear") {
                                OutlinedButton(
                                    onClick = onClearDoseHistory,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(text = stringResource(R.string.action_clear_dose_history))
                                }
                            }
                            items(uiState.content.visibleDoseEvents.take(5), key = { "evt-${it.medicationId}-${it.actionLabel}-${it.medicationName}" }) { event ->
                                Text(
                                    text = stringResource(
                                        R.string.patient_dose_history_row,
                                        event.medicationName,
                                        event.actionLabel,
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        items(uiState.content.visibleMedications, key = { it.id }) { medication ->
                            MedicationRow(
                                medication = medication,
                                onOpenMedication = onOpenMedication,
                                onDoseTaken = onDoseTaken,
                                onRefillStock = onRefillStock,
                                onSkipDose = onSkipDose,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicationRow(
    medication: MedicationSummary,
    onOpenMedication: (String) -> Unit,
    onDoseTaken: (String) -> Unit,
    onRefillStock: (String) -> Unit,
    onSkipDose: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        R.string.patient_medication_row_a11y,
        medication.name,
        medication.dosageLabel,
        medication.remainingDoses,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = medication.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = medication.dosageLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(
                R.string.patient_medication_remaining,
                medication.remainingDoses,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = if (medication.isLowStock) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        medication.nextDoseLabel?.let { nextDose ->
            Text(
                text = stringResource(R.string.patient_medication_next_dose, nextDose),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        medication.lastTakenLabel?.let { lastTaken ->
            Text(
                text = stringResource(R.string.patient_medication_last_taken, lastTaken),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedButton(
            onClick = { onOpenMedication(medication.id) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_open_medication_detail))
        }
        Button(
            onClick = { onDoseTaken(medication.id) },
            modifier = Modifier.fillMaxWidth(),
            enabled = medication.remainingDoses > 0,
        ) {
            Text(text = stringResource(R.string.action_mark_dose_taken))
        }
        OutlinedButton(
            onClick = { onRefillStock(medication.id) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_refill_stock))
        }
        OutlinedButton(
            onClick = { onSkipDose(medication.id) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_skip_dose))
        }
    }
}
