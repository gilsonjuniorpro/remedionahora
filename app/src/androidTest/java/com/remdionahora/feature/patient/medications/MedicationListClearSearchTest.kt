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
class MedicationListClearSearchTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchQueryPresent_showsClearSearchAction() {
        composeRule.setContent {
            MedicationListScreen(
                uiState = MedicationListUiState.Success(
                    MedicationListContent(
                        medications = listOf(
                            MedicationSummary("1", "Losartana", "50 mg", 12, 5, listOf("08:00")),
                        ),
                        searchQuery = "Los",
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
        composeRule.onNodeWithText("Limpar busca").assertIsDisplayed()
    }
}
