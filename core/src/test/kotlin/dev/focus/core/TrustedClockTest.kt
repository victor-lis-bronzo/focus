package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

class TrustedClockTest {
    private val start = at("14:00").toEpochMilli()
    private val hour = 3_600_000L
    private val first = TrustedClock.advance(null, ClockReading(start, 10_000, 1, ZONE))

    private fun reading(wall: Long, elapsed: Long, boot: Int = 1, zone: ZoneId = ZONE, network: Long? = null) =
        ClockReading(start + wall, 10_000 + elapsed, boot, zone, network?.let { start + it })

    @Test fun `follows the running clock`() {
        assertEquals(start + hour, TrustedClock.advance(first, reading(hour, hour)).trustedMillis)
    }

    @Test fun `ignores the date being moved forward or back`() {
        val ahead = TrustedClock.advance(first, reading(wall = 25 * hour, elapsed = hour))
        assertEquals(start + hour, ahead.trustedMillis)
        val back = TrustedClock.advance(ahead, reading(wall = -48 * hour, elapsed = 2 * hour))
        assertEquals(start + 2 * hour, back.trustedMillis)
    }

    // Expected test: time-budget/T7
    @Test fun `a new date does not refill the YouTube day`() {
        val used = listOf(UsageSegment(UsageKind.YOUTUBE_VIDEO, at("13:40"), 20 * 60))
        val budget = Budget(ZONE) { BudgetLimits.youtube(RuleSet(DAY), it) }
        val tomorrow = TrustedClock.advance(first, reading(wall = 24 * hour, elapsed = 60_000))
        assertEquals(LimitReason.PAUSE, budget.status(used, tomorrow.now).reason)
        assertEquals(20 * 60L, budget.status(used, tomorrow.now).usedTodaySeconds)
    }

    @Test fun `time with the phone off counts`() {
        val rebooted = TrustedClock.advance(first, ClockReading(start + 3 * hour, 5_000, 2, ZONE))
        assertEquals(start + 3 * hour, rebooted.trustedMillis)
    }

    @Test fun `a false date does not survive a reboot`() {
        val changed = TrustedClock.advance(first, reading(wall = 25 * hour, elapsed = hour))
        val rebooted = TrustedClock.advance(changed, ClockReading(start + 26 * hour, 5_000, 2, ZONE))
        assertEquals(start + 2 * hour, rebooted.trustedMillis)
    }

    @Test fun `never goes back after a reboot`() {
        val rebooted = TrustedClock.advance(first, ClockReading(start - 100 * hour, 5_000, 2, ZONE))
        assertEquals(start, rebooted.trustedMillis)
    }

    @Test fun `network time corrects a wrong start`() {
        assertEquals(start + 9 * hour, TrustedClock.advance(first, reading(0, 0, network = 9 * hour)).trustedMillis)
        assertEquals("small differences are left alone", start, TrustedClock.advance(first, reading(0, 0, network = 5_000)).trustedMillis)
    }

    // Expected test: time-budget/T7
    @Test fun `a new time zone is adopted after a day`() {
        val tokyo = ZoneId.of("Asia/Tokyo")
        val arrived = TrustedClock.advance(first, reading(hour, hour, zone = tokyo))
        assertEquals(ZONE, arrived.zone)
        assertEquals(ZONE, TrustedClock.advance(arrived, reading(24 * hour, 24 * hour, zone = tokyo)).zone)
        assertEquals(tokyo, TrustedClock.advance(arrived, reading(25 * hour, 25 * hour, zone = tokyo)).zone)
    }

    // Expected test: time-budget/T7
    @Test fun `a new time zone does not refill the YouTube day`() {
        val used = listOf(UsageSegment(UsageKind.YOUTUBE_VIDEO, at("13:40"), 20 * 60))
        val arrived = TrustedClock.advance(first, reading(60_000, 60_000, zone = ZoneId.of("Pacific/Kiritimati")))
        val status = Budget(arrived.zone) { BudgetLimits.youtube(RuleSet(DAY), it) }.status(used, arrived.now)
        assertEquals(20 * 60L, status.usedTodaySeconds)
        assertEquals(LimitReason.PAUSE, status.reason)
    }

    @Test fun `going back to the old zone cancels the change`() {
        val away = TrustedClock.advance(first, reading(hour, hour, zone = ZoneId.of("Asia/Tokyo")))
        val home = TrustedClock.advance(away, reading(2 * hour, 2 * hour))
        assertEquals(null, home.candidateZone)
    }
}
