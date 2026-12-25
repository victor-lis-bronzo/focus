package dev.focus.core

import java.time.Instant

enum class AttemptOutcome {
    /** Still on the attempt screen. */
    PENDING,
    LEFT,
    ENTERED,

    /** There was no way in: blocked target, sleep or spent limit. */
    BLOCKED,
}

data class Attempt(
    val at: Instant,
    val screen: Screen,
    val outcome: AttemptOutcome,
    val waitedSeconds: Int = 0,
    val id: Long = 0,
)

/** Wait before the nth attempt of the day can go on: 5 s more each time, up to a minute. */
fun waitSeconds(attemptNumber: Int): Int = minOf(60, 5 * attemptNumber.coerceIn(1, 12))
