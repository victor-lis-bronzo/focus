package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChosenAppTest {
    private val films = ChosenApp("com.films", "Films")
    private val game = ChosenApp("com.game", "Game")
    private val store = MemoryStore()
    private val book = RuleBook(store)
    private val clock = FakeClock(at("09:00"))
    private val engine = FocusEngine(store)

    private fun limit(app: ChosenApp, minutes: Int, sleeps: Boolean = true) = book.limit(app, minutes, sleeps, clock.now, DAY)
    private fun show(foreground: Foreground) = engine.show(foreground, clock.now, ZONE)
    private fun show(app: ChosenApp) = show(Foreground.Target(ChosenPlace(app)))

    private fun use(minutes: Long): List<Effect> = (1..minutes * 60).flatMap {
        clock.pass(seconds(1))
        engine.tick(clock.now, ZONE)
    }

    private fun open(app: ChosenApp) {
        show(app)
        show(Foreground.Cover)
        clock.pass(seconds((engine.cover as Cover.Attempt).waitSeconds.toLong()))
        engine.enter(clock.now)
        show(app)
    }

    private fun goHome() {
        show(Foreground.Launcher)
        clock.pass(minutes(2))
    }

    // Expected test: time-budget/T9
    @Test fun `the day in a chosen app ends at its limit and starts again the next day`() {
        limit(game, 45)
        open(game)
        val notices = use(44).filterIsInstance<Effect.Warn>()
        assertEquals("10 and 2 minutes before", listOf(600L, 120L), notices.map { it.secondsLeft })
        assertNull("a long match is not cut by a pause", engine.cover)
        val effects = use(1)
        val cover = engine.cover as Cover.Limit
        assertEquals(LimitReason.DAY to at("00:00", DAY.plusDays(1)), cover.reason to cover.nextAt)
        assertEquals(45, cover.dayMinutes)
        assertTrue(Effect.PauseMedia in effects)
        goHome()
        show(game)
        assertTrue("no wait when there is nothing left", engine.cover is Cover.Limit)
        clock.now = at("10:00", DAY.plusDays(1))
        show(Foreground.Launcher)
        show(game)
        assertTrue(engine.cover is Cover.Attempt)
    }

    // Expected test: focus-screens/T10
    @Test fun `apps do not spend the time of each other`() {
        limit(game, 15)
        limit(films, 30)
        open(game)
        use(15)
        goHome()
        open(films)
        use(20)
        assertNull(engine.cover)
        val day = Statistics(store, ZONE).today(clock.now)
        assertEquals(listOf(films to 1200L, game to 900L), day.today.chosen.map { it.app to it.seconds })
        assertEquals(listOf(1800L, 900L), day.apps.map { it.limitSeconds })
        assertEquals("Instagram is not touched", 0L, day.today.comparableSeconds)
        assertEquals(2100L, day.today.totalSeconds)
        assertEquals(AttemptCount(0, 2), day.today.attempts)
    }

    // Expected test: blocking-rules/T6
    @Test fun `zero means always blocked`() {
        limit(game, 0)
        show(game)
        assertEquals(Cover.Never(ChosenPlace(game), 1), engine.cover)
    }

    // Expected test: sleep-window/T7
    @Test fun `each app sleeps or not`() {
        limit(game, 45, sleeps = true)
        limit(films, 30, sleeps = false)
        clock.now = at("23:30")
        show(game)
        assertEquals(at("08:00", DAY.plusDays(1)), (engine.cover as Cover.Asleep).until)
        goHome()
        show(films)
        assertTrue(engine.cover is Cover.Attempt)
        show(Foreground.Cover)
        clock.pass(minutes(1))
        engine.tick(clock.now, ZONE)
        assertTrue("the open attempt is not put to sleep either", engine.cover is Cover.Attempt)
    }

    @Test fun `loosening waits a day and removing the app frees it`() {
        limit(game, 45)
        assertEquals(ChangeResult.Applied, book.change(AppLimit(game), 30, clock.now, DAY))
        assertTrue(book.change(AppLimit(game), 60, clock.now, DAY) is ChangeResult.Waiting)
        assertTrue(book.change(AppSleep(game), 0, clock.now, DAY) is ChangeResult.Waiting)
        limit(game, 120)
        assertEquals("choosing it again is not a way out", 30, store.rules()[AppLimit(game)])

        val removal = (book.change(AppLimit(game), AppLimit.NONE, clock.now, DAY) as ChangeResult.Waiting).request
        assertEquals("the newer request replaces the older", 2, book.waiting(clock.now).size)
        clock.pass(minutes(24 * 60))
        assertTrue(book.confirm(removal.id, clock.now, DAY.plusDays(1)))
        assertTrue(store.rules().chosenApps().isEmpty())
        assertTrue("nothing is left to wait for", book.waiting(clock.now).isEmpty())
        clock.now = at("23:30", DAY.plusDays(1))
        show(game)
        assertNull("not even at night", engine.cover)
    }

    // Expected test: blocking-rules/T7
    @Test fun `an app blocked by its own rule cannot get around it with a limit`() {
        val tiktok = ChosenApp("com.zhiliaoapp.musically", "TikTok")
        limit(tiktok, 30)
        assertTrue(store.rules().chosenApps().isEmpty())
        limit(ChosenApp("com.instagram.barcelona", "Threads"), 30)
        assertTrue(store.rules().chosenApps().isEmpty())
        listOf(Screen.TIKTOK, Screen.THREADS).forEach {
            show(Foreground.Target(it))
            assertEquals(Cover.Never(it, 1), engine.cover)
            goHome()
        }
        store.saveRules(store.rules().with(RuleKey.BLOCK_TIKTOK, 0, DAY))
        assertEquals(listOf(tiktok), store.rules().chosenApps().values.toList())
    }

    @Test fun `a backup brings chosen apps back and never loosens one`() {
        limit(game, 30)
        limit(films, 60, sleeps = false)
        val backup = BackupRules.export(store, clock.now)
        val empty = MemoryStore()
        BackupRules.restore(empty, backup, clock.now, DAY)
        assertEquals(store.rules().values, empty.rules().values)

        val stricter = MemoryStore()
        RuleBook(stricter).limit(game, 15, true, clock.now, DAY)
        RuleBook(stricter).limit(films, 60, true, clock.now, DAY)
        BackupRules.restore(stricter, backup, clock.now, DAY)
        assertEquals(15, stricter.rules()[AppLimit(game)])
        assertEquals(1, stricter.rules()[AppSleep(films)])
    }

    // Expected test: focus-screens/T20
    @Test fun `a chosen app shows no visit timer`() {
        limit(game, 45)
        open(game)
        use(1)
        assertNull(engine.visit(clock.now, ZONE))
    }

    @Test fun `stored names lead back to the same thing`() {
        val named = { name: String -> ChosenApp(name) }
        (RuleKey.entries + AppLimit(game) + AppSleep(game)).forEach { assertEquals(it, StoredKeys.rule(it.key, named)) }
        (Screen.entries + ChosenPlace(game)).forEach { assertEquals(it, StoredKeys.place(it.key, named)) }
        (UsageKind.entries + ChosenUsage(game)).forEach { assertEquals(it, StoredKeys.usage(it.key, named)) }
        assertNull(StoredKeys.rule("APP_LIMIT:", named))
        assertNull(StoredKeys.rule("FROM_THE_FUTURE", named))
    }
}
