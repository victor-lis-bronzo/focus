package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/** Hours when social media is fully blocked, plus a stretch after waking. The later end wins. */
class SleepWindow(
    private val start: LocalTime,
    private val end: LocalTime,
    private val afterWaking: Duration,
    private val zone: ZoneId,
) {
    constructor(rules: RuleSet, zone: ZoneId) : this(
        start = LocalTime.MIN.plusMinutes(rules[RuleKey.SLEEP_START].toLong()),
        end = LocalTime.MIN.plusMinutes(rules[RuleKey.SLEEP_END].toLong()),
        afterWaking = Duration.ofMinutes(rules[RuleKey.WAKE_BLOCK].toLong()),
        zone = zone,
    )

    /** End of the block in force at [now], or null when there is none. */
    fun blockedUntil(now: Instant, wokeAt: Instant?): Instant? {
        val night = nightEnd(now)
        val waking = wokeAt?.takeIf { it <= now }?.plus(afterWaking)?.takeIf { it > now }
        val until = listOfNotNull(night, waking).maxOrNull() ?: return null
        // Waking late in the evening can run into the next night.
        return nightEnd(until) ?: until
    }

    fun isNight(now: Instant) = nightEnd(now) != null

    private fun nightEnd(at: Instant): Instant? {
        val local = at.atZone(zone)
        val time = local.toLocalTime()
        val crossesMidnight = start > end
        val inside = if (crossesMidnight) time >= start || time < end else time >= start && time < end
        if (!inside) return null
        val endDay = if (crossesMidnight && time >= start) local.toLocalDate().plusDays(1) else local.toLocalDate()
        return endDay.atTime(end).atZone(zone).toInstant()
    }
}

/** Waking is the first unlock after at least four hours without use. Alarms do not unlock, so they do not count. */
data class WakeState(val lastUse: Instant? = null, val wokeAt: Instant? = null) {
    fun used(now: Instant) = copy(lastUse = now)

    fun unlocked(now: Instant): WakeState {
        val woke = lastUse != null && Duration.between(lastUse, now) >= SLEEP_GAP
        return WakeState(lastUse = now, wokeAt = if (woke) now else wokeAt)
    }

    companion object {
        val SLEEP_GAP: Duration = Duration.ofHours(4)
    }
}
