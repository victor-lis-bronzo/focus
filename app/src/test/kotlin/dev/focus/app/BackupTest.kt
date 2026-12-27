package dev.focus.app

import dev.focus.app.backup.BackupException
import dev.focus.app.backup.BackupFile
import dev.focus.core.AppLimit
import dev.focus.core.AppSleep
import dev.focus.core.Attempt
import dev.focus.core.AttemptOutcome
import dev.focus.core.BackupRules
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.ChosenUsage
import dev.focus.core.RuleBook
import dev.focus.core.RuleKey
import dev.focus.core.Screen
import dev.focus.core.UsageKind
import dev.focus.core.UsageSegment
import dev.focus.core.chosenApps
import org.json.JSONObject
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

    // Expected test: local-database/T4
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

    // Expected test: local-database/T4
    @Test fun `restoring twice adds nothing`() {
        val restored = roomStore()
        val backup = BackupFile.read(file(full()))
        repeat(2) { BackupRules.restore(restored, backup, now, today) }
        assertEquals(1, restored.usage(at("00:00"), now).size)
        assertEquals(1, restored.attempts(at("00:00"), now).size)
        assertEquals(1, RuleBook(restored).waiting(now).size)
    }

    // Expected test: local-database/T5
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

    @Test fun `chosen apps come back with their names and their use`() {
        val game = ChosenApp("com.game", "Jogo")
        val store = roomStore().apply {
            RuleBook(this).limit(game, 45, false, now, today)
            addAttempt(Attempt(at("09:00"), ChosenPlace(game), AttemptOutcome.ENTERED, 5))
            addUsage(UsageSegment(ChosenUsage(game), at("09:01"), 600))
        }
        val text = file(store)
        val restored = roomStore()
        BackupRules.restore(restored, BackupFile.read(text), now, today)
        assertEquals("Jogo", restored.rules().chosenApps().getValue("com.game").label)
        assertEquals(45 to 0, restored.rules()[AppLimit(game)] to restored.rules()[AppSleep(game)])
        assertEquals(ChosenUsage(game), restored.usage(at("00:00"), now).single().kind)
        assertEquals(ChosenPlace(game), restored.attempts(at("00:00"), now).single().screen)
        assertThrows("a limit that does not exist", BackupException::class.java) {
            BackupFile.read(text.replace("\"APP_LIMIT:com.game\": 45", "\"APP_LIMIT:com.game\": 600").also { assertTrue(it != text) })
        }
    }

    @Test fun `an app already removed keeps its name in the history`() {
        val game = ChosenApp("com.game", "Jogo")
        val store = roomStore().apply {
            RuleBook(this).limit(game, 45, true, now, today)
            saveRules(rules().with(AppLimit(game), AppLimit.NONE, today))
            addUsage(UsageSegment(ChosenUsage(game), at("09:01"), 600))
        }
        val restored = roomStore()
        BackupRules.restore(restored, BackupFile.read(file(store)), now, today)
        assertEquals("Jogo", (restored.usage(at("00:00"), now).single().kind as ChosenUsage).app.label)
        assertTrue(restored.rules().chosenApps().isEmpty())
    }

    @Test fun `a file from before the chosen apps is still read`() {
        val old = JSONObject(file(full())).put("format", 1).apply { remove("apps") }.toString()
        assertEquals(10, BackupFile.read(old).rules[RuleKey.YOUTUBE_PER_TIME])
    }

    // Expected test: local-database/T6
    @Test fun `bad files are refused`() {
        val good = file(full())
        listOf(
            "", "{}", good.dropLast(40), good.replace("\"focus\"", "\"other\""), good.replace("\"format\": 2", "\"format\": 3"),
            good.replace("YOUTUBE_PER_TIME", "NOT_A_RULE"), good.replace("\"seconds\": 600", "\"seconds\": -600"),
        ).forEach { bad ->
            assertTrue(bad != good)
            assertThrows(BackupException::class.java) { BackupFile.read(bad) }
        }
    }
}
