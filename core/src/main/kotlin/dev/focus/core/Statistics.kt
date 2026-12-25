package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Reference time per day without Focus, used for comparison. */
object Baseline {
    val instagram: Duration = Duration.ofMinutes(140)
    val youtube: Duration = Duration.ofMinutes(169)
    val total: Duration = instagram + youtube
}

data class DayStats(
    val day: LocalDate,
    val instagramSeconds: Long,
    val youtubeSeconds: Long,
    val instagram: AttemptCount,
    val youtube: AttemptCount,
    /** Times a target with no entry was opened: Reels, feed, TikTok, sleep, spent limit. */
    val blocked: Int,
) {
    val totalSeconds get() = instagramSeconds + youtubeSeconds
    val attempts get() = instagram + youtube
}

data class AttemptCount(val left: Int, val entered: Int) {
    val total get() = left + entered
    operator fun plus(other: AttemptCount) = AttemptCount(left + other.left, entered + other.entered)
}

data class TodayStats(
    val today: DayStats,
    /** Seven days, oldest first, today last. */
    val week: List<DayStats>,
    val youtube: BudgetStatus,
    val friends: BudgetStatus,
    /** When YouTube opens again, sleep included; null if it is open now. */
    val youtubeNextAt: Instant?,
)

class Statistics(private val store: FocusStore, private val zone: ZoneId) {

    fun days(count: Int, now: Instant): List<DayStats> {
        val today = now.atZone(zone).toLocalDate()
        val first = today.minusDays(count - 1L)
        val from = first.atStartOfDay(zone).toInstant()
        val to = today.plusDays(1).atStartOfDay(zone).toInstant()
        val usage = store.usage(from, to)
        val attempts = store.attempts(from, to).groupBy { it.at.atZone(zone).toLocalDate() }
        return (0 until count).map { index ->
            val day = first.plusDays(index.toLong())
            val dayStart = day.atStartOfDay(zone).toInstant()
            val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant()
            val ofDay = attempts[day].orEmpty()
            fun seconds(kind: UsageKind) = usage.filter { it.kind == kind }.sumOf { it.secondsWithin(dayStart, dayEnd) }
            fun count(app: TargetApp) = AttemptCount(
                left = ofDay.count { it.screen.app == app && it.outcome == AttemptOutcome.LEFT },
                entered = ofDay.count { it.screen.app == app && it.outcome == AttemptOutcome.ENTERED },
            )
            DayStats(
                day = day,
                instagramSeconds = seconds(UsageKind.APP_INSTAGRAM),
                youtubeSeconds = seconds(UsageKind.APP_YOUTUBE),
                instagram = count(TargetApp.INSTAGRAM),
                youtube = count(TargetApp.YOUTUBE),
                blocked = ofDay.count { it.outcome == AttemptOutcome.BLOCKED },
            )
        }
    }

    fun today(now: Instant): TodayStats {
        val rules = store.rules()
        val usage = store.usage(now.minus(Duration.ofHours(48)), now)
        val youtube = Budget(zone) { BudgetLimits.youtube(rules, it) }
            .status(usage.filter { it.kind == UsageKind.YOUTUBE_VIDEO }, now)
        val friends = Budget(zone) { BudgetLimits.friends(rules) }
            .status(usage.filter { it.kind == UsageKind.FRIENDS_MEDIA }, now)
        val sleep = SleepWindow(rules, zone)
        val wokeAt = store.wakeState().wokeAt
        val opensAt = youtube.nextAt ?: now
        val nextAt = sleep.blockedUntil(opensAt, wokeAt) ?: youtube.nextAt
        val week = days(7, now)
        return TodayStats(week.last(), week, youtube, friends, nextAt)
    }
}
