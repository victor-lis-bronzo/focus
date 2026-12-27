package dev.focus.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import dev.focus.app.ui.AttemptScreen
import dev.focus.app.ui.BlockedScreen
import dev.focus.app.ui.BrasaTheme
import dev.focus.app.ui.ChooseAppScreen
import dev.focus.app.ui.DayScreen
import dev.focus.app.ui.NewLimitScreen
import dev.focus.app.ui.Presenters
import dev.focus.app.ui.RequestScreen
import dev.focus.app.ui.RuleEditorScreen
import dev.focus.app.ui.RuleEditorUi
import dev.focus.app.ui.RulesScreen
import dev.focus.app.ui.SettingsScreen
import dev.focus.app.ui.SettingsUi
import dev.focus.app.ui.SleepScreen
import dev.focus.app.ui.Texts
import dev.focus.app.ui.TodayScreen
import dev.focus.core.AppDay
import dev.focus.core.AppLimit
import dev.focus.core.AppSleep
import dev.focus.core.AppToday
import dev.focus.core.AttemptCount
import dev.focus.core.BudgetStatus
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.Cover
import dev.focus.core.DayStats
import dev.focus.core.LimitReason
import dev.focus.core.RuleKey
import dev.focus.core.RuleSet
import dev.focus.core.Screen
import dev.focus.core.TodayStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.abs

/**
 * Draws the approved screens with the approved sample data, through the same texts the app uses, and
 * compares them with the approved images: raw/assets/2026-12-25-brasa-theme, and 2026-12-25-bored-eye for the
 * screens with the eye and 2026-12-26-app-choice for the ones about chosen apps. Side by side images go to app/build/screens.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h844dp-xhdpi")
class ScreensTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val zone = ZoneId.of("America/Sao_Paulo")
    private val today = LocalDate.of(2026, 12, 31)
    private fun at(time: String, day: LocalDate = today) = LocalDateTime.parse("${day}T$time").atZone(zone).toInstant()

    private val attempt = Cover.Attempt(Screen.YOUTUBE_HOME, 15, 48 * 60, 0, 60, at("14:00"))
    private val films = ChosenApp("com.films", "Prime Video")
    private val game = ChosenApp("com.game", "Free Fire")
    private val request = ChangeRequest(RuleKey.YOUTUBE_DAILY, 90, 120, at("02:14"), id = 1)

    @Composable private fun Attempt(left: Int) =
        AttemptScreen(Texts.appWithArticle(attempt.screen.app), attempt.number, Texts.attemptDetail(attempt), left, attempt.waitSeconds, {}, {})

    /** The approved design has no wait. This one joins its top with the wait approved before. */
    // Expected test: focus-screens/T1
    @Test fun attemptWaiting() = matches("attempt-waiting", "app/src/test/resources/screens") { Attempt(36) }

    // Expected test: focus-screens/T1
    @Test fun attemptAfter() = matches("attempt-after", EYE) { Attempt(0) }

    /** Games and films open with the phone on its side. */
    @Config(qualifiers = "w832dp-h384dp-land-xhdpi")
    @Test fun attemptOnItsSide() {
        compose.setContent { BrasaTheme { Attempt(0) } }
        val detail = compose.onNodeWithText(Texts.attemptDetail(attempt)).fetchSemanticsNode()
        val leave = compose.onNodeWithText("Sair").fetchSemanticsNode()
        assertTrue("nothing is cut", detail.boundsInRoot.height >= detail.size.height && detail.boundsInRoot.bottom <= leave.boundsInRoot.top)
        val out = File(System.getProperty("focus.repo")!!, "app/build/screens").apply { mkdirs() }
        File(out, "attempt-side.png").outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // Expected test: focus-screens/T1
    @Test fun blocked() = matches("blocked") {
        val cover = Cover.Never(Screen.INSTAGRAM_REELS, 4)
        BlockedScreen(Texts.blockedHeading(cover.screen), "Aqui não tem entrada.", Texts.blockedDetail(cover)) {}
    }

    // Expected test: focus-screens/T1
    @Test fun sleep() = matches("sleep", EYE) { SleepScreen(Texts.nowIs(at("23:40"), zone), Texts.hour(at("08:00"), zone)) {} }

    // Expected test: focus-screens/T4
    @Config(qualifiers = "w390dp-h864dp-xhdpi")
    @Test fun rules() = matches("rules", CHOICE) {
        val rules = RuleSet(today).with(AppLimit(films), 30, today)
        RulesScreen(Presenters.rules(rules, emptyList(), at("10:00"), zone), {}, {}, {}, {}, {}, {})
    }

    // Expected test: focus-screens/T5
    @Config(qualifiers = "w390dp-h910dp-xhdpi")
    @Test fun chooseApp() = matches("choose-app", CHOICE) {
        val installed = listOf(
            ChosenApp("com.disney", "Disney+"), game, ChosenApp("com.instagram.android", "Instagram"), ChosenApp("com.kwai", "Kwai"),
            ChosenApp("com.netflix", "Netflix"), films, ChosenApp("com.zhiliaoapp.musically", "TikTok"), ChosenApp("com.google.android.youtube", "YouTube"),
        )
        ChooseAppScreen(Presenters.choices(installed, RuleSet(today).with(AppLimit(films), 30, today)), {}, {}, {}, {})
    }

    // Expected test: focus-screens/T5
    @Test fun newLimit() = matches("new-limit", CHOICE) { NewLimitScreen("Free Fire", Texts.sleepTimes(23 * 60, 8 * 60, 60), { _, _ -> }, {}) }

    // Expected test: focus-screens/T5
    @Config(qualifiers = "w390dp-h880dp-xhdpi")
    @Test fun changeLimit() = matches("change-limit", CHOICE, { compose.onNodeWithText("1 hora").performClick() }) {
        RuleEditorScreen(RuleEditorUi(listOf(RuleEditorUi.Item(AppLimit(films), 30), RuleEditorUi.Item(AppSleep(films), 1)), "Prime Video"), { _, _ -> }, {})
    }

    @Test fun requestForAnApp() = matches("request", CHOICE) {
        val waiting = ChangeRequest(AppLimit(films), 30, 60, at("09:12"), id = 1)
        RequestScreen(
            Texts.requestSummary(waiting), Texts.requestDay(waiting, at("10:00"), zone), Texts.hour(waiting.confirmableAt, zone),
            false, Texts.unchanged(waiting), {}, {}, {},
        )
    }

    @Test fun limitOver() = matches("over", CHOICE) {
        val cover = Cover.Limit(ChosenPlace(game), LimitReason.DAY, at("00:00", today.plusDays(1)), 45)
        BlockedScreen(Texts.limitHeading(cover.screen), Texts.limitTitle(cover.reason), Texts.limitDetail(cover, at("14:00"), zone)) {}
    }

    // Expected test: focus-screens/T10
    @Config(qualifiers = "w390dp-h950dp-xhdpi")
    @Test fun dayWithChosenApps() = matches("day", CHOICE, shift = 48) {
        val day = DayStats(
            LocalDate.of(2026, 12, 25), 25 * 60, 45 * 60, AttemptCount(4, 1), AttemptCount(4, 1), 0,
            listOf(AppDay(game, 3600, AttemptCount(2, 3)), AppDay(films, 20 * 60, AttemptCount(1, 0))),
        )
        DayScreen(day, false) {}
    }

    @Test fun settings() = matches("settings", CHOICE) {
        SettingsScreen(SettingsUi(true, true, true, emptyList(), false, Texts.version("0.6.1", 9)), {}, {}, {}, {}, {}, {}, {})
    }

    @Config(qualifiers = "w390dp-h990dp-xhdpi")
    @Test fun todayWithChosenApps() = matches("today", CHOICE, shift = 32) {
        val today = LocalDate.of(2026, 12, 26)
        val counts = listOf(11 to 11, 10 to 12, 11 to 10, 9 to 9, 9 to 9, 9 to 7, 6 to 4)
        val days = counts.mapIndexed { index, (left, entered) ->
            DayStats(
                today.minusDays(6L - index), 18 * 60, 29 * 60, AttemptCount(left, entered), AttemptCount(0, 0), 0,
                listOf(AppDay(game, 45 * 60, AttemptCount(0, 0)), AppDay(films, 18 * 60, AttemptCount(0, 0))),
            )
        }
        val stats = TodayStats(
            days.last(), days,
            BudgetStatus(29 * 60, 90 * 60, 30 * 60, 20 * 60, null, null), BudgetStatus(4 * 60, 10 * 60, 0, 6 * 60, null, null), at("14:50", today),
            listOf(AppToday(game, 45 * 60, 45 * 60), AppToday(films, 18 * 60, 30 * 60)),
        )
        TodayScreen(Presenters.today(stats, emptySet(), at("14:50", today), zone, null), {})
    }

    @Test fun `the rules name what is always blocked`() {
        val ui = Presenters.rules(RuleSet(today), emptyList(), at("10:00"), zone)
        assertEquals("Reels, Shorts, Explorar, TikTok e Threads. Vale também nos navegadores.", ui.alwaysBlocked)
    }

    // Expected test: focus-screens/T4
    @Test fun looseningRequest() = matches("loosening-request") {
        val now = at("10:00")
        RequestScreen(
            Texts.requestSummary(request), Texts.requestDay(request, now, zone), Texts.hour(request.confirmableAt, zone),
            request.canConfirm(now), Texts.unchanged(request), {}, {}, {},
        )
    }

    // Expected test: focus-screens/T3
    @Test fun todayScreen() = matches("today") {
        val counts = listOf(14 to 27, 14 to 24, 15 to 21, 14 to 16, 14 to 13, 14 to 10, 13 to 8)
        val week = counts.mapIndexed { index, (left, entered) ->
            DayStats(today.minusDays(6L - index), 42 * 60, 38 * 60, AttemptCount(left, entered), AttemptCount(0, 0), 0)
        }
        val stats = TodayStats(
            today = week.last(),
            week = week,
            youtube = BudgetStatus(38 * 60, 90 * 60, 30 * 60, 0, LimitReason.PAUSE, at("15:40")),
            friends = BudgetStatus(5 * 60, 10 * 60, 0, 0, LimitReason.PAUSE, at("15:00")),
            youtubeNextAt = at("15:40"),
        )
        TodayScreen(Presenters.today(stats, emptySet(), at("14:50"), zone, null), {})
    }

    private fun matches(name: String, images: String = BRASA, before: () -> Unit = {}, shift: Int = if (images == CHOICE) 12 else 0, content: @Composable () -> Unit) {
        compose.setContent { BrasaTheme(content) }
        before()
        val drawn = compose.onRoot().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
        val repo = File(System.getProperty("focus.repo")!!)
        val approved = BitmapFactory.decodeFile(File(repo, "$images/$name.png").path)
        assertTrue("$name: ${drawn.width}x${drawn.height}", drawn.width == approved.width && drawn.height == approved.height)

        val different = share(drawn, approved, shift)
        val label = if (images == CHOICE) "choice-$name" else name
        val out = File(repo, "app/build/screens").apply { mkdirs() }
        val both = Bitmap.createBitmap(drawn.width * 2 + 20, drawn.height, Bitmap.Config.ARGB_8888)
        Canvas(both).apply {
            drawColor(Color.GRAY)
            drawBitmap(approved, 0f, 0f, null)
            drawBitmap(drawn, drawn.width + 20f, 0f, null)
        }
        File(out, "$label.png").outputStream().use { both.compress(Bitmap.CompressFormat.PNG, 100, it) }
        File(out, "$label.txt").writeText("%.2f%%\n".format(different * 100))
        assertTrue("$name differs in ${different * 100}% of the pixels", different < MAX_DIFFERENT)
    }

    /**
     * Part of the pixels that clearly differ. Edges of letters always do, because the browser draws them another way.
     * Android also gives lines a slightly different height, so each strip of the approved image may be found up to
     * [shift] pixels above or below.
     */
    private fun share(drawn: Bitmap, approved: Bitmap, shift: Int): Double {
        val (width, height) = approved.width to approved.height
        val first = IntArray(width * height).also { drawn.getPixels(it, 0, width, 0, 0, width, height) }
        val second = IntArray(width * height).also { approved.getPixels(it, 0, width, 0, 0, width, height) }
        fun different(top: Int, bottom: Int, moved: Int, stopAt: Int): Int {
            var count = 0
            for (y in top until bottom) {
                if (count >= stopAt) return count
                val other = (y + moved).coerceIn(0, height - 1)
                for (x in 0 until width) {
                    val a = first[other * width + x]
                    val b = second[y * width + x]
                    if (a != b && abs(Color.red(a) - Color.red(b)) + abs(Color.green(a) - Color.green(b)) + abs(Color.blue(a) - Color.blue(b)) > 120) count++
                }
            }
            return count
        }
        val sum = (0 until height step STRIP).sumOf { top ->
            (-shift..shift).sortedBy { abs(it) }.fold(Int.MAX_VALUE) { best, moved -> minOf(best, different(top, minOf(top + STRIP, height), moved, best)) }
        }
        return sum / (width * height).toDouble()
    }

    private companion object {
        const val STRIP = 40
        const val MAX_DIFFERENT = 0.04
        const val BRASA = "raw/assets/2026-12-25-brasa-theme/screens"
        const val CHOICE = "raw/assets/2026-12-26-app-choice/screens"
        const val EYE = "raw/assets/2026-12-25-bored-eye/screens"
    }
}
