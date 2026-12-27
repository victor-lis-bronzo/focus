package dev.focus.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import dev.focus.app.block.BlockingActivity
import dev.focus.core.AttemptOutcome
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.ClockReading
import dev.focus.core.Cover
import dev.focus.core.Detector
import dev.focus.core.Foreground
import dev.focus.core.LimitReason
import dev.focus.core.Screen
import dev.focus.core.TargetApp
import dev.focus.core.UiNode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.robolectric.Robolectric
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant

/** Simulated structure, detector, rules, Room and the blocking screen, together. Only Android's events are missing. */
class FakeFocusApp : FocusApp() {
    var elapsed = 0L
    override fun createFocus() = Focus(
        db = lazy { openDatabase() },
        handler = mainHandler,
        readClock = { ClockReading(at("09:00").toEpochMilli() + elapsed, 1_000 + elapsed, 1, ZONE) },
        captureDir = File(cacheDir, "captures"),
    )
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = FakeFocusApp::class, qualifiers = "w390dp-h844dp-xhdpi")
class BlockingFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<FakeFocusApp>()
    private val focus get() = app.focus
    private val detector = Detector()
    private var scenario: ActivityScenario<BlockingActivity>? = null

    private val feed = tree("feed_tab", selected = true)
    private val direct = tree("message_list")
    private val story = tree("reel_viewer_root")
    private val reel = tree("clips_viewer_view_pager")

    private fun tree(id: String, selected: Boolean = false) = 
        UiNode(width = 100, height = 200, children = listOf(UiNode(id = id, selected = selected, width = 100, height = 200)))

    @Before fun connect() {
        focus.onUserChoice = { choice ->
            val now = focus.time().now
            if (choice == Focus.Choice.ENTER) focus.engine.enter(now) else focus.engine.leave(now)
            focus.publishCover()
        }
    }

    @After fun close() { scenario?.close() }

    private fun appShows(tree: UiNode) = report(Foreground.Target(detector.detect(TargetApp.INSTAGRAM, tree)))

    private fun report(foreground: Foreground) {
        val time = focus.time()
        focus.engine.show(foreground, time.now, time.zone)
        focus.publishCover()
    }

    private fun pass(seconds: Long) { app.elapsed += seconds * 1_000 }

    private fun cover() {
        scenario?.close()
        scenario = ActivityScenario.launch(BlockingActivity::class.java)
        report(Foreground.Cover)
    }

    private fun attempts() = focus.store.attempts(Instant.EPOCH, at("23:59"))

    // Expected test: focus-screens/T2
    @Test fun `opening Instagram waits, then lets the user choose`() {
        appShows(feed)
        cover()
        compose.onNodeWithContentDescription("1ª vez hoje").assertIsDisplayed()
        compose.onAllNodesWithText("Sair").assertCountEquals(0)
        compose.onAllNodesWithText("Entrar mesmo assim").assertCountEquals(0)
        scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        assertTrue("back does not close it", focus.cover.value is Cover.Attempt)

        pass(5)
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Sair").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Entrar mesmo assim").performClick()
        compose.waitForIdle()
        assertNull(focus.cover.value)
        assertEquals(AttemptOutcome.ENTERED, attempts().single().outcome)
    }

    @Test fun `a sent Reel spends time and moving on is blocked with only one way out`() {
        appShows(direct)
        pass(5)
        focus.engine.enter(focus.time().now)
        appShows(direct)
        appShows(reel)
        assertNull(focus.engine.cover)
        pass(60)
        detector.scrolled("clips_viewer_view_pager", 1)
        appShows(reel)
        assertEquals(Cover.Never(Screen.INSTAGRAM_REELS, 1), focus.cover.value)
        cover()
        compose.onNodeWithText("Aqui não tem entrada.").assertIsDisplayed()
        compose.onAllNodesWithText("Entrar mesmo assim").assertCountEquals(0)
        compose.onNodeWithText("Sair").performClick()
        compose.waitForIdle()
        assertNull(focus.cover.value)
        assertEquals(listOf(AttemptOutcome.ENTERED, AttemptOutcome.BLOCKED), attempts().map { it.outcome })
    }

    @Test fun `five minutes of stories end in the pause screen`() {
        appShows(direct)
        pass(5)
        focus.engine.enter(focus.time().now)
        appShows(story)
        pass(300)
        appShows(story)
        assertEquals(LimitReason.PAUSE, (focus.cover.value as Cover.Limit).reason)
        cover()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Agora é pausa.").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Você usou um bloco inteiro. O próximo abre às 10h05.").assertIsDisplayed()
    }

    @Test fun `a chosen app asks before opening and closes at its limit`() {
        val game = ChosenApp("com.game", "Free Fire")
        val time = focus.time()
        focus.ruleBook.limit(game, 15, true, time.now, DAY)
        report(Foreground.Target(ChosenPlace(game)))
        cover()
        compose.onNodeWithContentDescription("1ª vez hoje").assertIsDisplayed()
        pass(5)
        focus.engine.enter(focus.time().now)
        report(Foreground.Target(ChosenPlace(game)))
        assertNull(focus.cover.value)
        pass(15 * 60)
        report(Foreground.Target(ChosenPlace(game)))
        cover()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Limite do Free Fire").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Acabou por hoje.").assertIsDisplayed()
        compose.onNodeWithText("Sair").assertIsDisplayed()
    }

    @Test fun `one cover replacing another keeps counting as a cover`() {
        appShows(feed)
        val old = Robolectric.buildActivity(BlockingActivity::class.java).setup()
        val new = Robolectric.buildActivity(BlockingActivity::class.java).setup()
        // Android stops the old one only after the new one has started.
        old.pause().stop()
        assertTrue(BlockingActivity.showing)
        new.pause().stop()
        assertFalse(BlockingActivity.showing)
    }

    @Test fun `at night only the sleep screen appears`() {
        app.elapsed = 14 * 3_600_000L + 42 * 60_000
        appShows(direct)
        cover()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Agora são 23h42").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Só depois das 8h").assertIsDisplayed()
        compose.onAllNodesWithText("Entrar mesmo assim").assertCountEquals(0)
    }
}
