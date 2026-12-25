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
import androidx.compose.ui.test.onRoot
import dev.focus.app.ui.AttemptScreen
import dev.focus.app.ui.BlockedScreen
import dev.focus.app.ui.BrasaTheme
import dev.focus.app.ui.Presenters
import dev.focus.app.ui.RequestScreen
import dev.focus.app.ui.RulesScreen
import dev.focus.app.ui.SleepScreen
import dev.focus.app.ui.Texts
import dev.focus.app.ui.TodayScreen
import dev.focus.core.AttemptCount
import dev.focus.core.BudgetStatus
import dev.focus.core.ChangeRequest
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
 * Draws the seven approved screens with the approved sample data, through the same texts the app uses, and
 * compares them with the approved images: raw/assets/2026-12-25-brasa-theme, and 2026-12-25-bored-eye for the
 * screens with the eye. Side by side images go to app/build/screens.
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
    private val request = ChangeRequest(RuleKey.YOUTUBE_DAILY, 90, 120, at("02:14"), id = 1)

    @Composable private fun Attempt(left: Int) =
        AttemptScreen(Texts.appWithArticle(attempt.screen.app), attempt.number, Texts.attemptDetail(attempt), left, attempt.waitSeconds, {}, {})

    /** The approved design has no wait. This one joins its top with the wait approved before. */
    @Test fun attemptWaiting() = matches("attempt-waiting", "app/src/test/resources/screens") { Attempt(36) }

    @Test fun attemptAfter() = matches("attempt-after", EYE) { Attempt(0) }

    @Test fun blocked() = matches("blocked") {
        val cover = Cover.Never(Screen.INSTAGRAM_REELS, 4)
        BlockedScreen(Texts.blockedHeading(cover.screen), "Aqui não tem entrada.", Texts.blockedDetail(cover)) {}
    }

    @Test fun sleep() = matches("sleep", EYE) { SleepScreen(Texts.nowIs(at("23:40"), zone), Texts.hour(at("08:00"), zone)) {} }

    @Test fun rules() = matches("rules") {
        // The image was approved when the feed was still blocked. Only this sentence is older than the rules.
        val ui = Presenters.rules(RuleSet(today), listOf(request), at("10:00"), zone)
            .copy(alwaysBlocked = "Reels, Shorts, feed, Explorar, TikTok e Threads. Vale também nos navegadores.")
        RulesScreen(ui, {}, {}, {}, {})
    }

    @Test fun `the rules name what is always blocked`() {
        val ui = Presenters.rules(RuleSet(today), emptyList(), at("10:00"), zone)
        assertEquals("Reels, Shorts, Explorar, TikTok e Threads. Vale também nos navegadores.", ui.alwaysBlocked)
    }

    @Test fun looseningRequest() = matches("loosening-request") {
        val now = at("10:00")
        RequestScreen(
            Texts.requestSummary(request), Texts.requestDay(request, now, zone), Texts.hour(request.confirmableAt, zone),
            request.canConfirm(now), {}, {}, {},
        )
    }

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

    private fun matches(name: String, images: String = BRASA, content: @Composable () -> Unit) {
        compose.setContent { BrasaTheme(content) }
        val drawn = compose.onRoot().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
        val repo = File(System.getProperty("focus.repo")!!)
        val approved = BitmapFactory.decodeFile(File(repo, "$images/$name.png").path)
        assertTrue("$name: ${drawn.width}x${drawn.height}", drawn.width == approved.width && drawn.height == approved.height)

        val different = share(drawn, approved)
        val out = File(repo, "app/build/screens").apply { mkdirs() }
        val both = Bitmap.createBitmap(drawn.width * 2 + 20, drawn.height, Bitmap.Config.ARGB_8888)
        Canvas(both).apply {
            drawColor(Color.GRAY)
            drawBitmap(approved, 0f, 0f, null)
            drawBitmap(drawn, drawn.width + 20f, 0f, null)
        }
        File(out, "$name.png").outputStream().use { both.compress(Bitmap.CompressFormat.PNG, 100, it) }
        File(out, "$name.txt").writeText("%.2f%%\n".format(different * 100))
        assertTrue("$name differs in ${different * 100}% of the pixels", different < MAX_DIFFERENT)
    }

    /** Part of the pixels that clearly differ. Edges of letters always do, because the browser draws them another way. */
    private fun share(a: Bitmap, b: Bitmap): Double {
        val size = a.width * a.height
        val first = IntArray(size).also { a.getPixels(it, 0, a.width, 0, 0, a.width, a.height) }
        val second = IntArray(size).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
        return (0 until size).count { index ->
            val x = first[index]
            val y = second[index]
            abs(Color.red(x) - Color.red(y)) + abs(Color.green(x) - Color.green(y)) + abs(Color.blue(x) - Color.blue(y)) > 120
        } / size.toDouble()
    }

    private companion object {
        const val MAX_DIFFERENT = 0.04
        const val BRASA = "raw/assets/2026-12-25-brasa-theme/screens"
        const val EYE = "raw/assets/2026-12-25-bored-eye/screens"
    }
}
