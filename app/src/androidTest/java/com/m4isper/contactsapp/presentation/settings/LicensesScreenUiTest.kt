package com.m4isper.contactsapp.presentation.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(AndroidJUnit4::class)
class LicensesScreenUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsAppLicenseThirdPartyListAndFullText() {
        compose.setContent { LicensesScreen(onBack = {}) }

        compose.onNodeWithTag("licenses_screen").assertIsDisplayed()
        compose.onNodeWithTag("licenses_app_license").assertTextContains(APP_LICENSE)
        compose.onNodeWithText("Kotlin, Coroutines, Serialization").assertIsDisplayed()

        // Текст читается из assets в фоне — дожидаемся его, а не первого кадра.
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("licenses_full_text").fetchSemanticsNodes().isNotEmpty()
        }
        compose
            .onNodeWithTag("licenses_full_text", useUnmergedTree = true)
            .assertTextContains("Version 2.0, January 2004", substring = true)
        compose
            .onNodeWithTag("licenses_full_text", useUnmergedTree = true)
            .assertTextContains("TERMS AND CONDITIONS", substring = true)
    }

    @Test
    fun backButtonReturnsToSettings() {
        val back = AtomicBoolean(false)
        compose.setContent { LicensesScreen(onBack = { back.set(true) }) }

        compose.onNodeWithTag("licenses_back_button").performClick()

        assertTrue(back.get())
    }
}
