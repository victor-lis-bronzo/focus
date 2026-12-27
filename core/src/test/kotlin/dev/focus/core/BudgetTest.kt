package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.Instant

class BudgetTest {
    private val rules = RuleSet(programStart = DAY)
    private val youtube = Budget(ZONE) { BudgetLimits.youtube(rules, it) }
    private val friends = Budget(ZONE) { BudgetLimits.friends(rules) }

    private fun video(start: Instant, length: Duration) = UsageSegment(UsageKind.YOUTUBE_VIDEO, start, length.seconds)
    private fun story(start: Instant, length: Duration) = UsageSegment(UsageKind.FRIENDS_MEDIA, start, length.seconds)

    @Test fun `a fresh day offers one time of twenty minutes`() {
        val status = youtube.status(emptyList(), at("09:00"))
        assertEquals(20 * 60L, status.availableSeconds)
        assertEquals(90 * 60L, status.dayLimitSeconds)
        assertEquals(30 * 60L, status.reservedSeconds)
        assertNull(status.reason)
        assertNull(status.nextAt)
    }

    // Expected test: time-budget/T1
    @Test fun `twenty minutes in a row start a sixty minute pause`() {
        val used = listOf(video(at("09:00"), minutes(20)))
        val status = youtube.status(used, at("09:20"))
        assertEquals(LimitReason.PAUSE, status.reason)
        assertEquals(at("10:20"), status.nextAt)
        assertEquals(LimitReason.PAUSE, youtube.status(used, at("10:19:59")).reason)
        assertEquals(20 * 60L, youtube.status(used, at("10:20")).availableSeconds)
    }

    // Expected test: time-budget/T11
    @Test fun `leaving for a few minutes does not restart the time`() {
        val used = listOf(video(at("09:00"), minutes(12)), video(at("09:30"), minutes(5)))
        assertEquals(3 * 60L, youtube.status(used, at("09:40")).availableSeconds)
    }

    // Expected test: time-budget/T2
    @Test fun `one third stays reserved until six in the evening`() {
        val used = listOf("08:00", "10:00", "12:00").map { video(at(it), minutes(20)) }
        val before = youtube.status(used, at("17:59:59"))
        assertEquals(LimitReason.RESERVED, before.reason)
        assertEquals(at("18:00"), before.nextAt)
        val after = youtube.status(used, at("18:00"))
        assertEquals(20 * 60L, after.availableSeconds)
        assertEquals(0L, after.reservedSeconds)
    }

    // Expected test: time-budget/T3
    @Test fun `ninety minutes end the day`() {
        val used = listOf("08:00", "10:00", "12:00", "18:00").map { video(at(it), minutes(20)) } + video(at("20:00"), minutes(10))
        val status = youtube.status(used, at("21:30"))
        assertEquals(LimitReason.DAY, status.reason)
        assertEquals(at("00:00", DAY.plusDays(1)), status.nextAt)
    }

    // Expected test: time-budget/T3
    @Test fun `unused time does not carry over to the next day`() {
        val tomorrow = youtube.status(listOf(video(at("09:00"), minutes(5))), at("09:00", DAY.plusDays(1)))
        assertEquals(0L, tomorrow.usedTodaySeconds)
        assertEquals(90 * 60L, tomorrow.dayLimitSeconds)
        assertEquals(20 * 60L, tomorrow.availableSeconds)
    }

    @Test fun `use across midnight is split between the days but the time goes on`() {
        val used = listOf(video(at("23:50"), minutes(20)))
        val status = youtube.status(used, at("00:10", DAY.plusDays(1)))
        assertEquals(10 * 60L, status.usedTodaySeconds)
        assertEquals(LimitReason.PAUSE, status.reason)
        assertEquals(at("01:10", DAY.plusDays(1)), status.nextAt)
    }

    // Expected test: time-budget/T5
    @Test fun `stories and sent Reels have five minutes per time and ten per day`() {
        val first = listOf(story(at("09:00"), minutes(5)))
        assertEquals(LimitReason.PAUSE, friends.status(first, at("09:05")).reason)
        assertEquals(at("10:05"), friends.status(first, at("09:05")).nextAt)
        val second = first + story(at("11:00"), minutes(5))
        val status = friends.status(second, at("13:00"))
        assertEquals(LimitReason.DAY, status.reason)
        assertEquals(at("00:00", DAY.plusDays(1)), status.nextAt)
    }

    @Test fun `a day of zero minutes never opens`() {
        val none = Budget(ZONE) { BudgetLimits(0, 0, minutes(60), 0) }.status(emptyList(), at("09:00"))
        assertEquals(LimitReason.DAY, none.reason)
        assertNull(none.nextAt)
    }

    @Test fun `the reserve is a third of the day in force`() {
        val later = youtube.status(emptyList(), at("09:00", DAY.plusWeeks(1)))
        assertEquals(75 * 60L, later.dayLimitSeconds)
        assertEquals(25 * 60L, later.reservedSeconds)
    }
}
