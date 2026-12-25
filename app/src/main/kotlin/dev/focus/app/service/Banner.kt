package dev.focus.app.service

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import dev.focus.app.R
import dev.focus.app.ui.Brasa

/**
 * A short notice above the app in use. Android drops toasts from apps without the notification permission, and
 * an accessibility service may draw this without asking for anything. It takes no touches. Main thread only.
 */
class Banner(private val service: AccessibilityService) {
    private val windows = service.getSystemService(WindowManager::class.java)
    private var shown: View? = null

    fun show(text: String) {
        hide()
        fun dp(value: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), service.resources.displayMetrics).toInt()
        val view = TextView(service).apply {
            this.text = text
            typeface = resources.getFont(R.font.archivo)
            fontVariationSettings = "'wght' 600"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            setTextColor(Brasa.ink.toArgb())
            setPadding(dp(20), dp(16), dp(20), dp(16))
            background = GradientDrawable().apply {
                setColor(Brasa.surface.toArgb())
                setStroke(dp(2), Brasa.accent.toArgb())
                cornerRadius = dp(12).toFloat()
            }
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE
        }
        val layout = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            // Below the timer, which may be on screen.
            y = dp(VisitTimer.TOP_DP + 48)
        }
        windows.addView(view, layout)
        shown = view
        view.postDelayed({ if (shown === view) hide() }, SHOWN_MILLIS)
    }

    fun hide() {
        shown?.let(windows::removeViewImmediate)
        shown = null
    }

    private companion object { const val SHOWN_MILLIS = 6_000L }
}
