package dev.focus.app.service

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Rect
import android.media.AudioManager
import android.net.Uri
import android.os.PowerManager
import android.view.KeyEvent
import android.view.WindowInsets
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dev.focus.app.MainActivity
import dev.focus.app.BuildConfig
import dev.focus.app.Focus
import dev.focus.app.block.BlockingActivity
import dev.focus.app.focus
import dev.focus.app.ui.Texts
import dev.focus.core.CoverWatch
import dev.focus.core.Effect
import dev.focus.core.ElementNames
import dev.focus.core.FeedStop
import dev.focus.core.Foreground
import dev.focus.core.LandingSkip
import dev.focus.core.Screen
import dev.focus.core.SleepWindow
import dev.focus.core.TargetApp
import dev.focus.core.UiNode
import dev.focus.core.Visit
import dev.focus.core.WakeWatch
import dev.focus.core.chosenApps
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
    private val feedPanel by lazy { FeedPanel(this) }
    private val timer by lazy { VisitTimer(this) }

    private var visit: Visit? = null
    private var feedLists: List<AccessibilityNodeInfo> = emptyList()
    private var homeTapped: Instant = Instant.EPOCH
    private var evaluationPending = false
    private val landing = LandingSkip()
    private val coverWatch = CoverWatch()
    private var unknownSince: Instant? = null
    private val waking by lazy { WakeWatch(focus.store) }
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
            val lastBoot = focus.store.clock()?.bootCount
            val time = focus.time()
            markDaysWithoutService(lastBoot == time.bootCount, time.now)
            // The service may start later than the unlock and would miss it.
            if (power.isInteractive && !keyguard.isKeyguardLocked) waking.inUse(time.now)
        }
        schedule(0)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val type = event.eventType
        val name = event.packageName?.toString()
        val content = type == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || type == AccessibilityEvent.TYPE_VIEW_SCROLLED
        if (content && (name == null || !isWatched(name))) return
        if (type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && name != null) reader.opened(event.windowId, name)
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
        feedPanel.hide()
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
            leaveFeed()
            return
        }
        waking.inUse(time.now)
        val reading = reader.read(reader.windows(this), focus.store.rules().chosenApps())
        if (BuildConfig.CAPTURE_MODE && captureInProgress(reading, time.now)) {
            carryOut(focus.engine.show(Foreground.Other, time.now, time.zone))
            leaveFeed()
            schedule(TICK_MILLIS)
            return
        }
        val effects = focus.engine.show(reading.foreground, time.now, time.zone)
        reportUnknown(effects, time.now)
        carryOut(effects)
        val uncovered = focus.engine.cover != null && reading.foreground is Foreground.Target
        if (uncovered) startActivity(BlockingActivity.intent(this))
        if (coverWatch.gaveUp(uncovered && !BlockingActivity.showing, time.now)) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            notice(Texts.COVER_REFUSED)
        }
        skipLanding(reading, time.now)
        stopFeed(reading)
        if (reading.floating && audio.isMusicActive) pauseMedia()
        if (focus.engine.needsTicks || reading.floating || landing.pending) schedule(TICK_MILLIS)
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
                is Effect.SkipLanding -> landing.start(effect.app, focus.time().now)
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

    private fun stopFeed(reading: ScreenReading) {
        val root = reading.targetWindow?.root
        val tree = reading.tree
        val screen = (reading.foreground as? Foreground.Target)?.screen
        if (root == null || tree == null || focus.engine.cover != null) return leaveFeed()
        // Scrolling down hides the tabs, and without them the feed is an unknown screen.
        if (screen == Screen.INSTAGRAM_UNKNOWN) return if (scrollBack()) schedule(SCROLL_MILLIS) else hideFeedPanel()
        if (screen != Screen.INSTAGRAM_FEED) return leaveFeed()
        when (val step = FeedStop.step(tree)) {
            is FeedStop.Step.Cover -> {
                val window = Rect().also(root::getBoundsInScreen)
                val bar = step.bar?.let { Rect(it.left, it.top, it.right, it.bottom) }
                val area = Rect(window.left, step.top, window.right, if (bar == null) step.bottom else minOf(step.bottom, aboveButtons()))
                mainExecutor.execute { if (receiverOn) feedPanel.show(area, bar) }
                feedLists = lists(root, tree)
                // The row may be only partly in sight.
                if (scrollBack()) schedule(SCROLL_MILLIS)
            }
            // The panel stays where it was until the stories are back.
            FeedStop.Step.ScrollBack -> {
                val seen = feedLists.isNotEmpty()
                if (!seen) feedLists = lists(root, tree)
                if (scrollBack() || seen && tapHome(reading.targetWindow)) schedule(SCROLL_MILLIS) else hideFeedPanel()
            }
            null -> leaveFeed()
        }
    }

    private fun leaveFeed() {
        feedLists = emptyList()
        hideFeedPanel()
    }

    private fun hideFeedPanel() = mainExecutor.execute { feedPanel.hide() }

    /** Back, home and recent buttons, when the phone has them on screen, must stay free. */
    private fun aboveButtons(): Int {
        val screen = getSystemService(WindowManager::class.java).maximumWindowMetrics
        return screen.bounds.bottom - screen.windowInsets.getInsets(WindowInsets.Type.tappableElement()).bottom
    }

    /**
     * True while the feed is away from the top. Lists offer this action only while there is something above, so a
     * feed left at the top behind another screen does nothing. A finger still on the feed can undo the scroll.
     */
    private fun scrollBack(): Boolean {
        val back = AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD
        val list = feedLists.firstOrNull { it.refresh() && it.isVisibleToUser && back in it.actionList } ?: return false
        list.performAction(back.id)
        return true
    }

    /** In Instagram, the tab of the page already open goes back to its top. */
    private fun tapHome(window: AppWindow): Boolean {
        val now = focus.time().now
        if (Duration.between(homeTapped, now) < HOME_TAP_EVERY) return true
        homeTapped = now
        return click(window, ElementNames.Instagram.FEED_TAB)
    }

    private fun lists(root: AccessibilityNodeInfo, tree: UiNode): List<AccessibilityNodeInfo> {
        val pending = ArrayDeque(listOf(root))
        val found = mutableListOf<AccessibilityNodeInfo>()
        while (pending.isNotEmpty()) {
            val node = pending.removeFirst()
            if (FeedStop.isList(NodeReader.readAlone(node), tree)) found += node
            for (index in 0 until node.childCount) node.getChild(index)?.takeIf { it.isVisibleToUser }?.let(pending::add)
        }
        return found
    }

    /** Leaves a blocked screen for direct or for search, by the app's own button and then by link. */
    private fun skipLanding(reading: ScreenReading, now: Instant) {
        val app = reading.target
        val step = landing.next(reading.foreground, focus.engine.cover != null, now)
        if (step == LandingSkip.Step.WAIT || app == null) return
        val buttons = if (app == TargetApp.YOUTUBE) ElementNames.YouTube.OPEN_SEARCH else ElementNames.Instagram.OPEN_DIRECT
        val window = reading.targetWindow
        if (step == LandingSkip.Step.BUTTON && window != null && buttons.any { click(window, it) }) return
        openLink(app)
        landing.stop()
    }

    private fun click(window: AppWindow, id: String): Boolean {
        val node = window.root?.findAccessibilityNodeInfosByViewId("${window.packageName}:id/$id")?.firstOrNull { it.isVisibleToUser }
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
            focus.capture.save(armed.target, version(armed.target.app), screen.key, tree)
            notice(Texts.captureSaved(armed.target.label))
        }
        return true
    }

    private fun version(app: TargetApp): String {
        val name = if (app == TargetApp.YOUTUBE) ElementNames.Packages.YOUTUBE else ElementNames.Packages.INSTAGRAM
        return runCatching { packageManager.getPackageInfo(name, 0).versionName }.getOrNull() ?: "?"
    }

    private fun onUnlocked() {
        waking.inUse(focus.time().now)
        schedule(0)
    }

    private fun onScreenOff() {
        val time = focus.time()
        waking.screenOff(time.now, SleepWindow(focus.store.rules(), time.zone).isNight(time.now))
        carryOut(focus.engine.screenOff(time.now, time.zone))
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
        const val SCROLL_MILLIS = 300L
        val HOME_TAP_EVERY: Duration = Duration.ofMillis(1500)
        val UNKNOWN_FOR: Duration = Duration.ofSeconds(5)
        val SERVICE_GAP: Duration = Duration.ofMinutes(30)
    }
}
