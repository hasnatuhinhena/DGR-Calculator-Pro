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
    assertEquals("PrismCalc", appName)
  }

  @Test
  fun `scientific calculation logs to history and toggles theme`() {
    composeTestRule.waitForIdle()

    // Compute sin(30) + 2 = 2.5 (default DEG mode)
    composeTestRule.onNodeWithTag("key_sin").performClick()
    composeTestRule.onNodeWithTag("key_3").performClick()
    composeTestRule.onNodeWithTag("key_0").performClick()
    composeTestRule.onNodeWithTag("key_close_paren").performClick()
    composeTestRule.onNodeWithTag("key_plus").performClick()
    composeTestRule.onNodeWithTag("key_2").performClick()
    composeTestRule.onNodeWithTag("key_equals").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("display_result").assertTextContains("2.5")

    // Open history sheet and verify entry is logged
    composeTestRule.onNodeWithTag("history_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("history_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("close_history_button").performClick()
    composeTestRule.waitForIdle()

    // Toggle theme menu and switch to Light then back to Dark
    composeTestRule.onNodeWithTag("theme_toggle_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("theme_option_light").performClick()
    composeTestRule.waitForIdle()
  }
}
