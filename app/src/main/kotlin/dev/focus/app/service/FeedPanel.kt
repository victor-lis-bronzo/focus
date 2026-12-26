package dev.focus.app.service

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import dev.focus.app.R
import dev.focus.app.ui.Brasa
import dev.focus.app.ui.Texts

/** Covers the posts below the stories and takes the touches meant for them. Main thread only. */
class FeedPanel(private val context: Context) {
    private val windows = context.getSystemService(WindowManager::class.java)
    private var shown: TextView? = null
    private var place: Rect? = null

    fun show(area: Rect) {
        if (area == place) return
        val layout = WindowManager.LayoutParams(
            area.width(),
            area.height(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE,
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = area.left
            y = area.top
            // The area is measured from the corner of the screen, system bars included.
            fitInsetsTypes = 0
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            windowAnimations = 0
        }
        val view = shown
        if (view == null) windows.addView(create().also { shown = it }, layout) else windows.updateViewLayout(view, layout)
        place = Rect(area)
    }

    fun hide() {
        shown?.let(windows::removeViewImmediate)
        shown = null
        place = null
    }

    private fun create() = TextView(context).apply {
        text = Texts.FEED_ENDS
        typeface = resources.getFont(R.font.archivo)
        fontVariationSettings = "'wght' 600"
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        setTextColor(Brasa.ink.toArgb())
        setBackgroundColor(Brasa.ground.toArgb())
        gravity = Gravity.CENTER
        val side = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 32f, resources.displayMetrics).toInt()
        setPadding(side, 0, side, 0)
        // Touches stop here instead of reaching the posts.
        isClickable = true
    }
}
