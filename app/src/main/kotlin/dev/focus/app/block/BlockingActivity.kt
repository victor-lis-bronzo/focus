package dev.focus.app.block

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import dev.focus.app.ui.darkEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.focus.app.Focus
import dev.focus.app.focus
import dev.focus.app.ui.AttemptScreen
import dev.focus.app.ui.BlockedScreen
import dev.focus.app.ui.BrasaTheme
import dev.focus.app.ui.SleepScreen
import dev.focus.app.ui.Texts
import dev.focus.core.ClockState
import dev.focus.core.Cover
import kotlinx.coroutines.delay
import java.time.Duration

/**
 * Covers the app. It is a normal screen, so calls and alarms still open above it, and the app behind is paused.
 * It shows what the engine decided and closes when the engine says so.
 */
class BlockingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        darkEdgeToEdge()
        setContent {
            BrasaTheme {
                BackHandler { /* The only ways out are on the screen, or the phone's home. */ }
                val focus = focus
                val current by focus.cover.collectAsState()
                // Keeps the last screen drawn while the window closes, instead of flashing empty.
                var shown by remember { mutableStateOf(current) }
                LaunchedEffect(current) { if (current == null) finishAndRemoveTask() else shown = current }
                shown?.let { CoverContent(it, focus) }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        started++
    }

    override fun onStop() {
        started--
        super.onStop()
    }

    @Composable
    private fun CoverContent(cover: Cover, focus: Focus) {
        fun choose(choice: Focus.Choice) { focus.onUserChoice?.invoke(choice) ?: finishAndRemoveTask() }
        val leave = { choose(Focus.Choice.LEAVE) }
        when (cover) {
            is Cover.Attempt -> {
                val left by produceState(cover.waitSeconds, cover) {
                    while (true) {
                        val millis = focus.withStore { Duration.between(it.now, cover.waitEnds).toMillis() }
                        value = ((millis + 999) / 1000).toInt().coerceIn(0, cover.waitSeconds)
                        if (value == 0) break
                        delay(millis % 1000 + 5)
                    }
                }
                AttemptScreen(
                    appName = Texts.appWithArticle(cover.screen.app),
                    number = cover.number,
                    detail = Texts.attemptDetail(cover),
                    secondsLeft = left,
                    waitSeconds = cover.waitSeconds,
                    onLeave = leave,
                    onEnter = { choose(Focus.Choice.ENTER) },
                )
            }
            is Cover.Never -> BlockedScreen(
                heading = Texts.blockedHeading(cover.screen),
                title = "Aqui não tem entrada.",
                detail = Texts.blockedDetail(cover),
                onLeave = leave,
            )
            is Cover.Asleep -> {
                val time by produceState<ClockState?>(null, cover) {
                    while (true) {
                        value = focus.withStore { it }
                        delay(10_000)
                    }
                }
                time?.let { SleepScreen(Texts.nowIs(it.now, it.zone), Texts.hour(cover.until, it.zone), leave) }
            }
            is Cover.Limit -> {
                val time by produceState<ClockState?>(null, cover) { value = focus.withStore { it } }
                time?.let {
                    BlockedScreen(
                        heading = Texts.limitHeading(cover.screen),
                        title = Texts.limitTitle(cover.reason),
                        detail = Texts.limitDetail(cover, it.now, it.zone),
                        onLeave = leave,
                    )
                }
            }
        }
    }

    companion object {
        /** Changed only on the main thread. When one cover replaces another, the new one starts before the old one stops. */
        @Volatile private var started = 0

        /** Read by the service to tell this screen from the rest of Focus. */
        val showing get() = started > 0

        fun intent(context: Context) = Intent(context, BlockingActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
    }
}
