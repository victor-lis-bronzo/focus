package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleSetTest {
    private val rules = RuleSet(programStart = DAY)
    private fun RuleSet.youtube(day: Long) = effective(RuleKey.YOUTUBE_DAILY, DAY.plusDays(day))

    // Expected test: time-budget/T4
    @Test fun `YouTube loses fifteen minutes a week down to thirty`() {
        assertEquals(listOf(90, 90, 75, 75, 60, 45, 30, 30, 30), listOf(0L, 6, 7, 13, 14, 21, 28, 35, 350).map { rules.youtube(it) })
    }

    @Test fun `tightening on the last day of a week does not postpone the next cut`() {
        val tighter = rules.with(RuleKey.YOUTUBE_DAILY, 75, DAY.plusDays(6))
        assertEquals(75, tighter.youtube(6))
        assertEquals(60, tighter.youtube(7))
        (6L..60).forEach { assertTrue(tighter.youtube(it) <= rules.youtube(it)) }
    }

    @Test fun `a value set in a later week starts whole and is cut from the next one`() {
        val looser = rules.with(RuleKey.YOUTUBE_DAILY, 120, DAY.plusDays(15))
        assertEquals(listOf(120, 120, 105), listOf(15L, 20, 21).map { looser.youtube(it) })
    }

    @Test fun `a day below the floor stays where the user put it`() {
        assertEquals(15, rules.with(RuleKey.YOUTUBE_DAILY, 15, DAY).youtube(70))
    }

    @Test fun `changing the weekly cut does not rewrite past weeks`() {
        val slower = rules.with(RuleKey.YOUTUBE_WEEKLY_CUT, 5, DAY.plusDays(14))
        assertEquals(60, slower.youtube(14))
        assertEquals(55, slower.youtube(21))
    }

    @Test fun `each rule knows which direction is looser`() {
        assertTrue(RuleKey.YOUTUBE_DAILY.isLooser(120, 90))
        assertTrue(RuleKey.YOUTUBE_PAUSE.isLooser(30, 60))
        assertTrue(RuleKey.SLEEP_START.isLooser(30, 23 * 60))
        assertFalse(RuleKey.SLEEP_START.isLooser(22 * 60, 23 * 60))
        assertTrue(RuleKey.SLEEP_END.isLooser(7 * 60, 8 * 60))
        assertTrue(RuleKey.BLOCK_TIKTOK.isLooser(0, 1))
    }

    @Test fun `every default can be chosen`() {
        RuleKey.entries.forEach { assertTrue("$it", it.default in it.choices) }
    }
}
