package dev.focus.app

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import dev.focus.app.capture.CaptureTarget
import dev.focus.app.ui.AttemptScreen
import dev.focus.app.ui.BackupScreen
import dev.focus.app.ui.CaptureScreen
import dev.focus.app.ui.BlockedScreen
import dev.focus.app.ui.RequestScreen
import dev.focus.app.ui.RuleEditorScreen
import dev.focus.app.ui.RuleEditorUi
import dev.focus.app.ui.BrasaTheme
import dev.focus.app.ui.ChooseAppScreen
import dev.focus.app.ui.DayScreen
import dev.focus.app.ui.HistoryScreen
import dev.focus.app.ui.NewLimitScreen
import dev.focus.app.ui.Presenters
import dev.focus.app.ui.RulesScreen
import dev.focus.app.ui.SettingsScreen
import dev.focus.app.ui.SettingsUi
import dev.focus.app.ui.SleepScreen
import dev.focus.app.ui.Texts
import dev.focus.app.ui.TodayScreen
import dev.focus.core.AppDay
import dev.focus.core.AppLimit
import dev.focus.core.AppSleep
import dev.focus.core.AttemptCount
import dev.focus.core.BudgetStatus
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.DayStats
import dev.focus.core.LimitReason
import dev.focus.core.RuleSet
import dev.focus.core.TodayStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.ZoneId

// Expected test: focus-screens/T6
/** The approved images are 390 dp wide. Other phones, such as the S25 Ultra with 384 dp, must not break the layout. */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ScreenSizes(private val size: String, private val fontScale: Float) {
    init {
        RuntimeEnvironment.setQualifiers(size)
        RuntimeEnvironment.setFontScale(fontScale)
    }

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val zone = ZoneId.of("America/Sao_Paulo")
    private val today = LocalDate.of(2026, 12, 25)

    @Test fun firstDayOfToday() = check("today-first") { Today(0, 0, 0, 0) }

    @Test fun longNumbersOnToday() {
        check("today-long") { Today(128, 134, 5 * 3600L + 59 * 60, 90 * 60L) }
    }

    @Test fun settingsWithoutPermissions() = check("settings") {
        SettingsScreen(SettingsUi(false, false, false, emptyList(), true, "Versão 0.6.1 (9)"), {}, {}, {}, {}, {}, {}, {})
    }

    private val apps = listOf(ChosenApp("com.films", "Amazon Prime Video"), ChosenApp("com.game", "Free Fire MAX"), ChosenApp("com.other", "Free Fire MAX"))

    @Test fun chooseApp() = check("choose-app") {
        ChooseAppScreen(Presenters.choices(apps, RuleSet(today).with(AppLimit(apps[0]), 90, today)), {}, {}, {}, {})
    }

    @Test fun newLimit() = check("new-limit") { NewLimitScreen("Amazon Prime Video", Texts.sleepTimes(23 * 60 + 30, 8 * 60 + 15, 60), { _, _ -> }, {}) }

    @Test fun rulesWithApps() = check("rules-apps") {
        val rules = apps.fold(RuleSet(today)) { rules, app -> rules.with(AppLimit(app), 0, today) }
        RulesScreen(Presenters.rules(rules, emptyList(), today.atTime(9, 0).atZone(zone).toInstant(), zone), {}, {}, {}, {}, {}, {})
    }

    private val manyApps = (1..5).map { AppDay(ChosenApp("com.app$it", "Aplicativo número $it"), 5000L - it * 900, AttemptCount(10 + it, 3)) }

    @Test fun dayWithManyApps() = check("day-many") { DayScreen(day(5 * 3600L, 3 * 3600L).copy(chosen = manyApps), true) {} }

    @Test fun historyWithManyApps() = check("history-many") { HistoryScreen(listOf(day(5 * 3600L, 3 * 3600L).copy(chosen = manyApps)), emptySet()) {} }

    @Test fun attemptWaitingWithEye() = check("attempt-waiting", atLeast = 3, roomDp = 12) {
        AttemptScreen("o Instagram", 128, "Já foram 134 minutos nele. Em 119 das outras vezes, você desistiu aqui.", 60, 60, {}, {})
    }

    @Test fun attemptAfterWithEye() = check("attempt-after", atLeast = 5, roomDp = 12) {
        AttemptScreen("o Instagram", 128, "Já foram 134 minutos nele. Em 119 das outras vezes, você desistiu aqui.", 0, 60, {}, {})
    }

    @Test fun sleepWithEye() = check("sleep", atLeast = 5, roomDp = 12) { SleepScreen("Agora são 23h42", "10h45") {} }

    @Test fun blocked() = check("blocked", atLeast = 3) { BlockedScreen("Instagram · Reels", "Aqui não tem entrada.", "Já é a 128ª vez hoje que você bate nesta porta.") {} }

    @Test fun request() = check("request", atLeast = 5, roomDp = 16) {
        val waiting = ChangeRequest(AppLimit(apps[0]), 90, 120, today.atTime(23, 59).atZone(zone).toInstant(), id = 1)
        val now = today.atTime(23, 59).atZone(zone).toInstant()
        RequestScreen(Texts.requestSummary(waiting), Texts.requestDay(waiting, now, zone), Texts.hour(waiting.confirmableAt, zone), false, Texts.unchanged(waiting), {}, {}, {})
    }

    @Test fun ruleEditor() = check("rule-editor") {
        RuleEditorScreen(RuleEditorUi(listOf(RuleEditorUi.Item(AppLimit(apps[0]), 30), RuleEditorUi.Item(AppSleep(apps[0]), 1)), apps[0].label), { _, _ -> }, {})
    }

    @Test fun backup() = check("backup", atLeast = 5) { BackupScreen("Não deu para ler o arquivo.", {}, {}, {}) }

    @Test fun capture() = check("capture") { CaptureScreen(true, setOf(CaptureTarget.entries.first()), {}, {}, {}) }

    private fun day(instagram: Long, youtube: Long) = DayStats(today, instagram, youtube, AttemptCount(12, 3), AttemptCount(4, 10), 7)

    @Test fun dayWithBothApps() = check("day-both") { DayScreen(day(5 * 3600L + 59 * 60, 3 * 3600L + 48 * 60), true) {} }
    @Test fun historyWithManyAttempts() = check("history") {
        val days = (6L downTo 0L).map { DayStats(today.minusDays(it), 7200, 9000, AttemptCount(129, 109), AttemptCount(108, 114), 114) }
        HistoryScreen(days, emptySet()) {}
    }
    @Test fun dayWithOneApp() = check("day-one") { DayScreen(day(0, 1800), false) {} }
    @Test fun dayWithAThinSlice() = check("day-thin") { DayScreen(day(30, 9000), false) {} }
    @Test fun dayWithoutUse() = check("day-none") { DayScreen(day(0, 0), false) {} }

    @Composable private fun Today(left: Int, entered: Int, instagram: Long, youtube: Long) {
        val week = (6L downTo 0L).map { DayStats(today.minusDays(it), instagram, youtube, AttemptCount(left, entered), AttemptCount(0, 0), 0) }
        val opens = today.atTime(8, 0).atZone(zone).toInstant()
        val stats = TodayStats(
            week.last(), week,
            BudgetStatus(youtube, 90 * 60, 30 * 60, 0, LimitReason.PAUSE, opens),
            BudgetStatus(0, 10 * 60, 0, 0, LimitReason.PAUSE, opens),
            opens,
        )
        TodayScreen(Presenters.today(stats, emptySet(), today.atTime(3, 1).atZone(zone).toInstant(), zone, "O Focus não está pronto. Toque para ver o que falta."), {})
    }

    /** The lines of the eye screens are closer than the natural height of their letters, so their boxes need more [roomDp]. */
    private fun check(name: String, atLeast: Int = 6, roomDp: Int = 8, content: @Composable () -> Unit) {
        compose.setContent { BrasaTheme(content) }
        val out = File(System.getProperty("focus.repo")!!, "app/build/sizes").apply { mkdirs() }
        File(out, "$name-$size-$fontScale.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        val texts = compose.onAllNodes(SemanticsMatcher("has text layout") { it.config.contains(SemanticsActions.GetTextLayoutResult) }, useUnmergedTree = true)
            .fetchSemanticsNodes().map { node ->
                val result = mutableListOf<TextLayoutResult>()
                node.config.getOrNull(SemanticsActions.GetTextLayoutResult)!!.action!!(result)
                Drawn(result.first().layoutInput.text.text, result.first(), node.boundsInRoot)
            }.filter { it.box.width > 0 && it.box.height > 0 } // What is scrolled away has no box.
        assertTrue("${texts.size} texts", texts.size >= atLeast)
        texts.filter { Regex("""\d+( min)?|\d+h\d*""").matches(it.text) }.forEach { assertEquals("lines of '${it.text}'", 1, it.layout.lineCount) }
        texts.filter { it.text.contains("desist") && it.text.contains('\n') }.forEach { assertEquals("lines of '${it.text}'", 2, it.layout.lineCount) }
        // Measured on the letters: didOverflowWidth is also true for whole texts with negative letter spacing.
        val screen = compose.onRoot().fetchSemanticsNode().size.width
        texts.forEach { drawn ->
            val end = drawn.box.left + (0 until drawn.layout.lineCount).maxOf { drawn.layout.getLineRight(it) - drawn.layout.getLineLeft(it) }
            assertTrue("'${drawn.text}' ends at $end of $screen", drawn.box.left >= 0 && end <= screen)
        }
        // Large letters have empty room above and below, so a small overlap of the boxes is normal.
        val room = roomDp * compose.activity.resources.displayMetrics.density
        texts.forEachIndexed { index, a ->
            texts.drop(index + 1).forEach { b ->
                val shared = a.box.intersect(b.box)
                assertTrue("'${a.text}' over '${b.text}'", shared.width <= 1 || shared.height <= room)
            }
        }
    }

    private class Drawn(val text: String, val layout: TextLayoutResult, val box: Rect)
}

private val SIZES = listOf("w320dp-h640dp-xhdpi", "w360dp-h780dp-xxhdpi", "w384dp-h832dp-450dpi", "w412dp-h915dp-xhdpi")
private fun sizes(fontScale: Float) = SIZES.map { arrayOf<Any>(it, fontScale) }

/** Two classes, so that they can run at the same time. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class ScreenSizesTest(size: String, fontScale: Float) : ScreenSizes(size, fontScale) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, font {1}") fun parameters() = sizes(1f)
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class ScreenSizesLargeFontTest(size: String, fontScale: Float) : ScreenSizes(size, fontScale) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, font {1}") fun parameters() = sizes(1.3f)
    }
}
