package dev.focus.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Region
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import dev.focus.app.R
import dev.focus.app.ui.Brasa
import dev.focus.app.ui.Texts

/**
 * Covers the posts below the stories and takes the touches meant for them. A bar of tabs that floats over the
 * posts keeps a hole of its own shape, for the eyes and for the fingers. Main thread only.
 */
class FeedPanel(private val context: Context) {
    private val windows = context.getSystemService(WindowManager::class.java)
    private var shown: Curtain? = null
    private var place: Pair<Rect, Rect?>? = null

    /** Both in pixels of the screen. */
    fun show(area: Rect, bar: Rect? = null) {
        if (place == area to bar) return
        val layout = WindowManager.LayoutParams(
            area.width(),
            area.height(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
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
        if (view == null) windows.addView(Curtain(context).also { shown = it }, layout) else windows.updateViewLayout(view, layout)
        shown?.open(area.width(), area.height(), bar?.let { Rect(it).apply { offset(-area.left, -area.top) } })
        place = Rect(area) to bar?.let(::Rect)
    }

    fun hide() {
        shown?.let(windows::removeViewImmediate)
        shown = null
        place = null
    }
}

@SuppressLint("AppCompatCustomView", "ViewConstructor")
internal class Curtain(context: Context) : TextView(context) {
    private val hole = Path()

    /** Where touches stop; the rest reaches the app below. */
    val closed = Region()

    init {
        text = Texts.FEED_ENDS
        typeface = resources.getFont(R.font.archivo)
        fontVariationSettings = "'wght' 600"
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        setTextColor(Brasa.ink.toArgb())
        setBackgroundColor(Brasa.ground.toArgb())
        gravity = Gravity.CENTER
        isClickable = true
    }

    fun open(width: Int, height: Int, bar: Rect?) {
        hole.reset()
        closed.set(0, 0, width, height)
        if (bar != null) {
            hole.addRoundRect(RectF(bar), bar.height() / 2f, bar.height() / 2f, Path.Direction.CW)
            closed.op(Region().apply { setPath(hole, Region(bar)) }, Region.Op.DIFFERENCE)
        }
        val side = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 32f, resources.displayMetrics).toInt()
        setPadding(side, 0, side, if (bar == null) 0 else (height - bar.top).coerceAtLeast(0))
        limitTouches()
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        limitTouches()
    }

    private fun limitTouches() { rootSurfaceControl?.setTouchableRegion(closed) }

    override fun draw(canvas: Canvas) {
        canvas.clipOutPath(hole)
        super.draw(canvas)
    }
}
