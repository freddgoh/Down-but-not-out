package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.database.WorkerProfile
import com.example.ui.screens.WorkerCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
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
  fun greeting_screenshot() {
    val mockWorker = WorkerProfile(
        name = "Mario Rossi",
        phone = "+1 555-0100",
        category = "Plumbing",
        description = "Licensed Master Plumber with over 15 years experience specializing in high-efficiency heating systems and home bathroom remodels.",
        skillsAndCertifications = "Master License #PL-94022",
        location = "Downtown",
        availability = "24/7 Emergency Support",
        isVerified = true,
        viewsCount = 184,
        engagementsCount = 42,
        ratingSum = 24f,
        ratingCount = 5
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        WorkerCard(worker = mockWorker, onClick = {})
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
