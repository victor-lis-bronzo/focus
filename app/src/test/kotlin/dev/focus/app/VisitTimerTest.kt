package dev.focus.app

import android.app.Application
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import dev.focus.app.service.VisitTimer
import dev.focus.core.TargetApp
import dev.focus.core.Visit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowWindowManagerImpl
import org.robolectric.shadow.api.Shadow

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class VisitTimerTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val windows = Shadow.extract<ShadowWindowManagerImpl>(context.getSystemService(WindowManager::class.java))
    private val timer = VisitTimer(context)

    private fun show(seconds: Long, today: Long) = timer.show(Visit(TargetApp.YOUTUBE, seconds, today))

    @Test fun `one strip is updated and removed`() {
        show(5, 60)
        val first = windows.views.single() as TextView
        assertEquals("0:05  hoje 1 min", first.text.toString())
        show(725, 3 * 3600)
        assertSame(first, windows.views.single())
        assertEquals("12:05  hoje 3h00", first.text.toString())
        timer.hide()
        timer.hide()
        assertTrue(windows.views.isEmpty())
    }

    // Expected test: focus-screens/T12
    @Test fun `it takes no touches and stays silent in the screen reader`() {
        show(5, 60)
        val view = windows.views.single()
        val flags = (view.layoutParams as WindowManager.LayoutParams).flags
        val passive = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        assertEquals(passive, flags and passive)
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, view.importantForAccessibility)
    }
}
