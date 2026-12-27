package dev.focus.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverWatchTest {
    private val watch = CoverWatch()
    private val start = at("10:00")

    // Expected test: architecture/T3
    @Test fun `a cover that never comes sends the phone home, again and again`() {
        assertFalse(watch.gaveUp(true, start))
        assertFalse(watch.gaveUp(true, start.plusSeconds(2)))
        assertTrue(watch.gaveUp(true, start.plusSeconds(3)))
        assertFalse("the next opening starts over", watch.gaveUp(true, start.plusSeconds(4)))
        assertTrue(watch.gaveUp(true, start.plusSeconds(7)))
    }

    @Test fun `a slow cover is waited for`() {
        assertFalse(watch.gaveUp(true, start))
        assertFalse(watch.gaveUp(false, start.plusSeconds(2)))
        assertFalse(watch.gaveUp(true, start.plusSeconds(60)))
    }
}
