package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("DGR Calculator Pro", appName)
  }

  @Test
  fun `mode switching preserves state and memory and history work`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("app_title").assertTextContains("DGR Calculator Pro")

    // Enter "12+8" in General Mode and verify live preview
    composeTestRule.onNodeWithTag("key_1").performClick()
    composeTestRule.onNodeWithTag("key_2").performClick()
    composeTestRule.onNodeWithTag("key_plus").performClick()
    composeTestRule.onNodeWithTag("key_8").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("display_live_preview").assertTextContains("20", substring = true)

    // Switch to Scientific Mode and verify expression stays intact
    composeTestRule.onNodeWithTag("mode_scientific_tab").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("display_expression").assertTextContains("12+8", substring = true)

    // Add to memory (M+), evaluate, then clear and recall from memory (MR)
    composeTestRule.onNodeWithTag("key_m_plus").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("memory_indicator").assertTextContains("M = 20", substring = true)

    // Evaluate sin(30) + 2 = 2.5 in DEG mode
    composeTestRule.onNodeWithTag("key_clear").performClick()
    composeTestRule.onNodeWithTag("key_sin").performClick()
    composeTestRule.onNodeWithTag("key_3").performClick()
    composeTestRule.onNodeWithTag("key_0").performClick()
    composeTestRule.onNodeWithTag("key_close_paren").performClick()
    composeTestRule.onNodeWithTag("key_plus").performClick()
    composeTestRule.onNodeWithTag("key_2").performClick()
    composeTestRule.onNodeWithTag("key_equals").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("display_result").assertTextContains("2.5")

    // Recall memory and verify expression
    composeTestRule.onNodeWithTag("key_mr").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("display_expression").assertTextContains("20", substring = true)
    composeTestRule.onNodeWithTag("key_mc").performClick()
    composeTestRule.waitForIdle()

    // Open history sheet and verify entry is logged
    composeTestRule.onNodeWithTag("history_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("history_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("close_history_button").performClick()
    composeTestRule.waitForIdle()

    // Switch back to General Mode and toggle theme
    composeTestRule.onNodeWithTag("mode_general_tab").performClick()
    composeTestRule.onNodeWithTag("theme_toggle_button").performClick()
    composeTestRule.waitForIdle()
  }
}
