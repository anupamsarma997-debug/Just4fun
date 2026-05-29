package com.example

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToLog
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.MyApplicationTheme
import com.example.view.MainScreen
import com.example.viewmodel.AstrologyViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun testAppNavigationAndInteractions() {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = AstrologyViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        MainScreen(viewModel)
      }
    }

    try {
      // 1. Verify default tab is Profile
      composeTestRule.onNodeWithText("Enter Birth Coordinates").assertExists()

      // 2. Click on "Kundli & predictions" tab
      composeTestRule.onNodeWithContentDescription("Kundli & predictions", useUnmergedTree = true).performClick()
      composeTestRule.waitForIdle()

      // 3. Click on "Vedic AI Guru Chat" tab
      composeTestRule.onNodeWithContentDescription("Vedic AI Guru Chat", useUnmergedTree = true).performClick()
      composeTestRule.waitForIdle()

      // 4. Click on "Dakshina offerings" tab
      composeTestRule.onNodeWithContentDescription("Dakshina offerings", useUnmergedTree = true).performClick()
      composeTestRule.waitForIdle()
    } catch (e: Throwable) {
      composeTestRule.onRoot().printToLog("SEMANTICS")
      throw e
    }
  }
}
