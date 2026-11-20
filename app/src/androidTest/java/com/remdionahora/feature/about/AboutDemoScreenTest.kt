package com.remdionahora.feature.about

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutDemoScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutScreen_showsTitlePackageAndBack() {
        composeRule.setContent {
            AboutDemoScreen(onBack = {})
        }

        composeRule.onNodeWithText("Sobre a demonstração").assertIsDisplayed()
        composeRule.onNodeWithText("Package: com.remdionahora", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Voltar").assertIsDisplayed()
    }
}
