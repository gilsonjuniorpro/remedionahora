package com.remdionahora.feature.patient.medications

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MedicationListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun successState_showsMedicationNameAndDetailAction() {
        composeRule.setContent {
            MedicationListScreen(
                uiState = MedicationListUiState.Success(
                    MedicationListContent(
                        medications = listOf(
                            MedicationSummary(
                                id = "1",
                                name = "Losartana",
                                dosageLabel = "50 mg",
                                remainingDoses = 12,
                                lowStockThreshold = 5,
                                scheduleLabels = listOf("08:00"),
                            ),
                        ),
                    ),
                ),
                onRetry = {},
                onOpenMedication = {},
                onDoseTaken = {},
                onRefillStock = {},
                onSkipDose = {},
                onToggleLowStockFilter = {},
                onToggleOutOfStockFilter = {},
                onToggleScheduleFilter = {},
                onSearchQueryChange = {},
                onCycleSortOrder = {},
                onClearDoseHistory = {},
                onSwitchProfile = {},
            )
        }

        composeRule.onNodeWithText("Meus remédios").assertIsDisplayed()
        composeRule.onNodeWithText("Losartana").assertIsDisplayed()
        composeRule.onNodeWithText("Ver detalhe").assertIsDisplayed()
    }
}
