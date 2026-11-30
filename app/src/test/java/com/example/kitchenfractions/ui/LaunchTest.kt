package com.example.kitchenfractions.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.kitchenfractions.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LaunchTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun see(text: String): SemanticsNodeInteraction {
        ui.waitUntil(12000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        return ui.onNodeWithText(text)
    }

    @Test fun launcherWiresSettingsToTheNextLesson() {
        see("Settings").performClick()
        see("Halve a recipe").performScrollTo().performClick()
        see("Show hint button").performScrollTo().performClick()
        see("Practice Quiz").performClick()
        see("Skills practice").performScrollTo().performClick()
        see("Soup for 4 uses 1½ cups of peas. How much do you need for 2?").assertExists()
        ui.onNodeWithText("Show hint").assertDoesNotExist()
    }
}
