package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ChangeRequestsTest {
    private val store = MemoryStore()
    private val book = RuleBook(store)
    private val clock = FakeClock(at("14:14"))
    private val today get() = clock.now.atZone(ZONE).toLocalDate()

    private fun change(key: RuleKey, value: Int) = book.change(key, value, clock.now, today)
    private fun confirm(id: Long) = book.confirm(id, clock.now, today)
    private fun youtube() = store.rules().effective(RuleKey.YOUTUBE_DAILY, today)
    private fun ask(value: Int) = (change(RuleKey.YOUTUBE_DAILY, value) as ChangeResult.Waiting).request

    // Expected test: change-delay/T1
    @Test fun `tightening applies at once`() {
        assertEquals(ChangeResult.Applied, change(RuleKey.YOUTUBE_DAILY, 60))
        assertEquals(60, youtube())
        assertTrue(book.waiting(clock.now).isEmpty())
    }

    // Expected test: change-delay/T2
    @Test fun `loosening waits twenty four hours and a second confirmation`() {
        val request = ask(120)
        assertEquals(at("14:14", DAY.plusDays(1)), request.confirmableAt)
        clock.pass(minutes(24 * 60 - 1))
        assertFalse(confirm(request.id))
        assertEquals(90, youtube())
        clock.pass(minutes(1))
        assertEquals("the wait alone changes nothing", 90, youtube())
        assertTrue(confirm(request.id))
        assertEquals(120, youtube())
        assertFalse("a request is used once", confirm(request.id))
    }

    // Expected test: change-delay/T4
    @Test fun `an unanswered request lapses`() {
        val request = ask(120)
        clock.pass(minutes(48 * 60))
        assertFalse(confirm(request.id))
        assertEquals(90, youtube())
        assertEquals(RequestStatus.EXPIRED, store.requests().single().status)
    }

    // Expected test: change-delay/T3
    @Test fun `a request can be cancelled at any time`() {
        val request = ask(120)
        book.cancel(request.id)
        clock.pass(minutes(24 * 60))
        assertFalse(confirm(request.id))
        assertEquals(RequestStatus.CANCELLED, store.requests().single().status)
    }

    // Expected test: change-delay/T7
    @Test fun `changing a request restarts the wait`() {
        val first = ask(105)
        clock.pass(minutes(20 * 60))
        val second = ask(120)
        clock.pass(minutes(5 * 60))
        assertFalse(confirm(first.id))
        assertFalse(confirm(second.id))
        clock.pass(minutes(19 * 60))
        assertTrue(confirm(second.id))
    }

    @Test fun `tightening drops a request for the same rule`() {
        ask(120)
        change(RuleKey.YOUTUBE_DAILY, 75)
        assertTrue(book.waiting(clock.now).isEmpty())
    }

    // Expected test: change-delay/T5
    @Test fun `changing the phone date does not shorten the wait`() {
        val start: Instant = clock.now
        var state = TrustedClock.advance(null, ClockReading(start.toEpochMilli(), 1_000, 1, ZONE))
        val request = (book.change(RuleKey.YOUTUBE_DAILY, 120, state.now, DAY) as ChangeResult.Waiting).request
        val twoDays = 48 * 3_600_000L
        // One minute later, the user moves the date two days ahead.
        state = TrustedClock.advance(state, ClockReading(start.toEpochMilli() + twoDays, 61_000, 1, ZONE))
        assertFalse(book.confirm(request.id, state.now, DAY))
        // And restarts the phone.
        state = TrustedClock.advance(state, ClockReading(start.toEpochMilli() + twoDays + 60_000, 5_000, 2, ZONE))
        assertFalse(book.confirm(request.id, state.now, DAY))
    }
}
