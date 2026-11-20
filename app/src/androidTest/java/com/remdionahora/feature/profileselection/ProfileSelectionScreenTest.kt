package com.remdionahora.feature.profileselection

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.remdionahora.core.demo.domain.DemoProfile
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileSelectionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readyState_showsPatientAndCaregiverActions() {
        composeRule.setContent {
            ProfileSelectionScreen(
                uiState = ProfileSelectionUiState(
                    isLoading = false,
                    selectedProfile = null,
                    availableProfiles = DemoProfile.entries,
                ),
                onProfileClick = {},
                onResetDemo = {},
                onToggleForceFailure = {},
                onCycleLatencyPreset = {},
                onOpenAbout = {},
            )
        }

        composeRule.onNodeWithText("Paciente").assertIsDisplayed()
        composeRule.onNodeWithText("Cuidador").assertIsDisplayed()
        composeRule.onNodeWithText("Sobre a demonstração").assertIsDisplayed()
    }
}
