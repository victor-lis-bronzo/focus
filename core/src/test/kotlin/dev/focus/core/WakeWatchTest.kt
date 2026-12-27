package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WakeWatchTest {
    private val store = MemoryStore()
    private val watch = WakeWatch(store)
    private val next = DAY.plusDays(1)
    private val wokeAt get() = store.wakeState().wokeAt

    private fun sleepAt(time: String, day: java.time.LocalDate = next) {
        watch.inUse(at(time, day).minusSeconds(3600))
        watch.screenOff(at(time, day), night = false)
    }

    // Expected test: sleep-window/T6
    @Test fun `a screen event before the unlock does not hide waking`() {
        sleepAt("01:00")
        watch.inUse(at("08:30", next))
        watch.inUse(at("08:30", next).plusMillis(300))
        assertEquals(at("08:30", next), wokeAt)
    }

    @Test fun `more use and later unlocks do not restart the hour`() {
        sleepAt("01:00")
        watch.inUse(at("08:30", next))
        watch.inUse(at("08:30", next).plusMillis(300))
        watch.inUse(at("08:50", next))
        watch.screenOff(at("08:55", next), night = false)
        watch.inUse(at("09:10", next))
        assertEquals(at("08:30", next), wokeAt)
    }

    // Expected test: sleep-window/T6
    @Test fun `a service that starts again after the unlock still notices waking`() {
        sleepAt("01:00")
        WakeWatch(store).inUse(at("08:30", next))
        assertEquals(at("08:30", next), wokeAt)
    }

    // Expected test: sleep-window/T5
    @Test fun `a look at the phone during the night is not waking`() {
        sleepAt("01:00")
        watch.inUse(at("05:30", next))
        watch.screenOff(at("05:30:40", next), night = true)
        assertNull(wokeAt)
        watch.inUse(at("08:30", next))
        assertEquals(at("08:30", next), wokeAt)
    }

    @Test fun `using the phone for longer during the night restarts the count`() {
        sleepAt("01:00")
        watch.inUse(at("05:30", next))
        watch.screenOff(at("05:50", next), night = true)
        watch.inUse(at("08:30", next))
        assertEquals(at("05:30", next), wokeAt)
    }

    @Test fun `short looks by day count as use`() {
        sleepAt("12:00")
        for (time in listOf("14:00", "16:00", "18:00")) {
            watch.inUse(at(time, next))
            watch.screenOff(at(time, next).plusSeconds(20), night = false)
        }
        assertNull(wokeAt)
    }

    @Test fun `nothing is known on the first day`() {
        watch.inUse(at("10:00"))
        watch.screenOff(at("10:01"), night = true)
        assertNull(wokeAt)
        assertEquals(at("10:01"), store.wakeState().lastUse)
    }
}
