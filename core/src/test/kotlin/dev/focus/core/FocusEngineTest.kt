package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusEngineTest {
    private val store = MemoryStore()
    private val clock = FakeClock(at("09:00"))
    private var engine = FocusEngine(store)

    private fun show(screen: Screen) = engine.show(Foreground.Target(screen), clock.now, ZONE)
    private fun show(foreground: Foreground) = engine.show(foreground, clock.now, ZONE)
    private fun leave() = engine.leave(clock.now)
    private fun attempt() = engine.cover as Cover.Attempt

    /** Uses the app second by second, as the service does. */
    private fun use(minutes: Long): List<Effect> = (1..minutes * 60).flatMap {
        clock.pass(seconds(1))
        engine.tick(clock.now, ZONE)
    }

    private fun waitAndEnter(): List<Effect> {
        show(Foreground.Cover)
        clock.pass(seconds(attempt().waitSeconds.toLong()))
        return engine.enter(clock.now)
    }

    private fun open(screen: Screen) {
        show(screen)
        waitAndEnter()
        show(screen)
    }

    private fun goHome() {
        show(Foreground.Launcher)
        clock.pass(minutes(2))
    }

    // Expected test: focus-screens/T13
    @Test fun `the wait grows five seconds per attempt up to sixty`() {
        assertEquals(listOf(5, 10, 15, 55, 60, 60, 60), listOf(1, 2, 3, 11, 12, 13, 200).map(::waitSeconds))
        val waits = (1..14).map {
            show(Screen.INSTAGRAM_DIRECT)
            attempt().waitSeconds.also { goHome() }
        }
        assertEquals((1..12).map { it * 5 } + listOf(60, 60), waits)
    }

    @Test fun `nothing gets past the attempt screen during the wait`() {
        show(Screen.INSTAGRAM_DIRECT)
        val before = engine.cover
        clock.pass(seconds(4))
        engine.enter(clock.now)
        assertTrue(leave().isEmpty())
        assertEquals(before, engine.cover)
        clock.pass(seconds(1))
        engine.enter(clock.now)
        assertNull(engine.cover)
        assertEquals(AttemptOutcome.ENTERED, store.allAttempts().single().outcome)
    }

    @Test fun `leaving goes home and is remembered`() {
        show(Screen.INSTAGRAM_DIRECT)
        clock.pass(seconds(8))
        assertEquals(listOf(Effect.GoHome), leave())
        show(Screen.INSTAGRAM_DIRECT)
        assertNull("the app still showing while it closes is not an attempt", engine.cover)
        goHome()
        show(Screen.INSTAGRAM_DIRECT)
        assertEquals(2, attempt().number)
        assertEquals(1, attempt().leftToday)
        assertEquals(8, store.allAttempts().first().waitedSeconds)
    }

    @Test fun `each app has its own count`() {
        show(Screen.INSTAGRAM_DIRECT)
        goHome()
        show(Screen.YOUTUBE_SEARCH)
        assertEquals(1, attempt().number)
    }

    // Expected test: focus-screens/T17
    @Test fun `a call during the wait is not a new attempt`() {
        show(Screen.INSTAGRAM_DIRECT)
        show(Foreground.Interruption)
        clock.pass(minutes(5))
        show(Screen.INSTAGRAM_DIRECT)
        assertEquals(1, attempt().number)
        assertEquals(1, store.allAttempts().size)
    }

    // Expected test: focus-screens/T17
    @Test fun `a call after entering does not ask again`() {
        open(Screen.INSTAGRAM_DIRECT)
        show(Foreground.Interruption)
        clock.pass(minutes(30))
        show(Screen.INSTAGRAM_DIRECT)
        assertNull(engine.cover)
    }

    // Expected test: focus-screens/T17
    @Test fun `a quick look at another app keeps the entry but a long one does not`() {
        open(Screen.INSTAGRAM_DIRECT)
        show(Foreground.Other)
        clock.pass(seconds(50))
        show(Screen.INSTAGRAM_DIRECT)
        assertNull(engine.cover)
        show(Foreground.Other)
        clock.pass(seconds(61))
        show(Screen.INSTAGRAM_DIRECT)
        assertEquals(2, attempt().number)
    }

    @Test fun `minutes without any event do not end the entry`() {
        open(Screen.YOUTUBE_VIDEO)
        clock.pass(minutes(10))
        show(Screen.YOUTUBE_VIDEO)
        assertNull(engine.cover)
        assertEquals(600L, store.allUsage().filter { it.kind == UsageKind.YOUTUBE_VIDEO }.sumOf { it.seconds })
    }

    // Expected test: focus-screens/T14
    @Test fun `counting starts again at midnight and survives a restart`() {
        store.saveRules(store.rules().with(RuleKey.SLEEP_START, 2 * 60, DAY))
        clock.now = at("23:58")
        show(Screen.INSTAGRAM_DIRECT)
        show(Foreground.Launcher)
        engine = FocusEngine(store)
        show(Screen.INSTAGRAM_DIRECT)
        assertEquals("a restart keeps the count", 2, attempt().number)
        show(Foreground.Launcher)
        clock.now = at("00:01", DAY.plusDays(1))
        show(Screen.INSTAGRAM_DIRECT)
        assertEquals(1, attempt().number)
    }

    // Expected test: blocking-rules/T1
    @Test fun `blocked screens only let the user out`() {
        listOf(Screen.INSTAGRAM_REELS, Screen.INSTAGRAM_EXPLORE).forEach { blocked ->
            open(Screen.INSTAGRAM_DIRECT)
            clock.pass(seconds(10))
            val effects = show(blocked)
            assertEquals(Cover.Never(blocked, 1), engine.cover)
            assertTrue(Effect.PauseMedia in effects)
            repeat(5) { clock.pass(seconds(1)); show(blocked) }
            assertEquals("one appearance counts once", 1, store.allAttempts().count { it.screen == blocked })
            assertTrue(engine.enter(clock.now).isEmpty())
            assertEquals(Cover.Never(blocked, 1), engine.cover)
            assertEquals(listOf(Effect.GoHome), leave())
            clock.pass(minutes(2))
        }
    }

    // Expected test: blocking-rules/T15
    @Test fun `blocked screens do not make the wait longer`() {
        open(Screen.INSTAGRAM_DIRECT)
        repeat(3) { show(Screen.INSTAGRAM_REELS); show(Screen.INSTAGRAM_DIRECT) }
        assertEquals(3, store.allAttempts().count { it.outcome == AttemptOutcome.BLOCKED })
        goHome()
        show(Screen.INSTAGRAM_DIRECT)
        assertEquals(2 to 10, attempt().number to attempt().waitSeconds)
    }

    // Expected test: blocking-rules/T5
    @Test fun `TikTok, Threads and sites never open`() {
        listOf(Screen.TIKTOK, Screen.THREADS, Screen.WEB_YOUTUBE, Screen.WEB_INSTAGRAM).forEach {
            show(it)
            assertEquals(Cover.Never(it, 1), engine.cover)
            goHome()
        }
    }

    // Expected test: blocking-rules/T2
    @Test fun `the home screens stay open after entering and count as time in the app`() {
        for ((screen, app) in listOf(Screen.INSTAGRAM_FEED to UsageKind.APP_INSTAGRAM, Screen.YOUTUBE_HOME to UsageKind.APP_YOUTUBE)) {
            show(screen)
            assertTrue("nowhere else to go", waitAndEnter().isEmpty())
            show(screen)
            use(10)
            assertNull("$screen", engine.cover)
            assertEquals(600L, store.allUsage().filter { it.kind == app }.sumOf { it.seconds })
            goHome()
        }
        assertTrue(store.allAttempts().none { it.outcome == AttemptOutcome.BLOCKED })
    }

    // Expected test: blocking-rules/T3
    @Test fun `opening Reels or Shorts from the home screen is blocked at once`() {
        listOf(Screen.INSTAGRAM_FEED to Screen.INSTAGRAM_REELS, Screen.YOUTUBE_HOME to Screen.YOUTUBE_SHORTS).forEach { (home, short) ->
            open(home)
            show(short)
            assertEquals(Cover.Never(short, 1), engine.cover)
            goHome()
        }
    }

    // Expected test: focus-screens/T18
    @Test fun `an app that reopens on Reels or Shorts still leads to direct or search`() {
        listOf(Screen.INSTAGRAM_REELS, Screen.INSTAGRAM_EXPLORE, Screen.YOUTUBE_SHORTS).forEach { screen ->
            show(screen)
            assertEquals(listOf(Effect.SkipLanding(screen.app)), waitAndEnter())
            assertTrue(show(screen).isEmpty())
            assertNull("time to leave $screen", engine.cover)
            clock.pass(seconds(6))
            show(screen)
            assertEquals(Cover.Never(screen, 1), engine.cover)
            goHome()
        }
    }

    @Test fun `the time to leave does not open other blocked screens`() {
        show(Screen.INSTAGRAM_EXPLORE)
        waitAndEnter()
        show(Screen.INSTAGRAM_REELS)
        assertEquals(Cover.Never(Screen.INSTAGRAM_REELS, 1), engine.cover)
    }

    // Expected test: time-budget/T6
    @Test fun `a video is warned two minutes before, then stopped`() {
        open(Screen.YOUTUBE_VIDEO)
        assertTrue(use(17).isEmpty())
        assertEquals(listOf(Effect.Warn(Screen.YOUTUBE_VIDEO, 120)), use(1))
        val last = use(2)
        assertEquals(listOf(Effect.PauseMedia), last)
        val limit = engine.cover as Cover.Limit
        assertEquals(LimitReason.PAUSE, limit.reason)
        assertEquals(clock.now.plus(minutes(60)), limit.nextAt)
        show(Foreground.Cover)
        clock.pass(minutes(60))
        engine.tick(clock.now, ZONE)
        assertNull("the block lifts by itself", engine.cover)
    }

    @Test fun `opening YouTube during the pause skips the wait`() {
        open(Screen.YOUTUBE_VIDEO)
        use(20)
        goHome()
        show(Screen.YOUTUBE_HOME)
        assertTrue(engine.cover is Cover.Limit)
    }

    // Expected test: time-budget/T5
    @Test fun `stories spend their time and direct does not`() {
        open(Screen.INSTAGRAM_DIRECT)
        use(30)
        assertNull(engine.cover)
        show(Screen.INSTAGRAM_STORY)
        use(3)
        show(Screen.INSTAGRAM_FRIEND_REEL)
        use(2)
        assertEquals(LimitReason.PAUSE, (engine.cover as Cover.Limit).reason)
        assertEquals(300L, store.allUsage().filter { it.kind == UsageKind.FRIENDS_MEDIA }.sumOf { it.seconds })
        assertEquals(35 * 60L, store.allUsage().filter { it.kind == UsageKind.APP_INSTAGRAM }.sumOf { it.seconds })
    }

    // Expected test: time-budget/T8
    @Test fun `use so far is kept when the service restarts`() {
        open(Screen.YOUTUBE_VIDEO)
        use(15)
        engine = FocusEngine(store)
        open(Screen.YOUTUBE_VIDEO)
        use(5)
        assertTrue(engine.cover is Cover.Limit)
    }

    // Expected test: blocking-rules/T14
    @Test fun `leaving a video pauses it`() {
        open(Screen.YOUTUBE_VIDEO)
        assertEquals(listOf(Effect.PauseMedia), show(Foreground.Launcher))
        open(Screen.YOUTUBE_VIDEO)
        assertEquals(listOf(Effect.PauseMedia), engine.screenOff(clock.now, ZONE))
    }

    // Expected test: sleep-window/T3
    @Test fun `sleep closes an app that is already open, direct included`() {
        clock.now = at("22:50")
        open(Screen.INSTAGRAM_DIRECT)
        use(9)
        assertNull(engine.cover)
        use(1)
        val asleep = engine.cover as Cover.Asleep
        assertEquals(at("08:00", DAY.plusDays(1)), asleep.until)
        show(Foreground.Cover)
        clock.now = at("08:00", DAY.plusDays(1))
        engine.tick(clock.now, ZONE)
        assertNull(engine.cover)
    }

    // Expected test: sleep-window/T4
    @Test fun `the hour after waking blocks everything social`() {
        store.saveWakeState(WakeState().used(at("02:00")).unlocked(at("10:30")))
        clock.now = at("10:45")
        listOf(Screen.INSTAGRAM_UNKNOWN, Screen.YOUTUBE_SEARCH, Screen.TIKTOK, Screen.WEB_THREADS).forEach {
            show(it)
            assertEquals(Cover.Asleep(it, at("11:30")), engine.cover)
            goHome()
        }
    }

    // Expected test: screen-detection/T4
    @Test fun `an unknown screen is allowed and reported`() {
        open(Screen.INSTAGRAM_UNKNOWN)
        assertNull(engine.cover)
        assertTrue(Effect.UnknownScreen(TargetApp.INSTAGRAM) in show(Screen.INSTAGRAM_UNKNOWN))
    }

    // Expected test: sleep-window/T8
    @Test fun `other apps are never covered`() {
        clock.now = at("23:30")
        show(Foreground.Other)
        assertNull(engine.cover)
        assertTrue(store.allAttempts().isEmpty())
    }

    // Expected test: focus-screens/T8
    @Test fun `statistics add up what happened`() {
        open(Screen.YOUTUBE_VIDEO)
        use(10)
        goHome()
        show(Screen.INSTAGRAM_DIRECT)
        goHome()
        val today = Statistics(store, ZONE).today(clock.now)
        assertEquals(600L, today.today.totalSeconds)
        assertEquals(AttemptCount(left = 1, entered = 1), today.today.attempts)
        assertEquals(600L, today.youtube.usedTodaySeconds)
        assertEquals(7, today.week.size)
        assertNull(today.youtubeNextAt)
    }

    private fun visit() = engine.visit(clock.now, ZONE)

    // Expected test: focus-screens/T11
    @Test fun `the visit counts from the entry and shows only over the app`() {
        show(Screen.YOUTUBE_SEARCH)
        assertNull("not during the wait", visit())
        waitAndEnter()
        show(Screen.YOUTUBE_SEARCH)
        assertEquals(Visit(TargetApp.YOUTUBE, 0, 0), visit())
        use(3)
        show(Screen.YOUTUBE_VIDEO)
        use(2)
        assertEquals("the same visit across screens", Visit(TargetApp.YOUTUBE, 300, 300), visit())
        show(Foreground.Launcher)
        assertNull(visit())
    }

    // Expected test: focus-screens/T19
    @Test fun `a new entry starts from zero but today does not`() {
        open(Screen.INSTAGRAM_DIRECT)
        use(4)
        goHome()
        open(Screen.INSTAGRAM_DIRECT)
        use(1)
        assertEquals(Visit(TargetApp.INSTAGRAM, 60, 300), visit())
    }

    // Expected test: focus-screens/T19
    @Test fun `a quick look at another app continues the visit without counting the time away`() {
        open(Screen.INSTAGRAM_DIRECT)
        use(1)
        show(Foreground.Other)
        assertNull(visit())
        clock.pass(seconds(50))
        show(Screen.INSTAGRAM_DIRECT)
        use(1)
        assertEquals(120L, visit()?.seconds)
    }

    @Test fun `a blocked screen hides the visit`() {
        open(Screen.INSTAGRAM_DIRECT)
        use(1)
        show(Screen.INSTAGRAM_REELS)
        assertTrue(engine.cover is Cover.Never)
        assertNull(visit())
    }

    @Test fun `a visit across midnight keeps counting and today starts again`() {
        // Sleep must not begin before the visit ends.
        store.saveRules(store.rules().with(RuleKey.SLEEP_START, 120, DAY))
        store.saveWakeState(WakeState(wokeAt = at("09:00"), lastUse = at("23:50")))
        clock.now = at("23:58")
        open(Screen.INSTAGRAM_DIRECT)
        val entered = clock.now
        use(5)
        val afterMidnight = java.time.Duration.between(at("00:00", DAY.plusDays(1)), clock.now).seconds
        assertEquals(Visit(TargetApp.INSTAGRAM, java.time.Duration.between(entered, clock.now).seconds, afterMidnight), visit())
    }
}
