package dev.focus.core

import java.time.Duration
import java.time.Instant

/**
 * Follows the use of the phone to notice waking. Android may show the screen in use before it announces the
 * unlock, so whichever comes first begins the use, and the other changes nothing. Not thread-safe.
 */
class WakeWatch(private val store: FocusStore) {
    private var began: Instant? = null
    private var before = WakeState()
    private var saved: Instant = Instant.EPOCH

    /** The phone is unlocked and in use. May be called as often as wanted. */
    fun inUse(now: Instant) {
        if (began == null) {
            began = now
            before = store.wakeState()
        } else if (Duration.between(saved, now) < SAVED_EVERY) {
            return
        }
        save(store.wakeState().unlocked(now), now)
    }

    /** [night] is whether the hours of sleep are running: a short look at the phone then is not waking. */
    fun screenOff(now: Instant, night: Boolean) {
        val start = began ?: return
        began = null
        val glance = night && before.lastUse != null && Duration.between(start, now) < GLANCE
        save(if (glance) before else store.wakeState().unlocked(now), now)
    }

    private fun save(state: WakeState, now: Instant) {
        saved = now
        store.saveWakeState(state)
    }

    companion object {
        val GLANCE: Duration = Duration.ofMinutes(2)
        private val SAVED_EVERY: Duration = Duration.ofMinutes(5)
    }
}
