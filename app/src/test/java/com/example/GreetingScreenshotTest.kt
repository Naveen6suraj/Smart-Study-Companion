package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.ui.AppViewModel
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun test_onboarding_medical_selected() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)
    // Pre-select medical discipline
    viewModel.currentSelectedCourseId.value = "course_med"

    composeTestRule.setContent {
      MyApplicationTheme {
        OnboardingScreen(
          viewModel = viewModel,
          onComplete = {}
        )
      }
    }

    // Click CONTINUE button to change step from 1 (welcome) to 2 (Select discipline)
    composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

    // Capture the screen
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/onboarding_medical_selected.png")
  }

  @Test
  fun test_onboarding_competitive_selected() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)
    // Pre-select competitive exam discipline
    viewModel.currentSelectedCourseId.value = "course_comp"

    composeTestRule.setContent {
      MyApplicationTheme {
        OnboardingScreen(
          viewModel = viewModel,
          onComplete = {}
        )
      }
    }

    // Click CONTINUE button to change step from 1 (welcome) to 2 (Select discipline)
    composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

    // Capture the screen
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/onboarding_competitive_selected.png")
  }

  @Test
  fun test_notes_generator_screenshot() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.NotesGeneratorScreen(viewModel = viewModel)
      }
    }

    // Capture the screen
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/notes_generation.png")
  }

  @Test
  fun test_quiz_generator_screenshot() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.QuizScreen(viewModel = viewModel)
      }
    }

    // Capture the screen
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/quiz_generation.png")
  }

  @Test
  fun test_study_planner_screenshot() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        com.example.ui.screens.StudyPlannerScreen(viewModel = viewModel)
      }
    }

    // Capture the screen
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/study_plan_generation.png")
  }
}

