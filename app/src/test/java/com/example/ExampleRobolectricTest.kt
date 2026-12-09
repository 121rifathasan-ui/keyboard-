package com.example

import android.content.Context
import android.view.inputmethod.EditorInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ime.LipiInputMethodService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun readAppNameFromContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Keyora Keyboard", appName)
        assertEquals("com.typely.keyboard", context.packageName)
    }

    @Test
    fun mainActivityNavigatesAcrossAllFourTabs() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enable_keyboard_button").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_languages").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enabled_lang_en_US").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_customize").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_card_RIDMIK_AQUA").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_guide").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("phonetic_sandbox_input").assertIsDisplayed()
    }

    @Test
    fun privacyPolicyScreenOpensAndNavigatesBack() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_privacy_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("privacy_policy_screen").assertIsDisplayed()
        composeRule.onNodeWithText("1. Introduction").assertIsDisplayed()

        composeRule.onNodeWithTag("privacy_policy_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enable_keyboard_button").assertIsDisplayed()
    }

    @Test
    fun imeServiceCreatesInputViewSafely() {
        val controller = Robolectric.buildService(LipiInputMethodService::class.java).create()
        val service = controller.get()
        val view = service.onCreateInputView()
        assertNotNull(view)
        service.onStartInputView(EditorInfo(), false)
        controller.destroy()
    }
}
