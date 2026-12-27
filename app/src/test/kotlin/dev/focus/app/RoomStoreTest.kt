package dev.focus.app

import dev.focus.app.data.RoomStore
import dev.focus.core.AppLimit
import dev.focus.core.Attempt
import dev.focus.core.AttemptOutcome
import dev.focus.core.ChangeResult
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.ChosenUsage
import dev.focus.core.ClockReading
import dev.focus.core.RuleBook
import dev.focus.core.RuleKey
import dev.focus.core.Screen
import dev.focus.core.TargetApp
import dev.focus.core.UsageKind
import dev.focus.core.UsageSegment
import dev.focus.core.WakeState
import dev.focus.core.chosenApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
class RoomStoreTest {
    // Expected test: local-database/T2
    @Test fun `everything is still there after the app closes`() {
        val first = openDatabase("restart.db")
        val store = roomStore(first)
        val attempt = store.addAttempt(Attempt(at("09:00"), Screen.INSTAGRAM_FEED, AttemptOutcome.PENDING))
        store.resolveAttempt(attempt, AttemptOutcome.LEFT, 7)
        val usage = store.addUsage(UsageSegment(UsageKind.YOUTUBE_VIDEO, at("10:00"), 0))
        store.setUsageSeconds(usage, 90)
        store.saveWakeState(WakeState(at("08:30"), at("07:00")))
        val book = RuleBook(store)
        book.change(RuleKey.YOUTUBE_PER_TIME, 15, at("11:00"), DAY)
        val request = (book.change(RuleKey.YOUTUBE_DAILY, 120, at("11:00"), DAY) as ChangeResult.Waiting).request
        first.close()

        val again = RoomStore(openDatabase("restart.db")).apply { start(DAY.plusDays(3)) }
        assertEquals("the first day never moves", DAY, again.rules().programStart)
        assertEquals(15, again.rules()[RuleKey.YOUTUBE_PER_TIME])
        assertEquals(listOf(request), again.requests())
        assertEquals(WakeState(at("08:30"), at("07:00")), again.wakeState())
        val kept = again.attempts(at("00:00"), at("23:59")).single()
        assertEquals(AttemptOutcome.LEFT to 7, kept.outcome to kept.waitedSeconds)
        assertEquals(90L, again.usage(at("00:00"), at("23:59")).single().seconds)
    }

    @Test fun `a chosen app keeps its limit, name and use after the app closes`() {
        val game = ChosenApp("com.game", "Jogo")
        val first = openDatabase("chosen.db")
        roomStore(first).apply {
            RuleBook(this).limit(game, 30, true, at("09:00"), DAY)
            RuleBook(this).change(AppLimit(game), AppLimit.NONE, at("09:00"), DAY)
            addAttempt(Attempt(at("09:00"), ChosenPlace(game), AttemptOutcome.LEFT, 5))
            addUsage(UsageSegment(ChosenUsage(game), at("10:00"), 90))
        }
        first.close()

        val again = RoomStore(openDatabase("chosen.db")).apply { start(DAY) }
        assertEquals(30, again.rules()[AppLimit(game)])
        assertEquals("Jogo", again.rules().chosenApps().values.single().label)
        assertEquals("Jogo", (again.requests().single().key as AppLimit).app.label)
        assertEquals(ChosenPlace(game), again.attempts(at("00:00"), at("23:59")).single().screen)
        assertEquals("Jogo", (again.usage(at("00:00"), at("23:59")).single().kind as ChosenUsage).app.label)
    }

    @Test fun `use that crosses the start of the interval is found`() {
        val store = roomStore()
        store.addUsage(UsageSegment(UsageKind.YOUTUBE_VIDEO, at("09:00"), 600))
        assertEquals(1, store.usage(at("09:05"), at("09:30")).size)
        assertEquals(0, store.usage(at("09:11"), at("09:30")).size)
    }

    // Expected test: local-database/T3
    @Test fun `the clock survives a restart of the app and of the phone`() {
        val store = roomStore()
        val start = at("14:00").toEpochMilli()
        var reading = ClockReading(start, 10_000, 1, ZONE)
        PhoneClock(store) { reading }.now()
        // The date is moved a day ahead with the app closed, in the same boot.
        reading = ClockReading(start + 86_400_000, 70_000, 1, ZoneId.of("Asia/Tokyo"))
        val state = PhoneClock(store) { reading }.now()
        assertEquals(start + 60_000, state.trustedMillis)
        assertEquals(ZONE, state.zone)
        reading = ClockReading(start + 86_400_000 + 60_000, 1_000, 2, ZONE)
        assertEquals(start + 120_000, PhoneClock(store) { reading }.now().trustedMillis)
    }

    // Expected test: screen-detection/T6
    @Test fun `an unknown screen is reported once per version`() {
        val store = roomStore()
        assertTrue(store.recordUnknown(TargetApp.INSTAGRAM, "459.1", at("09:00")))
        assertFalse(store.recordUnknown(TargetApp.INSTAGRAM, "459.1", at("10:00")))
        assertTrue(store.recordUnknown(TargetApp.INSTAGRAM, "460.0", at("11:00")))
    }

    @Test fun `capture mode starts turned off`() = assertFalse(roomStore().captureEnabled)
}
