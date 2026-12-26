package dev.focus.core

import java.time.Duration
import java.time.Instant

/** Follows the way out of a blocked screen after "Entrar mesmo assim", and says what to try next. */
class LandingSkip {
    enum class Step { WAIT, BUTTON, LINK }

    private var app: TargetApp? = null
    private var since: Instant = Instant.EPOCH
    private var tries = 0

    val pending get() = app != null

    fun start(app: TargetApp, now: Instant) {
        this.app = app
        since = now
        tries = 0
    }

    fun next(foreground: Foreground, covered: Boolean, now: Instant): Step {
        val app = app ?: return Step.WAIT
        if (foreground == Foreground.Launcher || Duration.between(since, now) >= FocusEngine.LANDING_GRACE) return stop()
        // While the cover closes Android may report no window, or another one, for an instant. The user did not leave.
        val screen = (foreground as? Foreground.Target)?.screen ?: return Step.WAIT
        if (screen.app != app || covered) return stop()
        if (screen is Screen && screen.isUnknown) return Step.WAIT
        if (screen.access != Screen.Access.NEVER) return stop()
        tries++
        if (tries <= BUTTON_TRIES) return Step.BUTTON
        return Step.LINK.also { stop() }
    }

    fun stop(): Step {
        app = null
        return Step.WAIT
    }

    private companion object {
        const val BUTTON_TRIES = 2
    }
}
