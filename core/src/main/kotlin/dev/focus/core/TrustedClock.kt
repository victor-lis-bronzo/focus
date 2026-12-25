package dev.focus.core

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** One look at the phone's clocks. [elapsedMillis] runs since boot and cannot be set by the user. */
data class ClockReading(
    val wallMillis: Long,
    val elapsedMillis: Long,
    val bootCount: Int,
    val zone: ZoneId,
    /** Time from the network, when Android has it. */
    val networkMillis: Long? = null,
)

data class ClockState(
    val trustedMillis: Long,
    val elapsedMillis: Long,
    val bootCount: Int,
    /** How far the visible clock was from the trusted one; carried across a reboot. */
    val wallOffsetMillis: Long,
    val zone: ZoneId,
    val candidateZone: ZoneId? = null,
    val candidateSinceMillis: Long = 0,
) {
    val now: Instant get() = Instant.ofEpochMilli(trustedMillis)
}

/**
 * Time that does not follow manual changes to the phone's date.
 *
 * - While the phone is on, time advances with the running clock only.
 * - After a reboot it resumes from the visible clock, minus any difference seen before, and never goes back.
 * - Network time, when available, corrects everything.
 * - A new time zone is adopted after 24 h, so changing it does not start a new day.
 */
object TrustedClock {
    private const val NETWORK_TOLERANCE_MILLIS = 30_000L
    private val ZONE_DELAY_MILLIS = Duration.ofHours(24).toMillis()

    fun advance(previous: ClockState?, reading: ClockReading): ClockState {
        val estimate = when {
            previous == null -> reading.wallMillis
            previous.bootCount == reading.bootCount ->
                previous.trustedMillis + (reading.elapsedMillis - previous.elapsedMillis).coerceAtLeast(0)
            else -> maxOf(reading.wallMillis - previous.wallOffsetMillis, previous.trustedMillis)
        }
        val network = reading.networkMillis
        val trusted = if (network != null && kotlin.math.abs(network - estimate) > NETWORK_TOLERANCE_MILLIS) {
            network
        } else {
            estimate
        }
        val base = ClockState(
            trustedMillis = trusted,
            elapsedMillis = reading.elapsedMillis,
            bootCount = reading.bootCount,
            wallOffsetMillis = reading.wallMillis - trusted,
            zone = previous?.zone ?: reading.zone,
        )
        if (reading.zone == base.zone) return base
        val since = if (previous?.candidateZone == reading.zone) previous.candidateSinceMillis else trusted
        return if (trusted - since >= ZONE_DELAY_MILLIS) {
            base.copy(zone = reading.zone)
        } else {
            base.copy(candidateZone = reading.zone, candidateSinceMillis = since)
        }
    }
}
