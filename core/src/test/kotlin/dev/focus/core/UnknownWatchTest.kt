package dev.focus.core

import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Test

class UnknownWatchTest {
    private val watch = UnknownWatch()
    private val start = at("09:00")

    private fun unknown(app: TargetApp) = listOf(Effect.UnknownScreen(app))

    // Expected test: screen-detection/T5
    @Test fun `only a screen that stays unknown for five seconds is reported`() {
        assertNull(watch.report(unknown(TargetApp.INSTAGRAM), start))
        assertNull(watch.report(unknown(TargetApp.INSTAGRAM), start.plusSeconds(4)))
        assertEquals(TargetApp.INSTAGRAM, watch.report(unknown(TargetApp.INSTAGRAM), start.plusSeconds(5)))
    }

    // Expected test: screen-detection/T5
    @Test fun `a screen recognised in between starts the count again`() {
        watch.report(unknown(TargetApp.YOUTUBE), start)
        assertNull(watch.report(emptyList(), start.plusSeconds(3)))
        assertNull(watch.report(unknown(TargetApp.YOUTUBE), start.plusSeconds(6)))
        assertEquals(TargetApp.YOUTUBE, watch.report(unknown(TargetApp.YOUTUBE), start.plusSeconds(11)))
    }
}
