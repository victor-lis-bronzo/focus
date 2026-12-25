package dev.focus.app

import dev.focus.app.backup.BackupException
import dev.focus.app.backup.BackupFile
import dev.focus.core.Attempt
import dev.focus.core.AttemptOutcome
import dev.focus.core.BackupRules
import dev.focus.core.RuleBook
import dev.focus.core.RuleKey
import dev.focus.core.Screen
import dev.focus.core.UsageKind
import dev.focus.core.UsageSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupTest {
    private val now = at("12:00", DAY.plusDays(2))
    private val today = DAY.plusDays(2)

    private fun full() = roomStore().apply {
        addAttempt(Attempt(at("09:00"), Screen.YOUTUBE_HOME, AttemptOutcome.ENTERED, 5))
        addUsage(UsageSegment(UsageKind.YOUTUBE_VIDEO, at("09:00", today), 600))
        RuleBook(this).run {
            change(RuleKey.YOUTUBE_PER_TIME, 10, now, today)
            change(RuleKey.FRIENDS_DAILY, 20, now.minusSeconds(80_000), today)
        }
    }

    private fun file(store: dev.focus.core.FocusStore) = BackupFile.write(BackupRules.export(store, now), now)

    @Test fun `a new phone gets history, rules and requests`() {
        val restored = roomStore()
        BackupRules.restore(restored, BackupFile.read(file(full())), now, today)
        assertEquals(10, restored.rules()[RuleKey.YOUTUBE_PER_TIME])
        assertEquals(1, restored.attempts(at("00:00"), now).size)
        assertEquals(600L, restored.usage(at("00:00"), now).single().seconds)
        val request = RuleBook(restored).waiting(now).single()
        assertEquals("the 24 h start again", now, request.requestedAt)
        assertEquals(RuleKey.FRIENDS_DAILY, request.key)
    }

    @Test fun `restoring twice adds nothing`() {
        val restored = roomStore()
        val backup = BackupFile.read(file(full()))
        repeat(2) { BackupRules.restore(restored, backup, now, today) }
        assertEquals(1, restored.usage(at("00:00"), now).size)
        assertEquals(1, restored.attempts(at("00:00"), now).size)
        assertEquals(1, RuleBook(restored).waiting(now).size)
    }

    @Test fun `an old backup neither loosens a rule nor clears today`() {
        val old = file(roomStore())
        val current = roomStore().apply {
            RuleBook(this).change(RuleKey.YOUTUBE_DAILY, 45, now, today)
            RuleBook(this).change(RuleKey.SLEEP_START, 22 * 60, now, today)
            addUsage(UsageSegment(UsageKind.YOUTUBE_VIDEO, at("10:00", today), 1200))
        }
        BackupRules.restore(current, BackupFile.read(old), now, today)
        assertEquals(45, current.rules().effective(RuleKey.YOUTUBE_DAILY, today))
        assertEquals(22 * 60, current.rules()[RuleKey.SLEEP_START])
        assertEquals(1200L, current.usage(at("00:00", today), now).single().seconds)
    }

    @Test fun `bad files are refused`() {
        val good = file(full())
        listOf(
            "", "{}", good.dropLast(40), good.replace("\"focus\"", "\"other\""), good.replace("\"format\": 1", "\"format\": 2"),
            good.replace("YOUTUBE_PER_TIME", "NOT_A_RULE"), good.replace("\"seconds\": 600", "\"seconds\": -600"),
        ).forEach { bad ->
            assertTrue(bad != good)
            assertThrows(BackupException::class.java) { BackupFile.read(bad) }
        }
    }
}
