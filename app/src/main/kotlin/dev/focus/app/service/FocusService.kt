package dev.focus.app.service

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.os.PowerManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dev.focus.core.Screen
import dev.focus.app.MainActivity
import dev.focus.app.BuildConfig
import dev.focus.app.Focus
import dev.focus.app.block.BlockingActivity
import dev.focus.app.focus
import dev.focus.app.ui.Texts
import dev.focus.core.Effect
import dev.focus.core.ElementNames
import dev.focus.core.Foreground
import dev.focus.core.TargetApp
import dev.focus.core.Visit
import java.time.Duration
import java.time.Instant

/**
 * Listens to Android and carries out what the engine decides. It holds no rules.
 * Events arrive on the main thread and are handled on the Focus thread.
 */
class FocusService : AccessibilityService() {
    private lateinit var focus: Focus
    private val reader by lazy { WindowReader(this) {
            // The window of a cover can outlive its screen for an instant; that is not the user opening Focus.
            BlockingActivity.showing || !MainActivity.showing
        } }
    private val power by lazy { getSystemService(PowerManager::class.java) }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val audio by lazy { getSystemService(AudioManager::class.java) }

    private val banner by lazy { Banner(this) }
    private val timer by lazy { VisitTimer(this) }

    private var visit: Visit? = null
    private var evaluationPending = false
    private var skipping: TargetApp? = null
    private var skipTries = 0
    private var unknownSince: Instant? = null
    private var unlocked = false
    private var lastUseSaved: Instant = Instant.EPOCH
    private var receiverOn = false

    private val evaluation = Runnable {
        evaluationPending = false
        evaluate()
    }

    private val screenEvents = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            focus.handler.post {
                when (intent.action) {
                    Intent.ACTION_USER_PRESENT -> onUnlocked()
                    // Without a lock screen there is no unlock to wait for.
                    Intent.ACTION_SCREEN_ON -> if (!keyguard.isKeyguardLocked) onUnlocked()
                    Intent.ACTION_SCREEN_OFF -> onScreenOff()
                }
            }
        }
    }

    override fun onServiceConnected() {
        focus = applicationContext.focus
        focus.onUserChoice = { choice -> focus.handler.post { onChoice(choice) } }
        registerReceiver(
            screenEvents,
            IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            },
            RECEIVER_NOT_EXPORTED,
        )
        receiverOn = true
        focus.serviceRunning.value = true
        focus.handler.post {
            val restarted = focus.store.clock()?.bootCount
            val time = focus.time()
            markDaysWithoutService(restarted == time.bootCount, time.now)
            unlocked = !keyguard.isKeyguardLocked
            if (unlocked) {
                // After a restart the service starts later than the unlock and would miss it.
                if (restarted != null && restarted != time.bootCount) onUnlocked() else used(time.now, always = true)
            }
        }
        schedule(0)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val type = event.eventType
        val name = event.packageName?.toString()
        val content = type == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || type == AccessibilityEvent.TYPE_VIEW_SCROLLED
        if (content && (name == null || !isWatched(name))) return
        if (type == AccessibilityEvent.TYPE_VIEW_SCROLLED && name == ElementNames.Packages.INSTAGRAM) {
            val from = event.fromIndex
            val id = NodeReader.elementName(event.source?.viewIdResourceName)
            focus.handler.post { reader.detector.scrolled(id, from) }
        }
        schedule(if (content) 200 else 0)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        stop()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        stop()
        super.onDestroy()
    }

    private fun stop() {
        if (!receiverOn) return
        receiverOn = false
        unregisterReceiver(screenEvents)
        banner.hide()
        timer.hide()
        focus.serviceRunning.value = false
        focus.onUserChoice = null
        focus.handler.removeCallbacks(evaluation)
        focus.handler.post {
            val time = focus.time()
            focus.engine.screenOff(time.now, time.zone)
            focus.publishCover()
        }
    }

    private fun isWatched(name: String) = WindowReader.targetOf(name) != null || name in ElementNames.Packages.BROWSERS

    private fun schedule(delayMillis: Long) {
        focus.handler.post {
            if (delayMillis == 0L) {
                focus.handler.removeCallbacks(evaluation)
                evaluationPending = false
            }
            if (!evaluationPending) {
                evaluationPending = true
                focus.handler.postDelayed(evaluation, delayMillis)
            }
        }
    }

    // From here on, everything runs on the Focus thread.

    private fun evaluate() {
        if (!receiverOn) return
        val time = focus.time()
        if (!power.isInteractive || keyguard.isKeyguardLocked) {
            carryOut(focus.engine.show(Foreground.Other, time.now, time.zone))
            return
        }
        used(time.now)
        val reading = reader.read(reader.windows(this))
        if (BuildConfig.CAPTURE_MODE && captureInProgress(reading, time.now)) {
            carryOut(focus.engine.show(Foreground.Other, time.now, time.zone))
            schedule(TICK_MILLIS)
            return
        }
        val effects = focus.engine.show(reading.foreground, time.now, time.zone)
        reportUnknown(effects, time.now)
        carryOut(effects)
        if (focus.engine.cover != null && reading.foreground is Foreground.Target) startActivity(BlockingActivity.intent(this))
        skipLanding(reading)
        if (reading.floating && audio.isMusicActive) pauseMedia()
        if (focus.engine.needsTicks || reading.floating || skipping != null) schedule(TICK_MILLIS)
    }

    private fun onChoice(choice: Focus.Choice) {
        val now = focus.time().now
        carryOut(if (choice == Focus.Choice.ENTER) focus.engine.enter(now) else focus.engine.leave(now))
        schedule(TICK_MILLIS)
    }

    private fun carryOut(effects: List<Effect>) {
        for (effect in effects) {
            when (effect) {
                is Effect.Warn -> notice(Texts.warning(effect.screen, effect.secondsLeft))
                is Effect.SkipLanding -> { skipping = effect.app; skipTries = 0 }
                Effect.GoHome -> performGlobalAction(GLOBAL_ACTION_HOME)
                Effect.PauseMedia -> {
                    if (audio.isMusicActive) pauseMedia()
                    // Going to the background can start playback again.
                    focus.handler.postDelayed({ if (audio.isMusicActive) pauseMedia() }, 1_500)
                }
                is Effect.UnknownScreen -> Unit
            }
        }
        focus.publishCover()
        publishVisit()
    }

    private fun publishVisit() {
        val time = focus.time()
        val next = focus.engine.visit(time.now, time.zone)
        if (next == visit) return
        visit = next
        mainExecutor.execute {
            if (receiverOn && next != null) timer.show(next) else timer.hide()
        }
    }

    /** Leaves a blocked screen for direct or for search, by the app's own button and then by link. */
    private fun skipLanding(reading: ScreenReading) {
        val app = skipping ?: return
        val screen = (reading.foreground as? Foreground.Target)?.screen
        val window = reading.targetWindow
        if (screen == null || window == null) {
            if (reading.foreground != Foreground.Cover) skipping = null
            return
        }
        if (screen.app != app || !(screen.access == Screen.Access.NEVER || screen.isUnknown) || focus.engine.cover != null) {
            skipping = null
            return
        }
        if (screen.access != Screen.Access.NEVER) return
        skipTries++
        val buttons = if (app == TargetApp.YOUTUBE) ElementNames.YouTube.OPEN_SEARCH else ElementNames.Instagram.OPEN_DIRECT
        if (skipTries <= 2 && buttons.any { click(window, it) }) return
        openLink(app)
        skipping = null
    }

    private fun click(window: AppWindow, id: String): Boolean {
        val node = window.root.findAccessibilityNodeInfosByViewId("${window.packageName}:id/$id").orEmpty()
            .firstOrNull { it.isVisibleToUser }
        val clickable = generateSequence(node) { it.parent }.take(4).firstOrNull { it.isClickable } ?: return false
        return clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun openLink(app: TargetApp) {
        val (address, target) = if (app == TargetApp.YOUTUBE) {
            "https://www.youtube.com/results?search_query=" to ElementNames.Packages.YOUTUBE
        } else {
            "https://www.instagram.com/direct/inbox/" to ElementNames.Packages.INSTAGRAM
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)).setPackage(target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            // The app no longer accepts this link; staying on the landing screen ends in the usual block.
        }
    }

    /** Half-loaded screens are unknown for a moment, so only one that stays is reported, once per app version. */
    private fun reportUnknown(effects: List<Effect>, now: Instant) {
        val app = effects.filterIsInstance<Effect.UnknownScreen>().firstOrNull()?.app
        if (app == null) {
            unknownSince = null
            return
        }
        val since = unknownSince ?: now.also { unknownSince = it }
        if (Duration.between(since, now) < UNKNOWN_FOR) return
        if (focus.store.recordUnknown(app, version(app), now)) notice(Texts.unknownScreen(app))
    }

    private fun captureInProgress(reading: ScreenReading, now: Instant): Boolean {
        val armed = focus.capture.armed ?: return false
        if (now < armed.at) return true
        focus.capture.disarm()
        val tree = reading.tree
        val screen = (reading.foreground as? Foreground.Target)?.screen
        if (tree == null || screen == null || reading.target != armed.target.app) {
            notice(Texts.captureMissed(armed.target.app))
        } else {
            focus.capture.save(armed.target, version(armed.target.app), screen.name, tree)
            notice(Texts.captureSaved(armed.target.label))
        }
        return true
    }

    private fun version(app: TargetApp): String {
        val name = if (app == TargetApp.YOUTUBE) ElementNames.Packages.YOUTUBE else ElementNames.Packages.INSTAGRAM
        return runCatching { packageManager.getPackageInfo(name, 0).versionName }.getOrNull() ?: "?"
    }

    private fun onUnlocked() {
        if (unlocked) return
        unlocked = true
        val now = focus.time().now
        focus.store.saveWakeState(focus.store.wakeState().unlocked(now))
        lastUseSaved = now
        schedule(0)
    }

    private fun onScreenOff() {
        val time = focus.time()
        if (unlocked) used(time.now, always = true)
        unlocked = false
        carryOut(focus.engine.screenOff(time.now, time.zone))
    }

    private fun used(now: Instant, always: Boolean = false) {
        if (!always && Duration.between(lastUseSaved, now) < USE_SAVED_EVERY) return
        lastUseSaved = now
        focus.store.saveWakeState(focus.store.wakeState().used(now))
    }

    /** In the same boot, a long silence before this start means that the service was off, not the phone. */
    private fun markDaysWithoutService(sameBoot: Boolean, now: Instant) {
        val last = focus.store.wakeState().lastUse ?: return
        if (!sameBoot || Duration.between(last, now) < SERVICE_GAP) return
        val zone = focus.time().zone
        generateSequence(last.atZone(zone).toLocalDate()) { it.plusDays(1) }
            .takeWhile { it <= now.atZone(zone).toLocalDate() }
            .forEach(focus.store::markIncomplete)
    }

    private fun pauseMedia() {
        for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            audio.dispatchMediaKeyEvent(KeyEvent(action, KeyEvent.KEYCODE_MEDIA_PAUSE))
        }
    }

    private fun notice(text: String) {
        mainExecutor.execute { if (receiverOn) banner.show(text) }
    }

    private companion object {
        const val TICK_MILLIS = 1_000L
        val UNKNOWN_FOR: Duration = Duration.ofSeconds(5)
        val USE_SAVED_EVERY: Duration = Duration.ofMinutes(5)
        val SERVICE_GAP: Duration = Duration.ofMinutes(30)
    }
}
