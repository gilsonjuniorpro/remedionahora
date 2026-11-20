package com.remdionahora.feature.caregiver.dependents.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DependentDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readyState_showsDependentAndConfirmAction() {
        composeRule.setContent {
            DependentDetailScreen(
                uiState = DependentDetailUiState.Ready(
                    DependentSummary(
                        id = "1",
                        displayName = "Ana Lima",
                        relationshipLabel = "Avó",
                        pendingDoses = 1,
                    ),
                ),
                onRetry = {},
                onConfirmRemoteDose = {},
                onSaveDemoNote = {},
                onClearNote = {},
                onBack = {},
            )
        }

        composeRule.onNodeWithText("Detalhe do dependente").assertIsDisplayed()
        composeRule.onNodeWithText("Ana Lima").assertIsDisplayed()
        composeRule.onNodeWithText("Confirmar dose remota").assertIsDisplayed()
    }
}
