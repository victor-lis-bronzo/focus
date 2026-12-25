package dev.focus.core

import dev.focus.core.LandingSkip.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LandingSkipTest {
    private val clock = FakeClock(at("09:00"))
    private val skip = LandingSkip().apply { start(TargetApp.INSTAGRAM, clock.now) }
    private val reels = Foreground.Target(Screen.INSTAGRAM_REELS)

    private fun next(foreground: Foreground, covered: Boolean = false) = skip.next(foreground, covered, clock.now)

    @Test fun `an instant without the app in front does not give up on direct`() {
        for (between in listOf(Foreground.Interruption, Foreground.Other, Foreground.Cover)) {
            skip.start(TargetApp.INSTAGRAM, clock.now)
            assertEquals("$between", Step.WAIT, next(between))
            clock.pass(seconds(1))
            assertEquals("$between", Step.BUTTON, next(reels))
        }
    }

    @Test fun `the same holds for YouTube and search`() {
        skip.start(TargetApp.YOUTUBE, clock.now)
        next(Foreground.Interruption)
        assertEquals(Step.BUTTON, next(Foreground.Target(Screen.YOUTUBE_SHORTS)))
    }

    @Test fun `the link comes after two tries of the button, once`() {
        assertEquals(listOf(Step.BUTTON, Step.BUTTON, Step.LINK), List(3) { next(reels) })
        assertFalse(skip.pending)
        assertEquals(Step.WAIT, next(reels))
    }

    @Test fun `a screen still loading is waited for`() {
        assertEquals(Step.WAIT, next(Foreground.Target(Screen.INSTAGRAM_UNKNOWN)))
        assertEquals(Step.BUTTON, next(reels))
    }

    @Test fun `it ends on an allowed screen, another limited app, a block or the phone home`() {
        val ends = listOf(
            Foreground.Target(Screen.INSTAGRAM_DIRECT) to false,
            Foreground.Target(Screen.INSTAGRAM_FEED) to false,
            Foreground.Target(Screen.YOUTUBE_HOME) to false,
            reels to true,
            Foreground.Launcher to false,
        )
        for ((foreground, covered) in ends) {
            skip.start(TargetApp.INSTAGRAM, clock.now)
            assertEquals("$foreground", Step.WAIT, next(foreground, covered))
            assertFalse("$foreground", skip.pending)
        }
    }

    @Test fun `it does not outlive the time to leave the blocked screen`() {
        next(Foreground.Other)
        clock.pass(FocusEngine.LANDING_GRACE.minusMillis(1))
        next(Foreground.Other)
        assertTrue(skip.pending)
        clock.pass(seconds(1))
        assertEquals(Step.WAIT, next(reels))
        assertFalse(skip.pending)
    }
}
