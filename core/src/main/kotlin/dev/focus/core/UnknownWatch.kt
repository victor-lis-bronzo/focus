package dev.focus.core

import java.time.Duration
import java.time.Instant

/** Half-loaded screens are unknown for a moment, so only one that stays is reported. */
class UnknownWatch {
    private var since: Instant? = null

    /** The app to report, once its screen has stayed unknown long enough. */
    fun report(effects: List<Effect>, now: Instant): TargetApp? {
        val app = effects.filterIsInstance<Effect.UnknownScreen>().firstOrNull()?.app
        if (app == null) {
            since = null
            return null
        }
        val start = since ?: now.also { since = it }
        return app.takeIf { Duration.between(start, now) >= UNKNOWN_FOR }
    }

    private companion object {
        val UNKNOWN_FOR: Duration = Duration.ofSeconds(5)
    }
}
