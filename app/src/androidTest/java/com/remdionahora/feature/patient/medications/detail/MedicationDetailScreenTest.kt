package com.remdionahora.feature.patient.medications.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.remdionahora.core.medication.domain.MedicationSummary
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MedicationDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readyState_showsMedicationAndActions() {
        composeRule.setContent {
            MedicationDetailScreen(
                uiState = MedicationDetailUiState.Ready(
                    MedicationSummary(
                        id = "1",
                        name = "Losartana",
                        dosageLabel = "50 mg",
                        remainingDoses = 12,
                        lowStockThreshold = 5,
                        scheduleLabels = listOf("08:00", "20:00"),
                    ),
                ),
                onRetry = {},
                onDoseTaken = {},
                onRefillStock = {},
                onSkipDose = {},
                onBack = {},
            )
        }

        composeRule.onNodeWithText("Detalhe do remédio").assertIsDisplayed()
        composeRule.onNodeWithText("Losartana").assertIsDisplayed()
        composeRule.onNodeWithText("Marcar dose tomada").assertIsDisplayed()
    }
}
