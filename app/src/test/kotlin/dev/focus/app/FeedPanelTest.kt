package dev.focus.app

import android.app.Application
import android.graphics.Rect
import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import dev.focus.app.service.FeedPanel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowWindowManagerImpl

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class FeedPanelTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val windows = Shadow.extract<ShadowWindowManagerImpl>(context.getSystemService(WindowManager::class.java))
    private val panel = FeedPanel(context)

    // Expected test: blocking-rules/T8
    @Test fun `one panel moves with the stories and is removed`() {
        panel.show(Rect(0, 630, 1080, 2150))
        val first = windows.views.single()
        panel.show(Rect(0, 390, 1080, 2150))
        assertSame(first, windows.views.single())
        val layout = first.layoutParams as WindowManager.LayoutParams
        assertEquals(listOf(0, 390, 1080, 1760), listOf(layout.x, layout.y, layout.width, layout.height))
        panel.hide()
        panel.hide()
        assertTrue(windows.views.isEmpty())
    }

    @Test fun `a floating bar stays free and everything around it does not`() {
        panel.show(Rect(0, 630, 1080, 2340), Rect(45, 2158, 1035, 2298))
        val closed = (windows.views.single() as dev.focus.app.service.Curtain).closed
        fun stops(x: Int, y: Int) = closed.contains(x, y - 630)
        assertTrue("posts", stops(540, 1400))
        assertTrue("left of the bar", stops(20, 2230))
        assertTrue("right of the bar", stops(1060, 2230))
        assertTrue("below the bar", stops(540, 2320))
        assertTrue("outside its round corner", stops(48, 2161))
        listOf(120, 540, 960).forEach { org.junit.Assert.assertFalse("tab at $it", stops(it, 2228)) }
    }

    @Test fun `it takes the touches but not the keyboard`() {
        panel.show(Rect(0, 630, 1080, 2150))
        val view = windows.views.single()
        val flags = (view.layoutParams as WindowManager.LayoutParams).flags
        assertEquals(0, flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        assertEquals(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
        assertTrue(view.isClickable)
    }
}
