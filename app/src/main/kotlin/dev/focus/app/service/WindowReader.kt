package dev.focus.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telecom.TelecomManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import dev.focus.core.AddressBar
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.Detector
import dev.focus.core.ElementNames
import dev.focus.core.Foreground
import dev.focus.core.Screen
import dev.focus.core.SiteMatcher
import dev.focus.core.TargetApp
import dev.focus.core.UiNode
import java.util.concurrent.ConcurrentHashMap

/** One application window, reduced to what is needed to decide. */
class AppWindow(
    val packageName: String,
    val active: Boolean,
    val pictureInPicture: Boolean,
    /** Some full-screen games give none; they are known by the event that opened them. */
    val root: AccessibilityNodeInfo?,
)

class ScreenReading(
    val foreground: Foreground,
    /** Window of the Instagram or YouTube app in front, when there is one. */
    val targetWindow: AppWindow? = null,
    val target: TargetApp? = null,
    val tree: UiNode? = null,
    /** A limited app is playing in a floating window. */
    val floating: Boolean = false,
)

/** Turns the windows on the phone into what the rules understand. */
class WindowReader(
    private val context: Context,
    private val addressBars: (AppWindow) -> List<AddressBar> = ::addressBarsOnScreen,
    private val coverShowing: () -> Boolean,
) {
    val detector = Detector()

    private val launchers by lazy { launchers(context) }
    private val interruptions by lazy { interruptions(context) }

    /** Which app opened each window, as Android announced it. Written on the main thread, read on the Focus thread. */
    private val owners = ConcurrentHashMap<Int, String>()

    fun opened(windowId: Int, packageName: String) {
        if (owners.size > MANY_WINDOWS) owners.clear()
        owners[windowId] = packageName
    }

    fun windows(service: AccessibilityService): List<AppWindow> {
        val all = service.windowsOnAllDisplays
        return (0 until all.size()).flatMap { all.valueAt(it) }
            .filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }
            .mapNotNull { window ->
                val root = window.root
                val name = root?.packageName?.toString() ?: owners[window.id] ?: return@mapNotNull null
                AppWindow(name, window.isActive || window.isFocused, window.isInPictureInPictureMode, root)
            }
    }

    /** [chosen] are the apps the user limits, by package. */
    fun read(windows: List<AppWindow>, chosen: Map<String, ChosenApp>): ScreenReading {
        val floating = windows.any { it.pictureInPicture && (targetOf(it.packageName) != null || it.packageName in chosen) }
        // A window without content says nothing about most apps, and Android gives that for an instant while windows change.
        val readable = windows.filter { it.root != null || it.packageName in chosen }
        // The window in use comes first; in split screen or DeX a target beside it still counts.
        val visible = readable.filterNot { it.pictureInPicture }.sortedByDescending { it.active }
        val front = visible.firstOrNull() ?: return ScreenReading(Foreground.Interruption, floating = floating)
        if (front.packageName == context.packageName && coverShowing()) return ScreenReading(Foreground.Cover, floating = floating)
        if (front.packageName in interruptions) return ScreenReading(Foreground.Interruption, floating = floating)
        for (window in visible) {
            val app = targetOf(window.packageName)
            if (app != null && window.packageName !in chosen) {
                val tree = NodeReader.read(window.root ?: continue)
                return ScreenReading(Foreground.Target(detector.detect(app, tree)), window, app, tree, floating)
            }
            if (window.packageName in ElementNames.Packages.BROWSERS) {
                blockedSite(window)?.let { return ScreenReading(Foreground.Target(it), floating = floating) }
            }
            // After the sites, which stay blocked even in a browser that has a limit.
            chosen[window.packageName]?.let { return ScreenReading(Foreground.Target(ChosenPlace(it)), floating = floating) }
        }
        val foreground = if (front.packageName in launchers) Foreground.Launcher else Foreground.Other
        return ScreenReading(foreground, floating = floating)
    }

    private fun blockedSite(window: AppWindow): Screen? = SiteMatcher.shown(addressBars(window))

    companion object {
        private const val MANY_WINDOWS = 200

        /** The only text Focus ever reads: the address bar. It is compared with the blocked sites and forgotten. */
        fun addressBarsOnScreen(window: AppWindow): List<AddressBar> {
            val root = window.root ?: return emptyList()
            return ElementNames.Browser.ADDRESS_BAR
                .flatMap { id -> root.findAccessibilityNodeInfosByViewId("${window.packageName}:id/$id").orEmpty() }
                .map { AddressBar(it.text?.toString(), it.isFocused) }
        }

        fun launchers(context: Context): Set<String> {
            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            return context.packageManager.queryIntentActivities(home, PackageManager.ResolveInfoFlags.of(0))
                .map { it.activityInfo.packageName }
                // Settings registers a fallback home that is never the real one.
                .filterTo(HashSet()) { it != SETTINGS }
        }

        fun interruptions(context: Context): Set<String> =
            INTERRUPTIONS + listOfNotNull(context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage)

        const val SETTINGS = "com.android.settings"

        fun targetOf(packageName: String): TargetApp? = when (packageName) {
            ElementNames.Packages.INSTAGRAM -> TargetApp.INSTAGRAM
            ElementNames.Packages.YOUTUBE -> TargetApp.YOUTUBE
            ElementNames.Packages.THREADS -> TargetApp.THREADS
            in ElementNames.Packages.TIKTOK -> TargetApp.TIKTOK
            else -> null
        }

        /** Things that come over the app without the user leaving it. */
        private val INTERRUPTIONS = setOf(
            "android",
            "com.android.systemui",
            "com.android.permissioncontroller",
            "com.google.android.permissioncontroller",
            "com.android.incallui",
            "com.samsung.android.incallui",
            "com.android.deskclock",
            "com.google.android.deskclock",
            "com.sec.android.app.clockpackage",
        )
    }
}
