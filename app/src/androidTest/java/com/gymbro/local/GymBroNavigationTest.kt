package com.gymbro.local

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GymBroNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun fourDestinationsAndSettingsAreReachable() {
        compose.onNodeWithText("Your daily brief", substring = true).assertIsDisplayed()
        compose.onNodeWithContentDescription("Train").performClick()
        compose.onNodeWithText("Choose PPL or Upper / Lower").assertIsDisplayed()
        compose.onNodeWithContentDescription("Eat").performClick()
        compose.onNodeWithText("Fuel the work").assertIsDisplayed()
        compose.onNodeWithContentDescription("Progress").performClick()
        compose.onNodeWithText("Consistency compounds").assertIsDisplayed()
        compose.onNodeWithText("Weekly habits").assertIsDisplayed()
        compose.onNodeWithText("Calories within ±10%").assertIsDisplayed()
        compose.onNodeWithText("Recent weeks").assertIsDisplayed()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Settings & updates").assertIsDisplayed()
        compose.onNodeWithText("Habit reminders").assertIsDisplayed()
        compose.onNodeWithText("Enable reminders").assertIsDisplayed()
        compose.onNodeWithText("Check for update").assertIsDisplayed()
    }

    @Test fun pageHeaderClearsTheSystemStatusBar() {
        val statusBarHeight = ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
            ?.getInsets(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
        val headerTop = compose.onNodeWithText("YOUR DAILY BRIEF")
            .fetchSemanticsNode()
            .boundsInRoot
            .top

        assertTrue("Header must start below the status bar", headerTop >= statusBarHeight)
    }

    @Test fun activeWorkoutCanSwapAnExerciseAndShowsItsOrigin() {
        compose.onNodeWithContentDescription("Train").performClick()
        compose.onNodeWithText("Start Push").performScrollTo().performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Swap exercise").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Workout time", substring = true).assertIsDisplayed()

        compose.onAllNodesWithText("Swap exercise")[0].performScrollTo().performClick()
        compose.onNodeWithText("Swap Chest Press Machine").assertIsDisplayed()
        compose.onNodeWithText("Pec Deck").performClick()

        compose.waitUntil(5_000) { compose.onAllNodesWithText("Swapped from Chest Press Machine").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Swapped from Chest Press Machine").assertIsDisplayed()
    }
}
