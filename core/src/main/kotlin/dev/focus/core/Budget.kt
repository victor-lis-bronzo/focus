package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Use of the apps Focus knows from inside. Only the first two have limits. */
enum class UsageKind : Usage {
    YOUTUBE_VIDEO, FRIENDS_MEDIA, APP_INSTAGRAM, APP_YOUTUBE;

    override val key get() = name
}

/** An uninterrupted stretch of use. */
data class UsageSegment(val kind: Usage, val start: Instant, val seconds: Long, val id: Long = 0) {
    val end: Instant get() = start.plusSeconds(seconds)

    fun secondsWithin(from: Instant, to: Instant): Long {
        val a = maxOf(start, from)
        val b = minOf(end, to)
        return if (b > a) Duration.between(a, b).seconds else 0
    }
}

enum class LimitReason { PAUSE, RESERVED, DAY }

data class BudgetLimits(
    val daySeconds: Long,
    val perTimeSeconds: Long,
    val pause: Duration,
    /** Part of the day that cannot be touched before [RESERVE_ENDS]. */
    val reservedSeconds: Long,
) {
    companion object {
        val RESERVE_ENDS: LocalTime = LocalTime.of(18, 0)

        fun youtube(rules: RuleSet, today: LocalDate): BudgetLimits {
            val day = rules.effective(RuleKey.YOUTUBE_DAILY, today) * 60L
            return BudgetLimits(
                daySeconds = day,
                perTimeSeconds = rules[RuleKey.YOUTUBE_PER_TIME] * 60L,
                pause = Duration.ofMinutes(rules[RuleKey.YOUTUBE_PAUSE].toLong()),
                reservedSeconds = day / 3,
            )
        }

        fun friends(rules: RuleSet) = BudgetLimits(
            daySeconds = rules[RuleKey.FRIENDS_DAILY] * 60L,
            perTimeSeconds = rules[RuleKey.FRIENDS_PER_TIME] * 60L,
            pause = Duration.ofMinutes(rules[RuleKey.FRIENDS_PAUSE].toLong()),
            reservedSeconds = 0,
        )

        /** Only a daily limit: a pause would cut a film in the middle. */
        fun chosen(rules: RuleSet, app: ChosenApp) = BudgetLimits(
            daySeconds = rules[AppLimit(app)].coerceAtLeast(0) * 60L,
            perTimeSeconds = Duration.ofDays(1).seconds,
            pause = Duration.ZERO,
            reservedSeconds = 0,
        )
    }
}

data class BudgetStatus(
    val usedTodaySeconds: Long,
    val dayLimitSeconds: Long,
    /** Still held back at this moment; zero from 18:00 on. */
    val reservedSeconds: Long,
    /** What can be used right now without stopping. */
    val availableSeconds: Long,
    val reason: LimitReason?,
    /** When use is possible again; null if it is possible now or never will be. */
    val nextAt: Instant?,
)

/**
 * Limits of one budget. A "time" is every stretch of use separated by less than the pause, so leaving
 * the app for a few minutes neither restarts nor escapes the per-time limit.
 */
class Budget(
    private val zone: ZoneId,
    private val limitsOn: (LocalDate) -> BudgetLimits,
) {
    fun status(segments: List<UsageSegment>, now: Instant): BudgetStatus {
        val today = now.atZone(zone).toLocalDate()
        val limits = limitsOn(today)
        val left = left(segments, now)
        val reason = when {
            left.available > 0 -> null
            left.day <= 0 -> LimitReason.DAY
            left.beforeReserve <= 0 -> LimitReason.RESERVED
            else -> LimitReason.PAUSE
        }
        return BudgetStatus(
            usedTodaySeconds = usedOn(today, segments),
            dayLimitSeconds = limits.daySeconds,
            reservedSeconds = reservedAt(now, limits),
            availableSeconds = left.available,
            reason = reason,
            nextAt = if (reason == null) null else nextOpening(segments, now),
        )
    }

    private class Left(val day: Long, val beforeReserve: Long, val perTime: Long) {
        val available = minOf(beforeReserve, perTime).coerceAtLeast(0)
    }

    private fun left(segments: List<UsageSegment>, at: Instant): Left {
        val today = at.atZone(zone).toLocalDate()
        val limits = limitsOn(today)
        val day = limits.daySeconds - usedOn(today, segments)
        return Left(
            day = day,
            beforeReserve = day - reservedAt(at, limits),
            perTime = limits.perTimeSeconds - usedThisTime(segments, at, limits.pause),
        )
    }

    private fun reservedAt(at: Instant, limits: BudgetLimits): Long =
        if (at.atZone(zone).toLocalTime() < BudgetLimits.RESERVE_ENDS) limits.reservedSeconds else 0

    private fun usedOn(day: LocalDate, segments: List<UsageSegment>): Long {
        val from = day.atStartOfDay(zone).toInstant()
        val to = day.plusDays(1).atStartOfDay(zone).toInstant()
        return segments.sumOf { it.secondsWithin(from, to) }
    }

    private fun usedThisTime(segments: List<UsageSegment>, at: Instant, pause: Duration): Long {
        var used = 0L
        var next = at
        for (segment in segments.filter { it.seconds > 0 }.sortedByDescending { it.start }) {
            if (Duration.between(segment.end, next) >= pause) break
            used += segment.seconds
            next = segment.start
        }
        return used
    }

    private fun nextOpening(segments: List<UsageSegment>, now: Instant): Instant? {
        val today = now.atZone(zone).toLocalDate()
        val lastEnd = segments.filter { it.seconds > 0 }.maxOfOrNull { it.end }
        val candidates = listOfNotNull(
            lastEnd?.plus(limitsOn(today).pause),
            today.atTime(BudgetLimits.RESERVE_ENDS).atZone(zone).toInstant(),
            today.plusDays(1).atStartOfDay(zone).toInstant(),
            lastEnd?.plus(limitsOn(today.plusDays(1)).pause),
        )
        return candidates.filter { it > now }.sorted().firstOrNull { left(segments, it).available > 0 }
    }
}
