package dev.focus.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Opened without the accessibility service, the app starts on Ajustes. */
@RunWith(RobolectricTestRunner::class)
@Config(application = FakeFocusApp::class, qualifiers = "w384dp-h832dp-450dpi")
class VersionLineTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    // Expected test: focus-screens/T15
    @Test fun `Ajustes ends with the version of this build`() {
        compose.onNodeWithText("Versão ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})").assertIsDisplayed()
    }
}
