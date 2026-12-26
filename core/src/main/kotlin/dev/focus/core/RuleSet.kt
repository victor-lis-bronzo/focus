package dev.focus.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val MINUTES_PER_DAY = 24 * 60

/**
 * Something the user can configure, stored as a whole number under [key].
 * [looseness] orders the values: a change to a looser value has to wait.
 */
sealed interface Rule {
    val key: String
    val default: Int
    val choices: List<Int>
    fun looseness(value: Int): Int
    fun isLooser(newValue: Int, than: Int) = looseness(newValue) > looseness(than)
}

enum class RuleKey(override val default: Int, override val choices: List<Int>, private val direction: Direction) : Rule {
    YOUTUBE_DAILY(90, (0..180 step 15).toList(), Direction.HIGHER_IS_LOOSER),
    YOUTUBE_PER_TIME(20, (5..60 step 5).toList(), Direction.HIGHER_IS_LOOSER),
    YOUTUBE_PAUSE(60, (15..180 step 15).toList(), Direction.LOWER_IS_LOOSER),
    YOUTUBE_WEEKLY_CUT(15, (0..45 step 5).toList(), Direction.LOWER_IS_LOOSER),
    FRIENDS_DAILY(10, (0..30 step 5).toList(), Direction.HIGHER_IS_LOOSER),
    FRIENDS_PER_TIME(5, (5..15 step 5).toList(), Direction.HIGHER_IS_LOOSER),
    FRIENDS_PAUSE(60, (15..180 step 15).toList(), Direction.LOWER_IS_LOOSER),

    /** Minutes after midnight. From 20:00 to 02:00, so it is compared counting from noon. */
    SLEEP_START(23 * 60, (20 * 60..26 * 60 step 30).map { it % MINUTES_PER_DAY }, Direction.LATER_IS_LOOSER),

    /** Minutes after midnight. */
    SLEEP_END(8 * 60, (5 * 60..11 * 60 step 30).toList(), Direction.LOWER_IS_LOOSER),
    WAKE_BLOCK(60, (0..180 step 15).toList(), Direction.LOWER_IS_LOOSER),
    BLOCK_TIKTOK(1, listOf(0, 1), Direction.LOWER_IS_LOOSER),
    BLOCK_THREADS(1, listOf(0, 1), Direction.LOWER_IS_LOOSER),
    ;

    enum class Direction { HIGHER_IS_LOOSER, LOWER_IS_LOOSER, LATER_IS_LOOSER }

    override val key get() = name

    override fun looseness(value: Int): Int = when (direction) {
        Direction.HIGHER_IS_LOOSER -> value
        Direction.LOWER_IS_LOOSER -> -value
        Direction.LATER_IS_LOOSER -> (value + MINUTES_PER_DAY / 2) % MINUTES_PER_DAY
    }
}

/**
 * Current rules. [programStart] anchors the weekly YouTube cut and never moves, so editing a rule
 * cannot postpone the next cut. [youtubeSetWeek] is the week in which the stored daily value was set.
 */
data class RuleSet(
    val programStart: LocalDate,
    val youtubeSetWeek: Int = 0,
    val values: Map<Rule, Int> = emptyMap(),
) {
    /** Stored value, or the default. For the YouTube day use [effective], which applies the weekly cut. */
    operator fun get(key: Rule): Int = values[key] ?: key.default

    fun effective(key: Rule, today: LocalDate): Int {
        val stored = get(key)
        if (key != RuleKey.YOUTUBE_DAILY) return stored
        val cuts = (weekOf(today) - youtubeSetWeek).coerceAtLeast(0)
        val floor = minOf(YOUTUBE_FLOOR_MINUTES, stored)
        return maxOf(floor, stored - cuts * get(RuleKey.YOUTUBE_WEEKLY_CUT))
    }

    fun with(key: Rule, value: Int, today: LocalDate): RuleSet = when (key) {
        RuleKey.YOUTUBE_DAILY -> copy(youtubeSetWeek = weekOf(today), values = values + (key to value))
        // Freeze the day at today's value first, otherwise the new cut would rewrite past weeks.
        RuleKey.YOUTUBE_WEEKLY_CUT -> copy(
            youtubeSetWeek = weekOf(today),
            values = values + (RuleKey.YOUTUBE_DAILY to effective(RuleKey.YOUTUBE_DAILY, today)) + (key to value),
        )
        else -> copy(values = values + (key to value))
    }

    private fun weekOf(day: LocalDate): Int =
        (ChronoUnit.DAYS.between(programStart, day) / 7).toInt().coerceAtLeast(0)

    companion object {
        const val YOUTUBE_FLOOR_MINUTES = 30
    }
}
