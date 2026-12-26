package dev.focus.core

import java.time.Duration
import java.time.Instant

/**
 * Android can refuse to open the cover, without an error, and the app behind would stay free. Tells when a cover
 * has been missing for too long, so that the phone goes home instead.
 */
class CoverWatch {
    private var since: Instant? = null

    /** [missing] is whether an app that must be covered is in front without its cover. */
    fun gaveUp(missing: Boolean, now: Instant): Boolean {
        if (!missing) {
            since = null
            return false
        }
        val start = since ?: now.also { since = it }
        if (Duration.between(start, now) < PATIENCE) return false
        since = null
        return true
    }

    companion object {
        val PATIENCE: Duration = Duration.ofSeconds(3)
    }
}
