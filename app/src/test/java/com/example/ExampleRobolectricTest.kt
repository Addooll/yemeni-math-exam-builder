package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.math.MathFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `main activity launches and navigates between tabs`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("a4_live_paper_surface").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_bank").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("bank_search_input").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_ai").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_topic_input").assertExists()
    composeTestRule.onNodeWithTag("btn_run_ai_generation").assertExists()

    composeTestRule.onNodeWithTag("nav_prep").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fab_add_prep_or_worksheet").assertIsDisplayed()
  }

  @Test
  fun `math formatter converts mashriqi digits and parses fractions and radicals`() {
    assertEquals("س² + {٣/٤} = √(١٦)", MathFormatter.formatDigits("س² + {3/4} = √(16)", true))
    val segments = MathFormatter.parseSegments("{3/4} + √(16)", true)
    assertTrue(segments.any { it is MathFormatter.MathSegment.Fraction && it.numerator == "٣" && it.denominator == "٤" })
    assertTrue(segments.any { it is MathFormatter.MathSegment.Radical && it.radicand == "١٦" })
  }
}
