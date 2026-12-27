package dev.focus.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.focus.app.ui.BrasaTheme
import dev.focus.app.ui.HistoryScreen
import dev.focus.core.AttemptCount
import dev.focus.core.DayStats
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w384dp-h832dp-450dpi")
class HistoryScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val today = LocalDate.of(2026, 12, 26)
    private var left = 0

    private fun open() = compose.setContent {
        val days = (29L downTo 0L).map { DayStats(today.minusDays(it), 60 * (it + 1), 180 * (it + 1), AttemptCount(1, 2), AttemptCount(3, 4), 5) }
        BrasaTheme { HistoryScreen(days, emptySet()) { left++ } }
    }

    // Expected test: focus-screens/T9
    @Test fun `a day opens with the time per app and goes back to the same period`() {
        open()
        compose.onNodeWithText("30 dias").performClick()
        compose.onNodeWithText("Qui, 10/12").performScrollTo().performClick()
        compose.onNodeWithText("Tempo por app").assertIsDisplayed()
        compose.onNodeWithText("25%", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("75%", useUnmergedTree = true).assertIsDisplayed()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Qui, 10/12").assertIsDisplayed()
        compose.onNodeWithText("30 dias").assertIsSelected()
        assertEquals("the history itself stays open", 0, left)
    }

    @Test fun `today shows its split at once`() {
        open()
        compose.onNodeWithText("Hoje").performClick()
        compose.onNodeWithText("25%", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    }
}
