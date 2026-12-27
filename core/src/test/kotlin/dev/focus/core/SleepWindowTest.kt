package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SleepWindowTest {
    private val sleep = SleepWindow(RuleSet(programStart = DAY), ZONE)
    private val next = DAY.plusDays(1)

    // Expected test: sleep-window/T1
    @Test fun `blocks from eleven to eight`() {
        assertNull(sleep.blockedUntil(at("22:59:59"), null))
        assertEquals(at("08:00", next), sleep.blockedUntil(at("23:00"), null))
        assertEquals(at("08:00", next), sleep.blockedUntil(at("03:00", next), null))
        assertEquals(at("08:00", next), sleep.blockedUntil(at("07:59:59", next), null))
        assertNull(sleep.blockedUntil(at("08:00", next), null))
    }

    // Expected test: sleep-window/T2
    @Test fun `waking at six thirty ends at eight`() {
        assertEquals(at("08:00"), sleep.blockedUntil(at("06:30"), at("06:30")))
        assertNull(sleep.blockedUntil(at("08:00"), at("06:30")))
    }

    // Expected test: sleep-window/T2
    @Test fun `waking at ten thirty ends at eleven thirty`() {
        assertEquals(at("11:30"), sleep.blockedUntil(at("10:30"), at("10:30")))
        assertEquals(at("11:30"), sleep.blockedUntil(at("11:29:59"), at("10:30")))
        assertNull(sleep.blockedUntil(at("11:30"), at("10:30")))
    }

    @Test fun `waking at seven thirty ends an hour later`() {
        assertEquals(at("08:30"), sleep.blockedUntil(at("07:40"), at("07:30")))
        assertEquals(at("08:30"), sleep.blockedUntil(at("08:10"), at("07:30")))
    }

    @Test fun `an hour that runs into the night lasts until morning`() {
        assertEquals(at("08:00", next), sleep.blockedUntil(at("22:45"), at("22:30")))
    }

    @Test fun `a bedtime after midnight works`() {
        val late = SleepWindow(RuleSet(DAY).with(RuleKey.SLEEP_START, 60, DAY), ZONE)
        assertNull(late.blockedUntil(at("00:30"), null))
        assertEquals(at("08:00"), late.blockedUntil(at("01:00"), null))
    }

    // Expected test: sleep-window/T9
    @Test fun `waking is the first unlock after four hours without use`() {
        val asleep = WakeState().used(at("02:00"))
        assertNull(asleep.unlocked(at("05:59:59")).wokeAt)
        assertEquals(at("06:00"), asleep.unlocked(at("06:00")).wokeAt)
        assertNull("nothing is known on the first day", WakeState().unlocked(at("10:00")).wokeAt)
    }

    @Test fun `later unlocks do not restart the hour`() {
        val awake = WakeState().used(at("02:00")).unlocked(at("10:30")).unlocked(at("10:50"))
        assertEquals(at("10:30"), awake.wokeAt)
    }
}
