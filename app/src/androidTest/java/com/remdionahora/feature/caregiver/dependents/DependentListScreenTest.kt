package com.remdionahora.feature.caregiver.dependents

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DependentListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun successState_showsDependentAndDetailAction() {
        composeRule.setContent {
            DependentListScreen(
                uiState = DependentListUiState.Success(
                    DependentListContent(
                        dependents = listOf(
                            DependentSummary(
                                id = "1",
                                displayName = "Ana Lima",
                                relationshipLabel = "Avó",
                                pendingDoses = 1,
                            ),
                        ),
                    ),
                ),
                onRetry = {},
                onTogglePendingFilter = {},
                onConfirmRemoteDose = {},
                onConfirmAllPending = {},
                onSearchQueryChange = {},
                onCycleSortOrder = {},
                onCycleRelationshipFilter = {},
                onToggleNotesFilter = {},
                onSaveNote = { _, _ -> },
                onClearNote = {},
                onClearAllNotes = {},
                onOpenDependent = {},
                onSwitchProfile = {},
            )
        }

        composeRule.onNodeWithText("Dependentes").assertIsDisplayed()
        composeRule.onNodeWithText("Ana Lima").assertIsDisplayed()
        composeRule.onNodeWithText("Ver detalhe").assertIsDisplayed()
    }
}
