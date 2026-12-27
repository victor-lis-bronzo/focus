package dev.focus.app

import android.app.Application
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ApplicationProvider
import dev.focus.app.service.AppWindow
import dev.focus.app.service.WindowReader
import dev.focus.core.AddressBar
import dev.focus.core.Screen
import dev.focus.core.ChosenApp
import dev.focus.core.ChosenPlace
import dev.focus.core.Foreground
import dev.focus.core.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WindowReaderTest {
    private val reader = WindowReader(ApplicationProvider.getApplicationContext<Application>()) { false }
    private val game = ChosenApp("com.game", "Jogo")
    private val tiktok = ChosenApp("com.zhiliaoapp.musically", "TikTok")
    private val chosen = listOf(game, tiktok).associateBy { it.packageName }

    @Suppress("DEPRECATION")
    private fun window(name: String, active: Boolean = true, floating: Boolean = false, readable: Boolean = true) =
        AppWindow(name, active, floating, if (readable) AccessibilityNodeInfo.obtain() else null)

    private fun front(vararg windows: AppWindow, limits: Map<String, ChosenApp> = chosen) = reader.read(windows.toList(), limits).foreground

    @Test fun `a chosen app is found even when its screen cannot be read`() {
        assertEquals(Foreground.Target(ChosenPlace(game)), front(window("com.game")))
        assertEquals(Foreground.Target(ChosenPlace(game)), front(window("com.game", readable = false)))
        assertEquals("beside another app", Foreground.Target(ChosenPlace(game)), front(window("com.other"), window("com.game", active = false)))
        assertEquals(Foreground.Other, front(window("com.game"), limits = emptyMap()))
    }

    @Test fun `any other window without content still says nothing`() {
        assertEquals(Foreground.Interruption, front(window("com.instagram.android", readable = false)))
        assertEquals(Foreground.Target(ChosenPlace(game)), front(window("com.other", readable = false), window("com.game", active = false)))
    }

    @Test fun `released TikTok with a limit is a chosen app, and otherwise the app Focus knows`() {
        assertEquals(Foreground.Target(ChosenPlace(tiktok)), front(window(tiktok.packageName)))
        assertEquals(TargetApp.TIKTOK, (front(window(tiktok.packageName), limits = emptyMap()) as Foreground.Target).screen.app)
    }

    // Expected test: blocking-rules/T16
    @Test fun `a screen without a bar, or with it being typed, is not judged by the page read before`() {
        var bars = listOf(AddressBar("instagram.com", focused = false))
        val browser = WindowReader(ApplicationProvider.getApplicationContext<Application>(), { bars }) { false }
        fun seen() = browser.read(listOf(window("com.android.chrome")), emptyMap()).foreground

        assertEquals(Foreground.Target(Screen.WEB_INSTAGRAM), seen())
        bars = emptyList()
        assertEquals(Foreground.Other, seen())
        bars = listOf(AddressBar("instagram.com", focused = true))
        assertEquals(Foreground.Other, seen())
    }

    @Test fun `a chosen app in a floating window is noticed`() {
        assertTrue(reader.read(listOf(window("com.other"), window("com.game", floating = true)), chosen).floating)
        assertFalse(reader.read(listOf(window("com.game"), window("com.other", floating = true)), chosen).floating)
    }
}
