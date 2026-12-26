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

    @Test fun `it takes the touches but not the keyboard`() {
        panel.show(Rect(0, 630, 1080, 2150))
        val view = windows.views.single()
        val flags = (view.layoutParams as WindowManager.LayoutParams).flags
        assertEquals(0, flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        assertEquals(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
        assertTrue(view.isClickable)
    }
}
